package com.example.homework13

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.homework13.databinding.FragmentListBinding
import com.google.android.material.snackbar.Snackbar

class ListFragment : Fragment() {
    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private var counter = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val items = mutableListOf(
            ListItem.Header("My collection"),
            ListItem.Photo("Gallery", android.R.drawable.ic_menu_gallery),
            ListItem.Note("Idea", "Learn RecyclerView and CardView"),
            ListItem.Photo("Camera", android.R.drawable.ic_menu_camera),
            ListItem.Note("Reminder", "Swipe to delete, long-press to drag"),
            ListItem.Photo("Compass", android.R.drawable.ic_menu_compass)
        )

        // Feature 3: tap on an item shows its info
        val adapter = ItemsAdapter(items) { item ->
            val text = when (item) {
                is ListItem.Photo -> "Photo: ${item.title}"
                is ListItem.Note -> "Note: ${item.title} - ${item.text}"
                is ListItem.Header -> item.title
            }
            Snackbar.make(binding.root, text, Snackbar.LENGTH_SHORT)
                .setAnchorView(binding.fab)
                .show()
        }
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        // Features 1 and 2: swipe to delete + drag and drop
        val touchCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            // The header stays in place: no drag and no swipe
            override fun getMovementFlags(
                recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder
            ): Int {
                return if (viewHolder.itemViewType == ItemsAdapter.TYPE_HEADER) 0
                else super.getMovementFlags(recyclerView, viewHolder)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                if (target.itemViewType == ItemsAdapter.TYPE_HEADER) return false
                adapter.move(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val removed = adapter.removeAt(position)
                Snackbar.make(binding.root, "Item deleted", Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fab)
                    .setAction("Undo") { adapter.insertAt(position, removed) }
                    .show()
            }
        }
        ItemTouchHelper(touchCallback).attachToRecyclerView(binding.recycler)

        // FAB: adds a new item (required by the task)
        binding.fab.setOnClickListener {
            val newItem = if (counter % 2 == 1) {
                ListItem.Photo("New photo #$counter", android.R.drawable.ic_menu_slideshow)
            } else {
                ListItem.Note("New note #$counter", "Added with the FAB")
            }
            counter++
            adapter.addBelowHeader(newItem)
            binding.recycler.scrollToPosition(0)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}