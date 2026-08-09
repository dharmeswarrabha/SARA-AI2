package com.example.saraai.commands

enum class CommandType {
    OPEN_APP,
    WEB_SEARCH,
    YOUTUBE_SEARCH,
    GO_HOME,
    GO_BACK,
    OPEN_RECENTS,
    OPEN_SETTINGS,
    WIFI_SETTINGS,
    BLUETOOTH_SETTINGS,
    VOLUME_CONTROL,
    CALL_CONTACT,
    SEND_MESSAGE,
    GENERAL_AI
}

data class CommandResult(
    val type: CommandType,
    val spokenResponse: String,
    val success: Boolean,
    val details: String? = null
)

data class CommandRequest(
    val type: CommandType,
    val appName: String? = null,
    val query: String? = null,
    val value: Int? = null, // for volume or settings percentage
    val contactName: String? = null,
    val messageText: String? = null,
    val spokenAnswer: String? = null
)
