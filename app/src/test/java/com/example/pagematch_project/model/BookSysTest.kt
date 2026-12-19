package com.example.pagematch_project.model

import org.junit.Assert.*
import org.junit.Test

class BookSysTest {
    private fun book(id: Int = 1, pages: Int = 250, rating: Double = 4.0,
                     genre: String = "fiction", mood: String = "light") =
        Book(id, "Book $id", "Author", genre, mood, pages, rating, 2000, "Description", false)

    @Test fun allMatchesGive100AndReasonsDescribeActualMatches() {
        val match = BookSys.rank(listOf(book()), "fiction", "light", "short").single()
        assertEquals(100, match.match)
        assertTrue(match.reason.contains("genre"))
        val mismatch = BookSys.rank(listOf(book(genre = "mystery", mood = "exciting", pages = 451)),
            "fiction", "light", "short").single()
        assertEquals(0, mismatch.match)
        assertFalse(mismatch.reason.contains("Matches"))
    }

    @Test fun shortAndMediumHaveCorrectPageBoundaries() {
        val books = listOf(250, 251, 450, 451).mapIndexed { i, pages -> book(i + 1, pages) }
        val short = BookSys.rank(books, "fiction", "light", "short").associate { it.book.pages to it.match }
        assertEquals(mapOf(250 to 100, 251 to 80, 450 to 80, 451 to 80), short)
        val medium = BookSys.rank(books, "fiction", "light", "medium").associate { it.book.pages to it.match }
        assertEquals(mapOf(250 to 80, 251 to 100, 450 to 100, 451 to 80), medium)
    }

    @Test fun anyLengthAddsTwentyPoints() {
        val row = BookSys.rank(listOf(book(pages = 900)), "fiction", "light", "any").single()
        assertEquals(100, row.match)
        assertTrue(row.reason.contains("Any length"))
    }

    @Test fun tiesUseRatingThenStableId() {
        val rows = BookSys.rank(listOf(book(3, rating = 4.5), book(2, rating = 4.0), book(1, rating = 4.5)),
            "fiction", "light", "short")
        assertEquals(listOf(1, 3, 2), rows.map { it.book.id })
    }

    @Test fun changingPreferencesChangesRankingLocally() {
        val books = listOf(book(1), book(2, genre = "mystery", mood = "exciting"))
        assertEquals(1, BookSys.rank(books, "fiction", "light", "short").first().book.id)
        assertEquals(2, BookSys.rank(books, "mystery", "exciting", "short").first().book.id)
    }
}
