package com.securechat.chatty.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.securechat.chatty.data.database.ChatDatabase
import com.securechat.chatty.data.models.Contact
import com.securechat.chatty.data.models.Message
import com.securechat.chatty.data.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel(application: Application, private val contactId: Int) : AndroidViewModel(application) {

    private val repository: ChatRepository
    val messages: LiveData<List<Message>>
    val contact: LiveData<Contact>

    init {
        val database = ChatDatabase.getDatabase(application)
        repository = ChatRepository(database.contactDao(), database.messageDao())
        messages = repository.getMessagesForContact(contactId)
        contact = repository.getContactById(contactId)
    }

    fun sendMessage(content: String) = viewModelScope.launch {
        val message = Message(
            contactId = contactId,
            content = content,
            timestamp = System.currentTimeMillis(),
            isSent = true,
            isDelivered = true
        )
        repository.insertMessage(message)

        // Update contact last message time
        contact.value?.let { currentContact ->
            val updatedContact = currentContact.copy(
                status = content,
                lastMessageTime = getCurrentTime()
            )
            repository.updateContact(updatedContact)
        }

        // Simulate received message after delay
        simulateReceivedMessage()
    }

    private suspend fun simulateReceivedMessage() {
        delay(2000) // Wait 2 seconds
        val responses = listOf(
            "Hi there!",
            "Hello!",
            "How are you?",
            "That sounds great!",
            "Thanks for letting me know",
            "Okay, got it!"
        )

        val message = Message(
            contactId = contactId,
            content = responses.random(),
            timestamp = System.currentTimeMillis(),
            isSent = false
        )
        repository.insertMessage(message)

        // Update contact status
        contact.value?.let { currentContact ->
            val updatedContact = currentContact.copy(
                status = message.content,
                lastMessageTime = getCurrentTime()
            )
            repository.updateContact(updatedContact)
        }
    }

    private fun getCurrentTime(): String {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR)
        val minute = calendar.get(java.util.Calendar.MINUTE)
        return String.format("%d:%02d", hour, minute)
    }
}