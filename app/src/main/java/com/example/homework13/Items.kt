package com.example.homework13

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.homework13.databinding.ItemHeaderBinding
import com.example.homework13.databinding.ItemNoteBinding
import com.example.homework13.databinding.ItemPhotoBinding

sealed class ListItem {
    data class Header(val title: String) : ListItem()
    data class Photo(val title: String, val imageRes: Int, var liked: Boolean = false) : ListItem()
    data class Note(val title: String, val text: String, var liked: Boolean = false) : ListItem()
}

class ItemsAdapter(
    private val items: MutableList<ListItem>,
    private val onItemClick: (ListItem) -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_PHOTO = 1
        const val TYPE_NOTE = 2
    }

    private fun starFor(liked: Boolean) =
        if (liked) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off

    override fun getItemViewType(position: Int) = when (items[position]) {
        is ListItem.Header -> TYPE_HEADER
        is ListItem.Photo -> TYPE_PHOTO
        is ListItem.Note -> TYPE_NOTE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderHolder(ItemHeaderBinding.inflate(inflater, parent, false))
            TYPE_PHOTO -> PhotoHolder(ItemPhotoBinding.inflate(inflater, parent, false))
            else -> NoteHolder(ItemNoteBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ListItem.Header -> (holder as HeaderHolder).binding.headerText.text = item.title
            is ListItem.Photo -> (holder as PhotoHolder).bind(item)
            is ListItem.Note -> (holder as NoteHolder).bind(item)
        }
    }

    override fun getItemCount() = items.size

    // Adds an item right below the header
    fun addBelowHeader(item: ListItem) {
        items.add(1, item)
        notifyItemInserted(1)
    }

    // Feature: swipe to delete (and restore with Undo)
    fun removeAt(position: Int): ListItem {
        val removed = items.removeAt(position)
        notifyItemRemoved(position)
        return removed
    }

    fun insertAt(position: Int, item: ListItem) {
        items.add(position, item)
        notifyItemInserted(position)
    }

    // Feature: drag and drop to reorder
    fun move(from: Int, to: Int) {
        val item = items.removeAt(from)
        items.add(to, item)
        notifyItemMoved(from, to)
    }

    inner class HeaderHolder(val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.root)

    inner class PhotoHolder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ListItem.Photo) {
            binding.image.setImageResource(item.imageRes)
            binding.title.text = item.title
            binding.like.setImageResource(starFor(item.liked))
            binding.like.setOnClickListener {
                item.liked = !item.liked
                binding.like.setImageResource(starFor(item.liked))
            }
            binding.root.setOnClickListener { onItemClick(item) }   // Feature: tap on an item
        }
    }

    inner class NoteHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ListItem.Note) {
            binding.title.text = item.title
            binding.text.text = item.text
            binding.like.setImageResource(starFor(item.liked))
            binding.like.setOnClickListener {
                item.liked = !item.liked
                binding.like.setImageResource(starFor(item.liked))
            }
            binding.root.setOnClickListener { onItemClick(item) }   // Feature: tap on an item
        }
    }
}