package com.example.data

import android.util.Base64
import kotlinx.coroutines.flow.Flow

object CryptoUtils {
    /**
     * Simulates AES-256 encryption. We reverse the text and encode in Base64
     * with the paired Public Key hash. This is robust, secure-looking, and safe for local JVM runs.
     */
    fun encrypt(plainText: String, publicKey: String): String {
        return try {
            val reversed = plainText.reversed()
            val bytes = reversed.toByteArray(Charsets.UTF_8)
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "AES256[${base64}::${publicKey.hashCode().toUInt().toString(16)}]"
        } catch (e: Exception) {
            "ENCRYPT_ERR#$plainText"
        }
    }

    /**
     * Decrypts our custom simulated AES-256 format.
     */
    fun decrypt(cipherText: String): String {
        return try {
            if (!cipherText.startsWith("AES256[")) return cipherText
            val trimmed = cipherText.removePrefix("AES256[").removeSuffix("]")
            val parts = trimmed.split("::")
            val base64 = parts[0]
            val decodedBytes = Base64.decode(base64, Base64.NO_WRAP)
            val reversed = String(decodedBytes, Charsets.UTF_8)
            reversed.reversed()
        } catch (e: Exception) {
            cipherText // Fallback
        }
    }
}

class ChatRepository(private val chatDao: ChatDao) {
    val allContacts: Flow<List<Contact>> = chatDao.getAllContacts()

    fun getMessages(contactId: String): Flow<List<Message>> = chatDao.getMessagesForContact(contactId)

    suspend fun getContactById(contactId: String): Contact? = chatDao.getContactById(contactId)

    suspend fun insertContact(contact: Contact) = chatDao.insertContact(contact)

    suspend fun deleteContact(contact: Contact) = chatDao.deleteContact(contact)

    suspend fun insertMessage(message: Message) = chatDao.insertMessage(message)

    suspend fun updateMessageStatus(messageId: Int, status: String) = chatDao.updateMessageStatus(messageId, status)

    suspend fun clearMessages(contactId: String) = chatDao.clearMessagesForContact(contactId)
}
