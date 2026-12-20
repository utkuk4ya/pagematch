package com.example.pagematch_project.ui

import com.example.pagematch_project.R
import com.example.pagematch_project.databinding.ViewCoverBinding
import com.example.pagematch_project.model.Book

object CoverBinder {
    fun bind(cover: ViewCoverBinding, book: Book) {
        cover.root.setBackgroundResource(when (book.genre) {
            "fantasy" -> R.drawable.pm_cover_fantasy
            "mystery" -> R.drawable.pm_cover_mystery
            "nonfiction" -> R.drawable.pm_cover_nonfiction
            else -> R.drawable.pm_cover_fiction
        })
        cover.tvCoverTitle.text = book.title
        cover.tvCoverAuthor.text = book.author
    }
}
