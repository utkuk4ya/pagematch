package com.example.pagematch_project.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pagematch_project.R
import com.example.pagematch_project.adapter.SavedAdapter
import com.example.pagematch_project.databinding.ActivityLibraryBinding
import com.example.pagematch_project.db.PageMatchDB
import com.example.pagematch_project.model.Book
import java.util.concurrent.Executors

class LibraryActivity : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityLibraryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
        val bookDB = PageMatchDB.getInstance(this)
        val bookList = ArrayList<Book>()
        val adapter = SavedAdapter(bookList) { id ->
            executor.execute {
                try { bookDB.bookDao().removeSaved(id) }
                catch (_: Exception) {
                    runOnUiThread { if (!isDestroyed) Toast.makeText(this, "Could not remove the saved book.", Toast.LENGTH_SHORT).show() }
                }
            }
        }
        binding.recyclerLibrary.layoutManager = LinearLayoutManager(this)
        binding.recyclerLibrary.adapter = adapter
        bookDB.bookDao().observeSaved().observe(this) { books ->
            bookList.clear()
            bookList.addAll(books)
            adapter.notifyDataSetChanged()
            binding.tvCount.text = resources.getQuantityString(R.plurals.pm_book_count, books.size, books.size)
            binding.tvEmpty.visibility = if (books.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroy() { executor.shutdown(); super.onDestroy() }
}
