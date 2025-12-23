// MessagesAdapter.kt
package com.example.askanswermlkit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.askanswermlkit.databinding.ItemMessageBinding
import com.example.askanswermlkit.databinding.ItemSuggestionsBinding

import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

class MessagesAdapter(
    private val messages: List<Message>,
    private val onSuggestionClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_MESSAGE = 0
        private const val VIEW_TYPE_SUGGESTIONS = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].suggestions.isNotEmpty()) {
            VIEW_TYPE_SUGGESTIONS
        } else {
            VIEW_TYPE_MESSAGE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_SUGGESTIONS -> {
                val binding = ItemSuggestionsBinding.inflate(inflater, parent, false)
                SuggestionsViewHolder(binding)
            }
            else -> {
                val binding = ItemMessageBinding.inflate(inflater, parent, false)
                MessageViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MessageViewHolder -> holder.bind(messages[position])
            is SuggestionsViewHolder -> holder.bind(messages[position], onSuggestionClick)
        }
    }

    override fun getItemCount() = messages.size

    class MessageViewHolder(private val binding: ItemMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        fun bind(message: Message) {
            binding.textViewMessage.text = message.text
            binding.textViewTime.text = timeFormat.format(Date(message.timestamp))

            // Style based on user type
            val context = binding.root.context
            if (message.isUser) {
                binding.cardView.setCardBackgroundColor(
                    context.getColor(R.color.user_message_background)
                )
                binding.root.setPadding(100, 8, 16, 8)
            } else {
                binding.cardView.setCardBackgroundColor(
                    context.getColor(R.color.other_message_background)
                )
                binding.root.setPadding(16, 8, 100, 8)
            }
        }
    }

    class SuggestionsViewHolder(private val binding: ItemSuggestionsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message, onSuggestionClick: (String) -> Unit) {
            binding.chipGroup.removeAllViews()

            message.suggestions.forEach { suggestion ->
                val chip = Chip(binding.root.context).apply {
                    text = suggestion
                    isClickable = true
                    isCheckable = false
                    setOnClickListener {
                        onSuggestionClick(suggestion)
                    }
                }
                binding.chipGroup.addView(chip)
            }
        }
    }
}