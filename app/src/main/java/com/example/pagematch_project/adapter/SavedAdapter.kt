package com.example.pagematch_project.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pagematch_project.R
import com.example.pagematch_project.databinding.ItemLibraryBookBinding
import com.example.pagematch_project.model.Book
import com.example.pagematch_project.model.BookSys
import com.example.pagematch_project.ui.CoverBinder

class SavedAdapter(private val books: ArrayList<Book>, private val onRemove: (Book) -> Unit) :
    RecyclerView.Adapter<SavedAdapter.Holder>() {
    inner class Holder(val binding: ItemLibraryBookBinding) : RecyclerView.ViewHolder(binding.root)
    override fun getItemCount() = books.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemLibraryBookBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val book = books[position]
        val b = holder.binding
        CoverBinder.bind(b.cover, book)
        b.tvBookTitle.text = book.title
        b.tvAuthors.text = book.author
        b.tvMetadata.text = b.root.context.getString(R.string.pm_pair, BookSys.genres[book.genre], BookSys.metadata(book))
        b.btnRemove.contentDescription = b.root.context.getString(R.string.pm_remove_named, book.title)
        b.btnRemove.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onRemove(books[index])
        }
    }
}
