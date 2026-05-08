package com.example.agrismart.screens.messages

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

/* ---------------- DATA ---------------- */

data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val bio: String = "",
    val imageUrl: String = ""
)

data class Message(
    val id: String = "",
    val text: String = "",
    val sender: String = "",
    val receiver: String = "",
    val timestamp: Long = 0
)

data class ChatMeta(
    val users: List<String> = emptyList(),
    val lastMessage: String = "",
    val timestamp: Long = 0
)

/* ---------------- VIEWMODEL ---------------- */

class MessagesViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val currentUid get() = auth.currentUser?.uid ?: ""

    private fun chatId(u1: String, u2: String) =
        listOf(u1, u2).sorted().joinToString("_")

    /* -------- PROFILE -------- */

    fun saveProfile(username: String, bio: String, imageUrl: String) {
        val uid = currentUid
        if (uid.isBlank()) return

        val profile = UserProfile(
            uid = uid,
            username = username,
            email = auth.currentUser?.email ?: "",
            bio = bio,
            imageUrl = imageUrl
        )

        db.child("users").child(uid).setValue(profile)
    }

    fun getProfile(): Flow<UserProfile?> = callbackFlow {
        val ref = db.child("users").child(currentUid)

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

    /* -------- SEARCH USERS -------- */

    fun searchUsers(query: String): Flow<List<UserProfile>> = callbackFlow {

        val ref = db.child("users")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val users = snapshot.children.mapNotNull {
                    it.getValue(UserProfile::class.java)
                }.filter {
                    it.username.contains(query, true) &&
                            it.uid != currentUid
                }

                trySend(users)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /* -------- SEND MESSAGE -------- */

    fun sendMessage(text: String, receiverId: String) {

        if (currentUid.isBlank() || text.isBlank()) return

        val chatId = chatId(currentUid, receiverId)
        val id = db.child("chats").child(chatId).push().key ?: return

        val msg = Message(
            id = id,
            text = text,
            sender = currentUid,
            receiver = receiverId,
            timestamp = System.currentTimeMillis()
        )

        db.child("chats").child(chatId).child(id).setValue(msg)

        // 🔥 update inbox
        val meta = ChatMeta(
            users = listOf(currentUid, receiverId),
            lastMessage = text,
            timestamp = msg.timestamp
        )

        db.child("chat_meta").child(chatId).setValue(meta)
    }

    /* -------- GET MESSAGES -------- */

    fun getMessages(otherId: String): Flow<List<Message>> = callbackFlow {

        val ref = db.child("chats").child(chatId(currentUid, otherId))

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

    /* -------- GET INBOX -------- */

    fun getChats(): Flow<List<Pair<ChatMeta, UserProfile>>> = callbackFlow {

        val ref = db.child("chat_meta")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val list = mutableListOf<Pair<ChatMeta, UserProfile>>()

                snapshot.children.forEach { snap ->

                    val meta = snap.getValue(ChatMeta::class.java) ?: return@forEach

                    if (!meta.users.contains(currentUid)) return@forEach

                    val otherId = meta.users.first { it != currentUid }

                    db.child("users").child(otherId).get()
                        .addOnSuccessListener {

                            val user = it.getValue(UserProfile::class.java)

                            if (user != null) {
                                list.add(meta to user)
                            }
                        }
                }

                trySend(list.sortedByDescending { it.first.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}

/* ---------------- UI ---------------- */

@Composable
fun MessagesScreen() {

    val vm: MessagesViewModel = viewModel()

    var selectedUser by remember { mutableStateOf<UserProfile?>(null) }
    var search by remember { mutableStateOf("") }

    val chats by vm.getChats().collectAsState(initial = emptyList())
    val users by vm.searchUsers(search).collectAsState(initial = emptyList())

    if (selectedUser == null) {

        Column(
            Modifier.fillMaxSize().background(Color(0xFF0D1B1E)).padding(16.dp)
        ) {

            Text("Messages", color = Color.White, style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(10.dp))

            TextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search users...") }
            )

            LazyColumn {

                // 🔍 SEARCH RESULTS
                items(users) { user ->

                    Row(
                        Modifier.fillMaxWidth()
                            .clickable { selectedUser = user }
                            .padding(10.dp)
                    ) {

                        AsyncImage(
                            model = user.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.size(45.dp).clip(CircleShape)
                        )

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(user.username, color = Color.White)
                            Text(user.bio, color = Color.Gray)
                        }
                    }
                }

                // 💬 INBOX
                items(chats) { (meta, user) ->

                    Row(
                        Modifier.fillMaxWidth()
                            .clickable { selectedUser = user }
                            .padding(12.dp)
                    ) {

                        AsyncImage(
                            model = user.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp).clip(CircleShape)
                        )

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(user.username, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(meta.lastMessage, color = Color.Gray)
                        }
                    }
                }
            }
        }

    } else {

        val messages by vm.getMessages(selectedUser!!.uid)
            .collectAsState(initial = emptyList())

        var text by remember { mutableStateOf("") }

        Column(Modifier.fillMaxSize().background(Color(0xFF0D1B1E))) {

            // HEADER
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF1B2A2F)).padding(12.dp)
            ) {
                Icon(Icons.Default.ArrowBack, null,
                    modifier = Modifier.clickable { selectedUser = null },
                    tint = Color.White)

                Spacer(Modifier.width(10.dp))

                Text(selectedUser!!.username, color = Color.White)
            }

            // CHAT
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(10.dp)
            ) {

                items(messages) { msg ->

                    val isMe = msg.sender == FirebaseAuth.getInstance().currentUser?.uid

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {

                        Box(
                            Modifier.padding(6.dp)
                                .background(
                                    if (isMe) Color(0xFF4CAF50) else Color.DarkGray,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(msg.text, color = Color.White)
                        }
                    }
                }
            }

            // INPUT
            Row(Modifier.padding(8.dp)) {

                TextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {
                    vm.sendMessage(text, selectedUser!!.uid)
                    text = ""
                }) {
                    Icon(Icons.Default.Send, null)
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun Messagespreview(){
    MessagesScreen()
}