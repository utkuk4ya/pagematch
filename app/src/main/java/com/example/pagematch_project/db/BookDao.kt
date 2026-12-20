package com.example.pagematch_project.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.SavedBookEntity

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY id")
    fun observeBooks(): LiveData<List<Book>>
    @Query("SELECT * FROM books ORDER BY id")
    fun getBooks(): List<Book>
    @Query("SELECT COUNT(*) FROM books")
    fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(books: List<Book>)

    @Query("SELECT b.* FROM books b INNER JOIN saved_books s ON b.id = s.bookId ORDER BY s.savedAt DESC, b.id")
    fun observeSaved(): LiveData<List<Book>>
    @Query("SELECT b.* FROM books b INNER JOIN saved_books s ON b.id = s.bookId ORDER BY s.savedAt DESC, b.id")
    fun getSaved(): List<Book>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun save(entry: SavedBookEntity): Long
    @Query("SELECT savedAt FROM saved_books WHERE bookId = :id")
    fun savedAt(id: Int): Long?
    @Query("DELETE FROM saved_books WHERE bookId = :id")
    fun removeSaved(id: Int)
}
