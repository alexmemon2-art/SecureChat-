package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey val id: String, // Can be phone number or UUID
    val name: String,
    val publicKey: String,
    val isPaired: Boolean = false,
    val avatarColorHex: Int = 0xFF4CAF50.toInt(), // Primary emerald/mint vibe by default
    val lastSeen: String = "Online"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactId: String,
    val text: String,
    val encryptedPayload: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sender: String, // "me" or "contact"
    val channel: String, // "WiFi", "Data", "SMS"
    val status: String = "sent", // "sent", "delivered", "read"
    val attachmentType: String? = null, // "image", "pdf", "apk", "html"
    val attachmentName: String? = null,
    val attachmentData: String? = null // Can be image URL, simulated bytes description, etc.
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    suspend fun getContactById(contactId: String): Contact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact)

    @Delete
    suspend fun deleteContact(contact: Contact)

    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: Int, status: String)

    @Query("DELETE FROM messages WHERE contactId = :contactId")
    suspend fun clearMessagesForContact(contactId: String)
}

@Database(entities = [Contact::class, Message::class], version = 1, exportSchema = false)
abstract class SecureChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: SecureChatDatabase? = null

        fun getDatabase(context: Context): SecureChatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SecureChatDatabase::class.java,
                    "secure_chat_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

data class SecureFile(
    val id: String,
    val name: String,
    val typeAndSize: String,
    val node: String,
    val timestamp: Long = System.currentTimeMillis()
)
