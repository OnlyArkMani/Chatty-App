package com.securechat.chatty.ui.contacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.securechat.chatty.data.database.ChatDatabase
import com.securechat.chatty.data.models.Contact
import com.securechat.chatty.data.repository.ChatRepository
import kotlinx.coroutines.launch

class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    val allContacts: LiveData<List<Contact>>

    init {
        val database = ChatDatabase.getDatabase(application)
        repository = ChatRepository(database.contactDao(), database.messageDao())
        allContacts = repository.allContacts

        // Initialize with sample data if empty
        viewModelScope.launch {
            initializeSampleData()
        }
    }

    fun insertContact(contact: Contact) = viewModelScope.launch {
        repository.insertContact(contact)
    }

    private suspend fun initializeSampleData() {
        // Check if we need to add sample contacts
        val sampleContacts = listOf(
            Contact(name = "Ark Mani", status = "Start chatting...", avatarColor = "#4FC3F7", lastMessageTime = "3:30"),
            Contact(name = "Ethan", status = "Hey there!", avatarColor = "#81C784", lastMessageTime = "2:15"),
            Contact(name = "Olivia", status = "Let's meet tomorrow", avatarColor = "#FFB74D", lastMessageTime = "Wed"),
            Contact(name = "Emily", status = "Good evening!", avatarColor = "#E57373", lastMessageTime = "Tue")
        )

        sampleContacts.forEach { contact ->
            repository.insertContact(contact)
        }
    }
}