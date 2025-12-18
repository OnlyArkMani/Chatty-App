package com.securechat.chatty.ui.adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.securechat.chatty.R
import com.securechat.chatty.data.models.Contact

class ContactsAdapter(
    private val onContactClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ContactViewHolder>() {

    private var contacts = listOf<Contact>()

    fun submitList(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(contacts[position])
    }

    override fun getItemCount() = contacts.size

    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val avatarCircle: TextView = itemView.findViewById(R.id.avatarCircle)
        private val contactName: TextView = itemView.findViewById(R.id.contactName)
        private val contactStatus: TextView = itemView.findViewById(R.id.contactStatus)
        private val timeText: TextView = itemView.findViewById(R.id.timeText)

        fun bind(contact: Contact) {
            contactName.text = contact.name
            contactStatus.text = contact.status
            timeText.text = contact.lastMessageTime

            // Set avatar initial
            avatarCircle.text = contact.name.first().toString().uppercase()

            // Set avatar color
            val drawable = avatarCircle.background as GradientDrawable
            drawable.setColor(Color.parseColor(contact.avatarColor))

            itemView.setOnClickListener {
                onContactClick(contact)
            }
        }
    }
}