package com.securechat.chatty.data.repository

import androidx.lifecycle.LiveData
import com.securechat.chatty.data.database.ContactDao
import com.securechat.chatty.data.database.MessageDao
import com.securechat.chatty.data.models.Contact
import com.securechat.chatty.data.models.Message

class ChatRepository(
    private val contactDao: ContactDao,
    private val messageDao: MessageDao
) {

    val allContacts: LiveData<List<Contact>> = contactDao.getAllContacts()

    fun getContactById(contactId: Int): LiveData<Contact> {
        return contactDao.getContactById(contactId)
    }

    fun getMessagesForContact(contactId: Int): LiveData<List<Message>> {
        return messageDao.getMessagesForContact(contactId)
    }

    suspend fun insertContact(contact: Contact) {
        contactDao.insertContact(contact)
    }

    suspend fun insertMessage(message: Message) {
        messageDao.insertMessage(message)
    }

    suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact)
    }
}