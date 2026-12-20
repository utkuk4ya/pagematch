package com.example.pagematch_project.retrofit

import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.BookSys
import com.google.gson.Gson
import com.google.gson.JsonArray
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.net.ServerSocket
import kotlin.concurrent.thread

class CatalogTest {
    private fun payload() = File("src/main/assets/books.json").readText(Charsets.UTF_8)
    private fun rows() = BookSys.readBooks(payload().reader())

    @Test fun publicFileAndBootstrapContainTheSame24Books() {
        assertEquals(
            Gson().fromJson(File("../catalog/books.json").readText(Charsets.UTF_8), JsonArray::class.java),
            Gson().fromJson(payload(), JsonArray::class.java),
        )
        val books = rows()
        assertEquals(24, books.size)
        assertEquals((1..24).toSet(), books.map { it.id }.toSet())
        assertEquals(6, books.count { it.isFeatured })
        assertEquals(BookSys.genres.keys, books.map { it.genre }.toSet())
    }

    @Test fun missingFieldsInvalidValuesAndDuplicateIdsAreRejected() {
        val json = Gson().fromJson(payload(), JsonArray::class.java)
        json[0].asJsonObject.remove("title")
        try { BookSys.readBooks(json.toString().reader()); fail("Missing title accepted") }
        catch (_: IllegalArgumentException) { }
        val valid = rows()
        val invalid = listOf(
            valid.toMutableList().also { it[0] = it[0].copy(genre = "unknown") },
            valid.toMutableList().also { it[0] = it[0].copy(pages = 0) },
            valid.toMutableList().also { it[0] = it[0].copy(rating = Double.NaN) },
            valid.toMutableList().also { it[1] = it[1].copy(id = it[0].id) },
        )
        for (books in invalid) {
            try { BookSys.validate(books); fail("Invalid payload accepted") }
            catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun emptyOrSingleCardTypeCatalogsAreRejected() {
        for (books in listOf(emptyList(), rows().map { it.copy(isFeatured = false) })) {
            try { BookSys.validate(books); fail("Invalid catalog accepted") }
            catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun productionEndpointRequiresHttpsWithoutEmbeddedCredentials() {
        assertEquals("https://jsonkeeper.com/b/ABCDE", Constants.requireHttps(" https://jsonkeeper.com/b/ABCDE "))
        for (bad in listOf("", "http://example.com/books.json", "https://user:secret@example.com/books.json")) {
            try { Constants.requireHttps(bad); fail("Invalid URL accepted") }
            catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun realRetrofitCallParsesAnHttpJsonArray() {
        val server = ServerSocket(0)
        val body = payload().toByteArray(Charsets.UTF_8)
        val responder = thread(isDaemon = true) {
            server.accept().use { socket ->
                val reader = socket.getInputStream().bufferedReader(Charsets.US_ASCII)
                while (true) { val line = reader.readLine() ?: break; if (line.isEmpty()) break }
                val headers = "HTTP/1.1 200 OK\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n"
                socket.getOutputStream().write(headers.toByteArray(Charsets.US_ASCII))
                socket.getOutputStream().write(body)
                socket.getOutputStream().flush()
            }
        }
        try {
            val service = ApiClient.getClient().create(BookService::class.java)
            val response = service.getBooks("http://127.0.0.1:${server.localPort}/books.json").execute()
            assertTrue(response.isSuccessful)
            val books: List<Book> = requireNotNull(response.body())
            BookSys.validate(books)
            assertEquals(24, books.size)
            assertEquals("The Great Gatsby", books.first().title)
        } finally { server.close(); responder.join(1000) }
    }
}
