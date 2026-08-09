package com.example.saraai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_history")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userPrompt: String,
    val aiResponse: String,
    val actionType: String = "GENERAL_AI",
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)
