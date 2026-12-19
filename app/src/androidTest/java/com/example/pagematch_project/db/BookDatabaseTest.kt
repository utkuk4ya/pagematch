package com.example.pagematch_project.db

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.BookSys
import com.example.pagematch_project.model.SavedBookEntity
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: PageMatchDB
    private fun books(): List<Book> = context.assets.open("books.json").bufferedReader(Charsets.UTF_8)
        .use { BookSys.readBooks(it) }

    @Before fun setup() {
        context.deleteDatabase(TEST_DB)
        database = Room.databaseBuilder(context, PageMatchDB::class.java, TEST_DB).build()
        database.bookDao().insertAll(books())
    }
    @After fun cleanup() { database.close(); context.deleteDatabase(TEST_DB) }

    @Test fun saveIsUniqueAndUpdatingBookKeepsTheSavedRecord() {
        val dao = database.bookDao()
        assertTrue(dao.save(SavedBookEntity(1, 100)) != -1L)
        assertEquals(-1L, dao.save(SavedBookEntity(1, 200)))
        val updated = books().map { if (it.id == 1) it.copy(title = "Updated title") else it }
        BookSys.validate(updated)
        database.runInTransaction { dao.insertAll(updated) }
        assertEquals("Updated title", dao.getSaved().single().title)
        dao.removeSaved(1)
        assertTrue(dao.getSaved().isEmpty())
    }

    @Test fun savedBookSurvivesClosingAndReopeningDatabase() {
        database.bookDao().save(SavedBookEntity(3, 100))
        database.close()
        database = Room.databaseBuilder(context, PageMatchDB::class.java, TEST_DB).build()
        assertEquals(3, database.bookDao().getSaved().single().id)
    }

    @Test fun invalidJsonIsRejectedBeforeWritingOverCachedBooks() {
        val before = database.bookDao().getBooks()
        val json = "[{\"id\":1,\"title\":\"Incomplete\"}]"
        try {
            val invalid = BookSys.readBooks(json.reader())
            database.bookDao().insertAll(invalid)
            fail("Invalid JSON accepted")
        } catch (_: IllegalArgumentException) { }
        assertEquals(before, database.bookDao().getBooks())
    }

    companion object { private const val TEST_DB = "lecture-style-instrumented-test.db" }
}
