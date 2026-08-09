package com.example.saraai.data

import kotlinx.coroutines.flow.Flow

class ConversationRepository(private val dao: ConversationDao) {
    val allMessages: Flow<List<ConversationEntity>> = dao.getAllMessages()

    suspend fun insert(message: ConversationEntity): Long {
        return dao.insertMessage(message)
    }

    suspend fun clearAll() {
        dao.clearHistory()
    }

    suspend fun delete(id: Long) {
        dao.deleteMessage(id)
    }
}
