package com.securechat.chatty.ui.chat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.securechat.chatty.R
import com.securechat.chatty.ui.adapters.MessagesAdapter
import com.securechat.chatty.utils.ThemeManager

class ChatActivity : AppCompatActivity() {

    private lateinit var viewModel: ChatViewModel
    private lateinit var adapter: MessagesAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: ImageButton
    private var contactId: Int = -1

    companion object {
        private const val CHANNEL_ID = "chatty_messages"
        private const val NOTIFICATION_ID = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme
        val themeManager = ThemeManager(this)
        AppCompatDelegate.setDefaultNightMode(themeManager.getThemeMode())

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        contactId = intent.getIntExtra("CONTACT_ID", -1)
        val contactName = intent.getStringExtra("CONTACT_NAME") ?: ""
        val contactColor = intent.getStringExtra("CONTACT_COLOR") ?: "#4FC3F7"

        if (contactId == -1) {
            finish()
            return
        }

        val factory = ChatViewModelFactory(application, contactId)
        viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]

        createNotificationChannel()
        setupToolbar(contactName, contactColor)
        setupRecyclerView()
        setupMessageInput()
        observeMessages()
    }

    private fun setupToolbar(contactName: String, contactColor: String) {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val avatarCircle = toolbar.findViewById<TextView>(R.id.avatarCircleToolbar)
        val nameText = toolbar.findViewById<TextView>(R.id.contactNameToolbar)

        nameText.text = contactName
        avatarCircle.text = contactName.first().toString().uppercase()

        val drawable = avatarCircle.background as GradientDrawable
        drawable.setColor(Color.parseColor(contactColor))
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.messagesRecyclerView)
        adapter = MessagesAdapter()
        recyclerView.adapter = adapter

        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
    }

    private fun setupMessageInput() {
        messageInput = findViewById(R.id.messageInput)
        sendButton = findViewById(R.id.sendButton)

        sendButton.setOnClickListener {
            val message = messageInput.text.toString().trim()
            if (message.isNotEmpty()) {
                viewModel.sendMessage(message)
                messageInput.text.clear()
            }
        }
    }

    private fun observeMessages() {
        viewModel.messages.observe(this) { messages ->
            adapter.submitList(messages)
            if (messages.isNotEmpty()) {
                recyclerView.smoothScrollToPosition(messages.size - 1)

                // Show notification for received messages
                val lastMessage = messages.lastOrNull()
                if (lastMessage != null && !lastMessage.isSent) {
                    showNotification(lastMessage.content)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Messages"
            val descriptionText = "New message notifications"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(message: String) {
        val contactName = intent.getStringExtra("CONTACT_NAME") ?: "Contact"

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(contactName)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }
}