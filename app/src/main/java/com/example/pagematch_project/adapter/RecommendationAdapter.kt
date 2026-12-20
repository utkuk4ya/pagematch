package com.example.pagematch_project.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pagematch_project.R
import com.example.pagematch_project.databinding.*
import com.example.pagematch_project.model.*
import com.google.android.material.button.MaterialButton
import com.example.pagematch_project.ui.CoverBinder

class RecommendationAdapter(private val books: ArrayList<Recommendation>, private val savedIds: Set<Int>,
                            private val listener: Events) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface Events {
        fun onSave(book: Book)
        fun onDetails(row: Recommendation)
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
        val ctx = holder.itemView.context
        if (holder is ClassicViewHolder) {
            val b = holder.binding
            CoverBinder.bind(b.cover, book)
            b.tvBookTitle.text = book.title
            b.tvAuthors.text = book.author
            b.tvMetadata.text = BookSys.metadata(book)
            b.tvMatch.text = ctx.getString(R.string.pm_percent, row.match)
            b.progressMatch.progress = row.match
            b.tvReason.text = row.reason
            b.tvTags.text = ctx.getString(R.string.pm_pair, BookSys.genres[book.genre], BookSys.moods[book.mood])
            bindEvents(holder, b.root, b.btnSave, b.btnDetails, book)
        } else if (holder is FeaturedViewHolder) {
            val b = holder.binding
            CoverBinder.bind(b.cover, book)
            b.tvBookTitle.text = book.title
            b.tvAuthors.text = book.author
            b.tvMetadata.text = BookSys.metadata(book)
            b.tvPublishYear.text = book.year?.toString().orEmpty()
            b.tvMatch.text = ctx.getString(R.string.pm_percent, row.match)
            b.progressMatch.progress = row.match
            b.tvReason.text = row.reason
            b.tvTags.text = ctx.getString(R.string.pm_pair, BookSys.genres[book.genre], BookSys.moods[book.mood])
            bindEvents(holder, b.root, b.btnSave, b.btnDetails, book)
        }
    }

    private fun bindEvents(holder: RecyclerView.ViewHolder, root: View, save: MaterialButton, details: View, book: Book) {
        val saved = book.id in savedIds
        save.isEnabled = !saved
        save.setText(if (saved) R.string.pm_saved else R.string.pm_save)
        fun current(): Recommendation? {
            val position = holder.bindingAdapterPosition
            return if (position == RecyclerView.NO_POSITION) null else books.getOrNull(position)
        }
        root.setOnClickListener { current()?.let(listener::onDetails) }
        details.setOnClickListener { current()?.let(listener::onDetails) }
        save.setOnClickListener { current()?.let { listener.onSave(it.book) } }
        root.setOnLongClickListener { current()?.let { listener.onSave(it.book) }; true }
    }
}
