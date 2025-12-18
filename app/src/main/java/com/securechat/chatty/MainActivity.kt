package com.securechat.chatty.ui.contacts

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import android.view.LayoutInflater
import android.widget.Toast
import com.securechat.chatty.R
import com.securechat.chatty.data.models.Contact
import com.securechat.chatty.ui.adapters.ContactsAdapter
import com.securechat.chatty.ui.chat.ChatActivity
import com.securechat.chatty.utils.ThemeManager

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: ContactsViewModel
    private lateinit var adapter: ContactsAdapter
    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before calling super.onCreate
        themeManager = ThemeManager(this)
        AppCompatDelegate.setDefaultNightMode(themeManager.getThemeMode())

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[ContactsViewModel::class.java]

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeContacts()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.inflateMenu(R.menu.main_menu)
        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_theme -> {
                    toggleTheme()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.contactsRecyclerView)
        adapter = ContactsAdapter { contact -> openChat(contact) }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupFab() {
        val fab = findViewById<FloatingActionButton>(R.id.fabNewChat)
        fab.setOnClickListener { showNewContactDialog() }
    }

    private fun observeContacts() {
        viewModel.allContacts.observe(this) { contacts ->
            adapter.submitList(contacts)
        }
    }

    private fun openChat(contact: Contact) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("CONTACT_ID", contact.id)
            putExtra("CONTACT_NAME", contact.name)
            putExtra("CONTACT_COLOR", contact.avatarColor)
        }
        startActivity(intent)
    }

    private fun toggleTheme() {
        themeManager.toggleTheme()
        recreate()
    }

    private fun showNewContactDialog() {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_new_contact, null)

        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.contactNameInput)

        MaterialAlertDialogBuilder(this)
            .setTitle("New Contact")
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                val name = nameInput.text?.toString()?.trim()
                if (!name.isNullOrEmpty()) {
                    val colors = listOf("#4FC3F7", "#81C784", "#FFB74D", "#E57373", "#BA68C8")
                    val contact = Contact(
                        id = 0,
                        name = name,
                        status = "Start chatting...",
                        avatarColor = colors.random(),
                        lastMessageTime = ""
                    )
                    viewModel.insertContact(contact)
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
