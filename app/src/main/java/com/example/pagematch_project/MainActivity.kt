package com.example.pagematch_project

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.pagematch_project.adapter.RecommendationAdapter
import com.example.pagematch_project.databinding.*
import com.example.pagematch_project.db.PageMatchDB
import com.example.pagematch_project.model.*
import com.example.pagematch_project.ui.LibraryActivity
import com.example.pagematch_project.ui.SurveyActivity
import com.example.pagematch_project.worker.RefreshBooksWorker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity(), RecommendationAdapter.Events {
    private lateinit var binding: ActivityMainBinding
    private lateinit var bookDB: PageMatchDB
    private lateinit var adapter: RecommendationAdapter
    private lateinit var saveSound: MediaPlayer
    private lateinit var gestureDetector: GestureDetector
    private val bookList = ArrayList<Book>()
    private val recommendationList = ArrayList<Recommendation>()
    private val executor = Executors.newSingleThreadExecutor()
    private var lastPreferences = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        bookDB = PageMatchDB.getInstance(this)
        saveSound = MediaPlayer.create(this, R.raw.save_sound)
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 != null && e1.x - e2.x > 200 && Math.abs(velocityX) > Math.abs(velocityY)) {
                    startActivity(Intent(this@MainActivity, LibraryActivity::class.java))
                    return true
                }
                return false
            }
        })
        adapter = RecommendationAdapter(recommendationList, this)
        binding.recyclerRecommendations.layoutManager = LinearLayoutManager(this)
        binding.recyclerRecommendations.adapter = adapter

        bookDB.bookDao().observeBooks().observe(this) { books ->
            bookList.clear()
            bookList.addAll(books)
            showBooks()
        }
        // Initial offline catalog. Room work remains on a background thread.
        executor.execute {
            try {
                if (bookDB.bookDao().count() == 0) {
                    val books = assets.open("books.json").bufferedReader(Charsets.UTF_8).use { BookSys.readBooks(it) }
                    bookDB.runInTransaction {
                        if (bookDB.bookDao().count() == 0) bookDB.bookDao().insertAll(books)
                    }
                }
            } catch (error: Exception) {
                runOnUiThread { if (!isDestroyed) showError(error.message ?: "Could not load books") }
            }
        }
        binding.btnSurvey.setOnClickListener { startActivity(Intent(this, SurveyActivity::class.java)) }
        binding.btnLibrary.setOnClickListener { startActivity(Intent(this, LibraryActivity::class.java)) }
        binding.btnRefresh.setOnClickListener {
            try { RefreshBooksWorker.enqueue(this); binding.tvError.visibility = View.GONE }
            catch (error: Exception) { showError(error.message ?: "Could not start the refresh") }
        }
        WorkManager.getInstance(this).getWorkInfosForUniqueWorkLiveData(RefreshBooksWorker.UNIQUE_NAME)
            .observe(this) { infos ->
                val active = infos.firstOrNull { !it.state.isFinished }
                val latest = active ?: infos.maxByOrNull { it.outputData.getLong(RefreshBooksWorker.FINISHED_AT, 0) }
                binding.progressLoading.visibility = if (active == null) View.GONE else View.VISIBLE
                binding.animationContainer.visibility = if (active == null) View.GONE else View.VISIBLE
                if (active == null) {
                    binding.animLoading.cancelAnimation()
                } else if (!binding.animLoading.isAnimating) {
                    binding.animLoading.playAnimation()
                }
                binding.btnRefresh.isEnabled = active == null
                when (latest?.state) {
                    WorkInfo.State.RUNNING -> binding.tvStatus.setText(R.string.pm_refresh_running)
                    WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> binding.tvStatus.setText(R.string.pm_refresh_waiting)
                    WorkInfo.State.SUCCEEDED -> {
                        binding.tvError.visibility = View.GONE
                        binding.tvStatus.setText(R.string.pm_refresh_success)
                    }
                    WorkInfo.State.FAILED -> showError(latest.outputData.getString(RefreshBooksWorker.ERROR)
                        ?: getString(R.string.pm_refresh_failed))
                    else -> Unit
                }
            }
    }

    override fun onResume() { super.onResume(); if (::adapter.isInitialized) showBooks() }

    private fun showBooks() {
        val prefs = getSharedPreferences("reading_preferences", MODE_PRIVATE)
        val genre = prefs.getString("genre", "fiction").takeIf { it in BookSys.genres } ?: "fiction"
        val mood = prefs.getString("mood", "light").takeIf { it in BookSys.moods } ?: "light"
        val length = prefs.getString("length", "short").takeIf { it in listOf("short", "medium", "any") } ?: "short"
        recommendationList.clear()
        recommendationList.addAll(BookSys.rank(bookList, genre, mood, length))
        adapter.notifyDataSetChanged()
        val key = "$genre|$mood|$length"
        if (lastPreferences != key) binding.recyclerRecommendations.scrollToPosition(0)
        lastPreferences = key
        binding.tvStatus.text = resources.getQuantityString(R.plurals.pm_book_count, bookList.size, bookList.size)
        binding.tvEmpty.visibility = if (bookList.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSave(book: Book) {
        executor.execute {
            try {
                val inserted = bookDB.bookDao().save(SavedBookEntity(book.id, System.currentTimeMillis())) != -1L
                runOnUiThread {
                    if (!isDestroyed && !isFinishing) {
                        if (inserted) saveSound.start()
                        Toast.makeText(this,
                            if (inserted) "Book saved." else "This book is already saved.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                runOnUiThread { if (!isDestroyed) showError("Could not save the book.") }
            }
        }
    }

    override fun onDetails(book: Book) {
        val detail = DialogBookDetailBinding.inflate(layoutInflater)
        detail.tvBookTitle.text = book.title
        detail.tvAuthors.text = book.author
        detail.tvMetadata.text = "${BookSys.genres[book.genre]} · ${BookSys.metadata(book)}"
        detail.tvDescription.text = book.description
        val dialog = MaterialAlertDialogBuilder(this).setView(detail.root).create()
        detail.btnSave.setOnClickListener { onSave(book); dialog.dismiss() }
        detail.btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    private fun showError(message: String) { binding.tvError.text = message; binding.tvError.visibility = View.VISIBLE }
    override fun onDestroy() { if (::binding.isInitialized) binding.animLoading.cancelAnimation(); if (::saveSound.isInitialized) saveSound.release(); executor.shutdown(); super.onDestroy() }
}
