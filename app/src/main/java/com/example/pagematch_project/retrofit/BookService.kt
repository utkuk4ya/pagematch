package com.example.pagematch_project.retrofit

import com.example.pagematch_project.model.Book
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Url

interface BookService {
    @GET
    fun getBooks(@Url url: String): Call<List<Book>>
}
