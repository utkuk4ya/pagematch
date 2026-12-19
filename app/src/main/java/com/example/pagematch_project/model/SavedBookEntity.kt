package com.example.pagematch_project.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_books")
data class SavedBookEntity(@PrimaryKey val bookId: Int, val savedAt: Long)
