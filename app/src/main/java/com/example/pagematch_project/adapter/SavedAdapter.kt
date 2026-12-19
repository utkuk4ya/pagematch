package com.example.pagematch_project.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pagematch_project.R
import com.example.pagematch_project.databinding.ItemLibraryBookBinding
import com.example.pagematch_project.model.Book

class SavedAdapter(private val books: ArrayList<Book>, private val onRemove: (Int) -> Unit) :
    RecyclerView.Adapter<SavedAdapter.Holder>() {
    inner class Holder(val binding: ItemLibraryBookBinding) : RecyclerView.ViewHolder(binding.root)
    override fun getItemCount() = books.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemLibraryBookBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val book = books[position]
        holder.binding.tvBookTitle.text = book.title
        holder.binding.tvAuthors.text = book.author
        holder.binding.tvShelf.setText(R.string.pm_saved_heading)
        holder.binding.btnRemove.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onRemove(books[index].id)
        }
    }
}
