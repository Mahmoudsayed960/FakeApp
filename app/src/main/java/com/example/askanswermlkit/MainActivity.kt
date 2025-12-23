// MainActivity.kt
package com.example.askanswermlkit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.askanswermlkit.databinding.ActivityMainBinding
import com.google.mlkit.nl.smartreply.SmartReply
import com.google.mlkit.nl.smartreply.SmartReplyGenerator
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult
import com.google.mlkit.nl.smartreply.TextMessage

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var messagesAdapter: MessagesAdapter
    private lateinit var smartReplyClient: SmartReplyGenerator
    private val conversation = mutableListOf<TextMessage>()
    private val messages = mutableListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSmartReply()
        setupRecyclerView()
        setupClickListeners()

        // Add some sample messages to start the conversation
//        addSampleMessages()
    }

    private fun setupSmartReply() {
        smartReplyClient = SmartReply.getClient()
    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter(messages) { suggestion ->
            // When user clicks on a suggestion, add it as their message
            addMessage(suggestion, isUser = true)
//            generateSmartReplies()
        }

        binding.recyclerViewMessages.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = messagesAdapter
        }
    }

    private fun setupClickListeners() {
        binding.buttonSend.setOnClickListener {
            val messageText = binding.editTextMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                addMessage(messageText, isUser = true)
                binding.editTextMessage.text.clear()
//                generateSmartReplies()
            }
        }

        binding.buttonClearConversation.setOnClickListener {
            clearConversation()
        }

        binding.buttonAddRemoteMessage.setOnClickListener {
            // Simulate receiving a message from another person
            val remoteMsgText = binding.editTextRemoteMessage.text.toString().trim()
            if (remoteMsgText.isNotEmpty()) {
                addMessage(remoteMsgText, isUser = false)
                binding.editTextRemoteMessage.text.clear()
//                generateSmartReplies()
            }
        }
    }

    private fun addSampleMessages() {
        // Add some initial conversation to demonstrate Smart Reply

        // Generate replies for the current conversation state
//        generateSmartReplies()
    }

    private fun addMessage(text: String, isUser: Boolean, showSuggestions: Boolean = true) {
        // Add to ML Kit conversation history
        val timestamp = System.currentTimeMillis()
        val textMessage = if (isUser) {
            TextMessage.createForLocalUser(text, timestamp)
        } else {
            TextMessage.createForRemoteUser(text, timestamp, "remote_user")
        }
        conversation.add(textMessage)

        // Add to display messages
        messages.add(Message(text, isUser, timestamp))
        messagesAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerViewMessages.scrollToPosition(messages.size - 1)

        if (showSuggestions) {
            generateSmartReplies()
        }
    }

    private fun generateSmartReplies() {
        if (conversation.isEmpty()) return

        // Clear previous suggestions
        clearSuggestions()

        smartReplyClient.suggestReplies(conversation)
            .addOnSuccessListener { result ->
                when (result.status) {
                    SmartReplySuggestionResult.STATUS_SUCCESS -> {
                        val suggestions = result.suggestions.map { it.text }
                        displaySuggestions(suggestions)

                        // Log for debugging
                        binding.textViewStatus.text = "Generated ${suggestions.size} suggestions"
                    }
                    SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE -> {
                        binding.textViewStatus.text = "Language not supported"
                    }
                    SmartReplySuggestionResult.STATUS_NO_REPLY -> {
                        binding.textViewStatus.text = "No suitable replies found"
                    }
                }
            }
            .addOnFailureListener { exception ->
                binding.textViewStatus.text = "Error: ${exception.message}"
                Toast.makeText(this, "Failed to generate replies: ${exception.message}",
                    Toast.LENGTH_SHORT).show()
            }
    }

    private fun displaySuggestions(suggestions: List<String>) {
        if (suggestions.isNotEmpty()) {
            // Add suggestions as a special message type
            messages.add(Message("", isUser = false, System.currentTimeMillis(), suggestions))
            messagesAdapter.notifyItemInserted(messages.size - 1)
            binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
        }
    }

    private fun clearSuggestions() {
        // Remove any existing suggestion messages
        val iterator = messages.iterator()
        var index = 0
        while (iterator.hasNext()) {
            val message = iterator.next()
            if (message.suggestions.isNotEmpty()) {
                iterator.remove()
                messagesAdapter.notifyItemRemoved(index)
                index--
            }
            index++
        }
    }

    private fun clearConversation() {
        conversation.clear()
        messages.clear()
        messagesAdapter.notifyDataSetChanged()
        binding.textViewStatus.text = "Conversation cleared"

        // Add sample messages again
//        addSampleMessages()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Close the client when activity is destroyed
        smartReplyClient.close()
    }
}

