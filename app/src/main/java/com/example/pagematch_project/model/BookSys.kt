package com.example.pagematch_project.model

import com.google.gson.Gson
import java.io.Reader
import java.util.Locale

object BookSys {
    val genres = mapOf("fiction" to "Fiction", "fantasy" to "Fantasy",
        "mystery" to "Mystery", "nonfiction" to "Nonfiction")
    val moods = mapOf("light" to "Light", "thoughtful" to "Thoughtful", "exciting" to "Exciting")

    fun readBooks(reader: Reader): List<Book> {
        val books = Gson().fromJson(reader, Array<Book>::class.java)?.toList()
            ?: throw IllegalArgumentException("Book JSON is empty")
        validate(books)
        return books
    }

    fun validate(books: List<Book>) {
        require(books.size in 20..30) { "The catalog must contain 20–30 books" }
        require(books.map { it.id }.toSet().size == books.size) { "Duplicate book ID" }
        for (book in books) {
            require(book.id > 0 && book.pages > 0 && book.rating.isFinite() && book.rating in 0.0..5.0) {
                "Invalid book ID, page count, or rating"
            }
            require(!book.title.isNullOrBlank() && !book.author.isNullOrBlank() && !book.description.isNullOrBlank()) {
                "Missing title, author, or description"
            }
            require(book.genre in genres && book.mood in moods) { "Invalid genre or mood" }
            require(book.year == null || book.year in -4000..2100) { "Invalid publication year" }
        }
        require(books.any { it.isFeatured } && books.any { !it.isFeatured }) { "The catalog must include both card types" }
    }

    fun rank(books: List<Book>, genre: String, mood: String, length: String): List<Recommendation> {
        require(genre in genres && mood in moods && length in listOf("short", "medium", "any"))
        val result = ArrayList<Recommendation>()
        for (book in books) {
            var score = 0
            val reasons = ArrayList<String>()
            if (book.genre == genre) { score += 50; reasons.add("Matches your genre (+50)") }
            if (book.mood == mood) { score += 30; reasons.add("Matches your reading mood (+30)") }
            val lengthMatches = when (length) {
                "short" -> book.pages <= 250
                "medium" -> book.pages in 251..450
                else -> true
            }
            if (lengthMatches) {
                score += 20
                reasons.add(if (length == "any") "Any length is allowed (+20)" else "Matches your preferred length (+20)")
            }
            val reason = if (reasons.isEmpty()) "No direct match for your preferences." else reasons.joinToString(" · ")
            result.add(Recommendation(book, score, reason))
        }
        return result.sortedWith(compareByDescending<Recommendation> { it.match }
            .thenByDescending { it.book.rating }.thenBy { it.book.id })
    }

    fun metadata(book: Book) = "${book.pages} pages · ${String.format(Locale.ENGLISH, "%.2f", book.rating)} / 5"
}
