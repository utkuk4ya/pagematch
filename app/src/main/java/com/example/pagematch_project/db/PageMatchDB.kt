package com.example.pagematch_project.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.SavedBookEntity

@Database(entities = [Book::class, SavedBookEntity::class], version = 1, exportSchema = false)
abstract class PageMatchDB : RoomDatabase() {
    abstract fun bookDao(): BookDao

    companion object {
        @Volatile private var instance: PageMatchDB? = null
        fun getInstance(context: Context): PageMatchDB = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, PageMatchDB::class.java,
                "pagematch_minimum.db").build().also { instance = it }
        }
    }
}
