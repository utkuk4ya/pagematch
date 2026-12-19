package com.example.pagematch_project.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pagematch_project.databinding.*
import com.example.pagematch_project.model.*

class RecommendationAdapter(private val books: ArrayList<Recommendation>, private val listener: Events) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface Events {
        fun onSave(book: Book)
        fun onDetails(book: Book)
    }

    inner class ClassicViewHolder(val binding: ItemRecommendationClassicBinding) : RecyclerView.ViewHolder(binding.root)
    inner class FeaturedViewHolder(val binding: ItemRecommendationFeaturedBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemCount() = books.size
    override fun getItemViewType(position: Int) = if (books[position].book.isFeatured) 1 else 0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 1) FeaturedViewHolder(ItemRecommendationFeaturedBinding.inflate(inflater, parent, false))
        else ClassicViewHolder(ItemRecommendationClassicBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val row = books[position]
        val book = row.book
        if (holder is ClassicViewHolder) {
            val b = holder.binding
            b.tvBookTitle.text = book.title
            b.tvAuthors.text = book.author
            b.tvMetadata.text = BookSys.metadata(book)
            b.tvMatch.text = "${row.match}%"
            b.progressMatch.progress = row.match
            b.tvReason.text = row.reason
            b.tvTags.text = "${BookSys.genres[book.genre]} · ${BookSys.moods[book.mood]}"
            bindEvents(holder, b.root, b.btnSave, b.btnDetails)
        } else if (holder is FeaturedViewHolder) {
            val b = holder.binding
            b.tvBookTitle.text = book.title
            b.tvAuthors.text = book.author
            b.tvMetadata.text = BookSys.metadata(book)
            b.tvPublishYear.text = book.year?.toString().orEmpty()
            b.tvMatch.text = "${row.match}%"
            b.progressMatch.progress = row.match
            b.tvReason.text = row.reason
            b.tvTags.text = "${BookSys.genres[book.genre]} · ${BookSys.moods[book.mood]}"
            bindEvents(holder, b.root, b.btnSave, b.btnDetails)
        }
    }

    private fun bindEvents(holder: RecyclerView.ViewHolder, root: View, save: View, details: View) {
        fun current(): Book? {
            val position = holder.bindingAdapterPosition
            return if (position == RecyclerView.NO_POSITION) null else books.getOrNull(position)?.book
        }
        root.setOnClickListener { current()?.let(listener::onDetails) }
        details.setOnClickListener { current()?.let(listener::onDetails) }
        save.setOnClickListener { current()?.let(listener::onSave) }
        root.setOnLongClickListener { current()?.let(listener::onSave); true }
    }
}
