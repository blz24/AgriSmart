package com.example.agrismart.data

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

/* ---------------- HELPERS ---------------- */

fun safeKey(email: String): String = email.replace(".", "_")

/* ---------------- DATA ---------------- */

data class Message(
    val id: String = "",
    val text: String = "",
    val sender: String = "",   // email
    val receiver: String = "", // email
    val timestamp: Long = 0
)

data class ChatPreview(
    val otherEmail: String = "",
    val otherUsername: String = "",
    val otherImage: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0
)

data class UserProfile(
    val email: String = "",
    val username: String = "",
    val imageUrl: String = "",
    val bio: String = ""
)

/* ---------------- VIEWMODEL ---------------- */

class MessageViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().reference

    private fun currentUser(): String? =
        FirebaseAuth.getInstance().currentUser?.email

    private fun chatId(u1: String, u2: String): String =
        listOf(safeKey(u1), safeKey(u2)).sorted().joinToString("_")

    /* ---------------- PROFILE ---------------- */

    fun saveProfile(username: String, bio: String, imageUrl: String) {

        val email = currentUser() ?: return

        val profile = UserProfile(
            email = email,
            username = username,
            bio = bio,
            imageUrl = imageUrl
        )

        db.child("users")
            .child(safeKey(email))
            .setValue(profile)
    }

    fun getProfile(email: String): Flow<UserProfile?> = callbackFlow {

        val ref = db.child("users").child(safeKey(email))

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(UserProfile::class.java))
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /* ---------------- SEND MESSAGE ---------------- */

    fun sendMessage(text: String, receiverEmail: String) {

        val sender = currentUser() ?: return

        if (text.isBlank()) return
        if (receiverEmail.isBlank()) return
        if (sender == receiverEmail) return

        val chatId = chatId(sender, receiverEmail)
        val id = db.child("chats").child(chatId).push().key ?: return

        val message = Message(
            id = id,
            text = text,
            sender = sender,
            receiver = receiverEmail,
            timestamp = System.currentTimeMillis()
        )

        db.child("chats")
            .child(chatId)
            .child(id)
            .setValue(message)

        val preview = mapOf(
            "lastMessage" to text,
            "timestamp" to message.timestamp,
            "users" to listOf(sender, receiverEmail)
        )

        db.child("chat_meta").child(chatId).setValue(preview)
    }

    /* ---------------- GET MESSAGES ---------------- */

    fun getMessages(otherUser: String): Flow<List<Message>> = callbackFlow {

        val sender = currentUser() ?: run {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val ref = db.child("chats").child(chatId(sender, otherUser))

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val list = snapshot.children.mapNotNull {
                    it.getValue(Message::class.java)
                }.sortedBy { it.timestamp }

                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /* ---------------- GET CHATS (WITH USER DATA) ---------------- */

    fun getChats(): Flow<List<ChatPreview>> = callbackFlow {

        val user = currentUser() ?: run {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val ref = db.child("chat_meta")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val chats = mutableListOf<ChatPreview>()

                snapshot.children.forEach { chat ->

                    val users = chat.child("users")
                        .getValue(object : GenericTypeIndicator<List<String>>() {}) ?: return@forEach

                    if (!users.contains(user)) return@forEach

                    val otherEmail = users.first { it != user }

                    val lastMessage = chat.child("lastMessage")
                        .getValue(String::class.java) ?: ""

                    val timestamp = chat.child("timestamp")
                        .getValue(Long::class.java) ?: 0L

                    chats.add(
                        ChatPreview(
                            otherEmail = otherEmail,
                            lastMessage = lastMessage,
                            timestamp = timestamp
                        )
                    )
                }

                trySend(chats.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /* ---------------- SEARCH USERS ---------------- */

    fun searchUsers(query: String): Flow<List<UserProfile>> = callbackFlow {

        if (query.isBlank()) {
            trySend(emptyList())
            return@callbackFlow
        }

        val ref = db.child("users")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val list = snapshot.children.mapNotNull {
                    it.getValue(UserProfile::class.java)
                }.filter {
                    it.username.contains(query, true)
                }

                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}