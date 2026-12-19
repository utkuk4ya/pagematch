package com.example.pagematch_project.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// One model for JSON, Room and the screen, as in WEEK14 Books.
@Entity(tableName = "books")
data class Book(
    @PrimaryKey var id: Int = 0,
    var title: String = "",
    var author: String = "",
    var genre: String = "",
    var mood: String = "",
    var pages: Int = 0,
    var rating: Double = -1.0,
    var year: Int? = null,
    var description: String = "",
    var isFeatured: Boolean = false,
)
