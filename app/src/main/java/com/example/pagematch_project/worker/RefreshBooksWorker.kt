package com.example.pagematch_project.worker

import android.content.Context
import androidx.work.*
import com.example.pagematch_project.db.PageMatchDB
import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.BookSys
import com.example.pagematch_project.retrofit.*
import retrofit2.Call
import java.io.IOException

class RefreshBooksWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    private var request: Call<List<Book>>? = null

    override fun doWork(): Result {
        return try {
            val url = Constants.requireHttps(inputData.getString(URL).orEmpty())
            val service = ApiClient.getClient().create(BookService::class.java)
            val call = service.getBooks(url)
            request = call
            val response = call.execute() // Worker background thread; finish the request before success.
            check(response.isSuccessful) { "HTTP ${response.code()}: could not download the catalog" }
            val books = requireNotNull(response.body()) { "The server returned an empty response" }
            BookSys.validate(books)
            val database = PageMatchDB.getInstance(applicationContext)
            database.runInTransaction {
                check(!isStopped) { "Refresh stopped" }
                database.bookDao().insertAll(books)
            }
            Result.success(workDataOf(COUNT to books.size, FINISHED_AT to System.currentTimeMillis()))
        } catch (error: Exception) {
            val message = if (error is IOException) "Could not connect to the network. Your previous books are still available."
            else error.message ?: "Could not refresh the catalog. Your previous books are still available."
            Result.failure(workDataOf(ERROR to message.take(500), FINISHED_AT to System.currentTimeMillis()))
        }
    }

    override fun onStopped() { request?.cancel() }

    companion object {
        const val UNIQUE_NAME = "refresh-books"
        const val URL = "catalog_url"
        const val COUNT = "book_count"
        const val ERROR = "error"
        const val FINISHED_AT = "finished_at"

        fun enqueue(context: Context, url: String = Constants.BOOKS_URL) {
            val request = OneTimeWorkRequestBuilder<RefreshBooksWorker>()
                .setInputData(workDataOf(URL to Constants.requireHttps(url)))
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
            WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, request)
        }
    }
}
