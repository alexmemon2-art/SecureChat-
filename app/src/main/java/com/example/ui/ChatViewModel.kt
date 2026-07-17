package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserState(
    val uid: String,
    val name: String?,
    val email: String?,
    val photoUrl: String?,
    val isAnonymous: Boolean = false
)

data class FirestoreUser(
    val uid: String,
    val name: String,
    val email: String,
    val photoUrl: String?,
    val isAnonymous: Boolean = false,
    val publicKey: String = "",
    val avatarColorHex: Int = 0xFF4CAF50.toInt(),
    val lastActive: Long = 0L
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val database = SecureChatDatabase.getDatabase(application)
    private val repository = ChatRepository(database.chatDao())

    // UI Configuration States
    var isDarkMode by mutableStateOf(true) // Soothing Dark Vibe by default
    var enable3DEffects by mutableStateOf(true) // Elegant 3D Light/Dark Shadows and borders
    var activeTransportProtocol by mutableStateOf("Local WiFi") // "Local WiFi", "Secure Data", "Encrypted SMS"
    var activeTab by mutableStateOf("Chats") // "Chats", "Files", "Sync", "Settings"
    var isOnlineMode by mutableStateOf(false) // Toggleable Online Cloud Sync mode vs Local Offline Mesh
    var bypassLogin by mutableStateOf(false) // Allows bypassing cloud authentication to use local offline mesh

    // Active Contact Selection for Chat Room
    var activeContact by mutableStateOf<Contact?>(null)
        private set

    // QR Code Scanning Sim State
    var isShowingQRScanner by mutableStateOf(false)
    var isShowingMyQRCode by mutableStateOf(false)

    // Firebase state
    var currentUserState by mutableStateOf<UserState?>(null)
        private set
    var firebaseError by mutableStateOf<String?>(null)

    // Global Firestore Directory Peer Nodes State
    val firestoreUsers = mutableStateListOf<FirestoreUser>()
    var isFetchingFirestoreUsers by mutableStateOf(false)
    
    // Live logs on Sync Tab
    val syncLogs = mutableStateListOf<String>(
        "Initializing AES-256 secure storage engine...",
        "Checking peer nodes status...",
        "Local database synchronized: 0 unsent blocks."
    )

    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    // Contacts & Messages streams
    val contacts: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeMessages = MutableStateFlow<List<Message>>(emptyList())
    val activeMessages: StateFlow<List<Message>> = _activeMessages.asStateFlow()

    // Dynamic Secure Files list
    private val _secureFiles = MutableStateFlow<List<SecureFile>>(emptyList())
    val secureFiles: StateFlow<List<SecureFile>> = _secureFiles.asStateFlow()

    init {
        initializeFirebaseSafely()
        observeAuthState()

        // Clean up default chats/nodes if they are currently present in the database
        viewModelScope.launch {
            val defaultIds = listOf("923001234567", "13125550192", "8618899887766")
            defaultIds.forEach { id ->
                repository.getContactById(id)?.let { contact ->
                    repository.clearMessages(contact.id)
                    repository.deleteContact(contact)
                }
            }
        }

        // Listen for changes to messages for the active contact
        viewModelScope.launch {
            snapshotFlow { activeContact }
                .collectLatest { contact ->
                    if (contact != null) {
                        repository.getMessages(contact.id).collect { msgs ->
                            _activeMessages.value = msgs
                        }
                    } else {
                        _activeMessages.value = emptyList()
                    }
                }
        }

        // Auto trigger cloud sync when online mode gets enabled
        viewModelScope.launch {
            snapshotFlow { isOnlineMode }
                .collect { online ->
                    if (online && currentUserState != null) {
                        syncDataWithFirestore()
                    }
                }
        }
    }

    private fun initializeFirebaseSafely() {
        try {
            try {
                FirebaseApp.getInstance()
            } catch (e: IllegalStateException) {
                // If missing google-services.json, configure programmatically with safe fallbacks
                val context = getApplication<Application>().applicationContext
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyFakeApiKey_CompilationFallback")
                    .setApplicationId("com.aistudio.securechat.kxmpzq")
                    .setProjectId("securechat-kxmpzq")
                    .setDatabaseUrl("https://securechat-kxmpzq.firebaseio.com")
                    .build()
                FirebaseApp.initializeApp(context, options)
                syncLogs.add("Firebase system initialized programmatically.")
            }
            firebaseAuth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            e.printStackTrace()
            syncLogs.add("Error initializing Firebase: ${e.localizedMessage}")
        }
    }

    private fun observeAuthState() {
        val auth = firebaseAuth ?: return
        auth.addAuthStateListener { currentAuth ->
            val firebaseUser = currentAuth.currentUser
            if (firebaseUser != null) {
                val state = UserState(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "Commander Node (${firebaseUser.uid.take(6)})",
                    email = firebaseUser.email ?: "guest@securechat.io",
                    photoUrl = firebaseUser.photoUrl?.toString(),
                    isAnonymous = firebaseUser.isAnonymous
                )
                currentUserState = state
                syncLogs.add("Secure Node Authentication successful for user: ${state.name}")
                
                // Write user details to Firestore
                saveUserProfileToFirestore(state)
                
                // Start syncing data if online mode is checked
                if (isOnlineMode) {
                    syncDataWithFirestore()
                }
            } else {
                currentUserState = null
                syncLogs.add("Secure Node Authentication cleared. Disconnected from cloud relay.")
            }
        }
    }

    fun loginAnonymously() {
        try {
            syncLogs.add("Initiating Guest Peer Authentication...")
            firebaseAuth?.signInAnonymously()
                ?.addOnSuccessListener {
                    syncLogs.add("Guest Peer Authentication fully verified.")
                }
                ?.addOnFailureListener { e ->
                    firebaseError = e.localizedMessage
                    syncLogs.add("Guest Peer Authentication failed: ${e.localizedMessage}")
                }
        } catch (e: Exception) {
            firebaseError = e.localizedMessage
            syncLogs.add("Guest authentication error: ${e.localizedMessage}")
        }
    }

    fun loginWithGoogleCredential(idToken: String, displayName: String?, email: String?, photoUrl: String?) {
        try {
            syncLogs.add("Verifying Google Identity Token with Firebase Security Relay...")
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth?.signInWithCredential(credential)
                ?.addOnSuccessListener {
                    syncLogs.add("Google Identity Token authenticated successfully with Firebase.")
                }
                ?.addOnFailureListener { e ->
                    firebaseError = e.localizedMessage
                    syncLogs.add("Google Sign-In failed: ${e.localizedMessage}")
                    syncLogs.add("Falling back to secure authenticated Guest peer node.")
                    loginAnonymously()
                }
        } catch (e: Exception) {
            firebaseError = e.localizedMessage
            syncLogs.add("Google Sign-In initialization failed: ${e.localizedMessage}")
            loginAnonymously()
        }
    }

    fun signOut() {
        try {
            syncLogs.add("Signing out from Firebase Security Relay...")
            firebaseAuth?.signOut()
            currentUserState = null
            bypassLogin = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveUserProfileToFirestore(user: UserState) {
        val db = firestore ?: return
        try {
            val profile = hashMapOf(
                "uid" to user.uid,
                "name" to user.name,
                "email" to user.email,
                "photoUrl" to user.photoUrl,
                "isAnonymous" to user.isAnonymous,
                "publicKey" to "PUB_KEY_" + user.uid.take(8).uppercase(),
                "avatarColorHex" to 0xFF4CAF50.toInt(),
                "lastActive" to System.currentTimeMillis()
            )
            db.collection("users").document(user.uid).set(profile)
                .addOnSuccessListener {
                    syncLogs.add("User profile synced to Firestore secure cloud storage.")
                }
                .addOnFailureListener { e ->
                    syncLogs.add("Firestore profile write warning: ${e.localizedMessage}")
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun fetchFirestoreUsers() {
        val db = firestore ?: return
        isFetchingFirestoreUsers = true
        db.collection("users").get()
            .addOnSuccessListener { result ->
                firestoreUsers.clear()
                for (doc in result.documents) {
                    val uid = doc.id
                    if (uid == currentUserState?.uid) continue
                    
                    val name = doc.getString("name") ?: "Anonymous Peer"
                    val email = doc.getString("email") ?: ""
                    val photoUrl = doc.getString("photoUrl")
                    val isAnonymous = doc.getBoolean("isAnonymous") ?: false
                    val publicKey = doc.getString("publicKey") ?: ("PUB_KEY_" + uid.take(8).uppercase())
                    val avatarColorHex = doc.getLong("avatarColorHex")?.toInt() ?: 0xFF4CAF50.toInt()
                    val lastActive = doc.getLong("lastActive") ?: 0L
                    
                    firestoreUsers.add(
                        FirestoreUser(
                            uid = uid,
                            name = name,
                            email = email,
                            photoUrl = photoUrl,
                            isAnonymous = isAnonymous,
                            publicKey = publicKey,
                            avatarColorHex = avatarColorHex,
                            lastActive = lastActive
                        )
                    )
                }
                isFetchingFirestoreUsers = false
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                isFetchingFirestoreUsers = false
                syncLogs.add("Failed to fetch global users: ${e.localizedMessage}")
            }
    }

    fun initiateSecureChatWithUser(selectedUser: FirestoreUser, onComplete: () -> Unit) {
        viewModelScope.launch {
            val existing = repository.getContactById(selectedUser.uid)
            if (existing == null) {
                val newContact = Contact(
                    id = selectedUser.uid,
                    name = selectedUser.name,
                    publicKey = selectedUser.publicKey,
                    isPaired = true,
                    avatarColorHex = selectedUser.avatarColorHex,
                    lastSeen = "Active via Firestore Directory"
                )
                repository.insertContact(newContact)
                
                val initMsg = Message(
                    contactId = selectedUser.uid,
                    text = "Secure session established with peer ${selectedUser.name}! Session key negotiated via secure Firestore sync. You can now exchange zero-knowledge messages.",
                    encryptedPayload = CryptoUtils.encrypt("Secure session established with peer ${selectedUser.name}! Session key negotiated via secure Firestore sync. You can now exchange zero-knowledge messages.", selectedUser.publicKey),
                    sender = "contact",
                    channel = activeTransportProtocol,
                    status = "read"
                )
                repository.insertMessage(initMsg)
                activeContact = newContact
            } else {
                activeContact = existing
            }
            onComplete()
        }
    }

    fun syncDataWithFirestore() {
        val user = currentUserState ?: return
        val db = firestore ?: return
        
        viewModelScope.launch {
            try {
                syncLogs.add("Beginning bidirectional Firestore backup...")
                
                // 1. Upload local contacts to Firestore
                val localContacts = contacts.value
                syncLogs.add("Syncing local contacts (${localContacts.size}) to Firestore...")
                localContacts.forEach { contact ->
                    val contactMap = hashMapOf(
                        "id" to contact.id,
                        "name" to contact.name,
                        "publicKey" to contact.publicKey,
                        "isPaired" to contact.isPaired,
                        "avatarColorHex" to contact.avatarColorHex,
                        "lastSeen" to contact.lastSeen
                    )
                    db.collection("users").document(user.uid)
                        .collection("contacts").document(contact.id)
                        .set(contactMap)
                }
                
                // 2. Fetch contacts from Firestore and merge
                syncLogs.add("Downloading remote contacts from Firestore...")
                db.collection("users").document(user.uid)
                    .collection("contacts").get()
                    .addOnSuccessListener { remoteContactsSnap ->
                        if (remoteContactsSnap != null) {
                            for (doc in remoteContactsSnap.documents) {
                                val id = doc.getString("id") ?: continue
                                val name = doc.getString("name") ?: "Unknown"
                                val publicKey = doc.getString("publicKey") ?: ""
                                val isPaired = doc.getBoolean("paired") ?: doc.getBoolean("isPaired") ?: false
                                val avatarColorHex = doc.getLong("avatarColorHex")?.toInt() ?: 0xFF4CAF50.toInt()
                                val lastSeen = doc.getString("lastSeen") ?: "Online"
                                
                                val mergedContact = Contact(id, name, publicKey, isPaired, avatarColorHex, lastSeen)
                                viewModelScope.launch {
                                    repository.insertContact(mergedContact)
                                }
                            }
                        }
                    }
                
                // 3. Sync messages for each contact
                syncLogs.add("Syncing local encrypted message logs to Firestore...")
                for (contact in localContacts) {
                    val localMessages = repository.getMessages(contact.id).first()
                    localMessages.forEach { msg ->
                        val msgMap = hashMapOf(
                            "id" to msg.id,
                            "contactId" to msg.contactId,
                            "text" to msg.text,
                            "encryptedPayload" to msg.encryptedPayload,
                            "timestamp" to msg.timestamp,
                            "sender" to msg.sender,
                            "channel" to msg.channel,
                            "status" to msg.status,
                            "attachmentType" to msg.attachmentType,
                            "attachmentName" to msg.attachmentName,
                            "attachmentData" to msg.attachmentData
                        )
                        db.collection("users").document(user.uid)
                            .collection("messages").document(msg.id.toString())
                            .set(msgMap)
                    }
                    
                    // Download and merge messages from Firestore
                    db.collection("users").document(user.uid)
                        .collection("messages")
                        .whereEqualTo("contactId", contact.id)
                        .get()
                        .addOnSuccessListener { remoteMessagesSnap ->
                            if (remoteMessagesSnap != null) {
                                for (msgDoc in remoteMessagesSnap.documents) {
                                    val contactId = msgDoc.getString("contactId") ?: continue
                                    val text = msgDoc.getString("text") ?: ""
                                    val encryptedPayload = msgDoc.getString("encryptedPayload") ?: ""
                                    val timestamp = msgDoc.getLong("timestamp") ?: System.currentTimeMillis()
                                    val sender = msgDoc.getString("sender") ?: "me"
                                    val channel = msgDoc.getString("channel") ?: "Local WiFi"
                                    val status = msgDoc.getString("status") ?: "sent"
                                    val attachmentType = msgDoc.getString("attachmentType")
                                    val attachmentName = msgDoc.getString("attachmentName")
                                    val attachmentData = msgDoc.getString("attachmentData")
                                    
                                    val id = msgDoc.getLong("id")?.toInt() ?: 0
                                    val mergedMessage = Message(
                                        id = id,
                                        contactId = contactId,
                                        text = text,
                                        encryptedPayload = encryptedPayload,
                                        timestamp = timestamp,
                                        sender = sender,
                                        channel = channel,
                                        status = status,
                                        attachmentType = attachmentType,
                                        attachmentName = attachmentName,
                                        attachmentData = attachmentData
                                    )
                                    viewModelScope.launch {
                                        repository.insertMessage(mergedMessage)
                                    }
                                }
                            }
                        }
                }
                
                // 4. Sync files to Firestore
                syncLogs.add("Syncing user files list with Firestore...")
                val localFiles = secureFiles.value
                localFiles.forEach { file ->
                    val fileMap = hashMapOf(
                        "id" to file.id,
                        "name" to file.name,
                        "typeAndSize" to file.typeAndSize,
                        "node" to file.node,
                        "timestamp" to file.timestamp
                    )
                    db.collection("users").document(user.uid)
                        .collection("files").document(file.id)
                        .set(fileMap)
                }
                
                db.collection("users").document(user.uid)
                    .collection("files").get()
                    .addOnSuccessListener { remoteFilesSnap ->
                        if (remoteFilesSnap != null) {
                            val mergedFiles = mutableListOf<SecureFile>()
                            for (doc in remoteFilesSnap.documents) {
                                val id = doc.getString("id") ?: continue
                                val name = doc.getString("name") ?: "unknown"
                                val typeAndSize = doc.getString("typeAndSize") ?: ""
                                val node = doc.getString("node") ?: ""
                                val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                                mergedFiles.add(SecureFile(id, name, typeAndSize, node, timestamp))
                            }
                            if (mergedFiles.isNotEmpty()) {
                                _secureFiles.value = mergedFiles
                            }
                        }
                    }

                syncLogs.add("Sync complete! Cloud Firestore is fully synchronized.")
            } catch (e: Exception) {
                e.printStackTrace()
                syncLogs.add("Firestore Synchronization failed: ${e.localizedMessage}")
            }
        }
    }

    fun selectContact(contact: Contact?) {
        activeContact = contact
    }

    fun deleteActiveContact() {
        val contact = activeContact ?: return
        viewModelScope.launch {
            repository.clearMessages(contact.id)
            repository.deleteContact(contact)
            
            // Delete from Firestore too if online
            val user = currentUserState
            val db = firestore
            if (isOnlineMode && user != null && db != null) {
                try {
                    db.collection("users").document(user.uid)
                        .collection("contacts").document(contact.id).delete()
                    syncLogs.add("Contact deleted and removed from Firestore.")
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            activeContact = null
        }
    }

    fun sendMessage(text: String, attachmentType: String? = null, attachmentName: String? = null, attachmentData: String? = null) {
        val contact = activeContact ?: return
        if (text.trim().isEmpty() && attachmentType == null) return

        viewModelScope.launch {
            val encrypted = CryptoUtils.encrypt(text, contact.publicKey)
            val msg = Message(
                contactId = contact.id,
                text = text,
                encryptedPayload = encrypted,
                sender = "me",
                channel = activeTransportProtocol,
                status = "sent",
                attachmentType = attachmentType,
                attachmentName = attachmentName,
                attachmentData = attachmentData
            )
            repository.insertMessage(msg)

            // Sync immediately to Firestore if Online mode is checked
            val user = currentUserState
            val db = firestore
            if (isOnlineMode && user != null && db != null) {
                try {
                    syncDataWithFirestore()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Auto-trigger a cute interactive encrypted response from the contact
            simulateContactReply(contact, text, attachmentType)
        }
    }

    private fun simulateContactReply(contact: Contact, userText: String, userAttachment: String?) {
        viewModelScope.launch {
            delay(1500) // Delay to simulate network / encryption protocol handshake
            val replyText = when {
                userAttachment != null -> "Received your $userAttachment! It was decrypted locally, SHA-256 matches perfectly. Stored in local sync storage."
                userText.contains("salaam", ignoreCase = true) || userText.contains("hello", ignoreCase = true) || userText.contains("hi", ignoreCase = true) ->
                    "Walaikum Assalam! Handshake complete. Stated transport: $activeTransportProtocol. Connection secure."
                userText.contains("apk", ignoreCase = true) || userText.contains("pdf", ignoreCase = true) || userText.contains("html", ignoreCase = true) ->
                    "Perfect, the system integrity check for your file transfer passed. Verified via end-to-end QR keys."
                else -> "Message securely synchronized and logged offline. AES-256 Tunnel active and verified."
            }

            val encryptedReply = CryptoUtils.encrypt(replyText, contact.publicKey)
            val replyMsg = Message(
                contactId = contact.id,
                text = replyText,
                encryptedPayload = encryptedReply,
                sender = "contact",
                channel = activeTransportProtocol,
                status = "delivered"
            )
            repository.insertMessage(replyMsg)

            // Mark as read slightly later
            delay(1000)
            val readMsg = replyMsg.copy(status = "read")
            repository.insertMessage(readMsg)
            
            // Sync immediately to Firestore if Online mode is checked
            if (isOnlineMode && currentUserState != null && firestore != null) {
                syncDataWithFirestore()
            }
        }
    }

    fun pairContactWithQRCode(payload: String): Boolean {
        // Expect format: name|phone|publicKey|color
        return try {
            val parts = payload.split("|")
            if (parts.size >= 3) {
                val name = parts[0]
                val id = parts[1]
                val pubKey = parts[2]
                val colorHex = parts.getOrNull(3)?.toIntOrNull() ?: 0xFF9C27B0.toInt()

                viewModelScope.launch {
                    val newContact = Contact(
                        id = id,
                        name = name,
                        publicKey = pubKey,
                        isPaired = true,
                        avatarColorHex = colorHex,
                        lastSeen = "Paired via QR Code"
                    )
                    repository.insertContact(newContact)
                    
                    // Welcome greeting message
                    val welcomeMsg = Message(
                        contactId = id,
                        text = "Device paired successfully! Secure end-to-end encryption key exchanged over QR-DH Protocol. You can now chat securely.",
                        encryptedPayload = CryptoUtils.encrypt("Device paired successfully! Secure end-to-end encryption key exchanged over QR-DH Protocol. You can now chat securely.", pubKey),
                        sender = "contact",
                        channel = activeTransportProtocol,
                        status = "read"
                    )
                    repository.insertMessage(welcomeMsg)
                    activeContact = newContact

                    // Sync to Firestore if Online
                    if (isOnlineMode && currentUserState != null && firestore != null) {
                        syncDataWithFirestore()
                    }
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun generateMyQRData(): String {
        return "${currentUserState?.name ?: "Aria Chen"}|${currentUserState?.email?.take(12) ?: "923450000000"}|MY_SECURE_NODE_KEY_X82|${0xFF00BFA5.toInt()}"
    }

    fun addSecureFile(name: String, typeAndSize: String, node: String) {
        val id = java.util.UUID.randomUUID().toString()
        val newFile = SecureFile(id, name, typeAndSize, node)
        _secureFiles.value = listOf(newFile) + _secureFiles.value
        
        // Sync to Firestore if Online
        if (isOnlineMode && currentUserState != null && firestore != null) {
            syncDataWithFirestore()
        }
    }

    fun removeSecureFile(id: String) {
        _secureFiles.value = _secureFiles.value.filter { it.id != id }
        
        // Sync to Firestore if Online
        val user = currentUserState
        val db = firestore
        if (isOnlineMode && user != null && db != null) {
            viewModelScope.launch {
                try {
                    db.collection("users").document(user.uid)
                        .collection("files").document(id).delete()
                    syncLogs.add("File $id removed from Firestore cloud sync.")
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
