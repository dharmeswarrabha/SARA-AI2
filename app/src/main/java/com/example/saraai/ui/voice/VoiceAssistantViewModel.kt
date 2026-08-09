package com.example.saraai.ui.voice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.saraai.accessibility.SaraAccessibilityService
import com.example.saraai.ai.GeminiAiService
import com.example.saraai.commands.CommandRouter
import com.example.saraai.data.AppDatabase
import com.example.saraai.data.ConversationEntity
import com.example.saraai.data.ConversationRepository
import com.example.saraai.voice.SpeechRecognizerManager
import com.example.saraai.voice.TtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AssistantStatus {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR
}

data class UiState(
    val status: AssistantStatus = AssistantStatus.IDLE,
    val recognizedText: String = "",
    val aiResponseText: String = "Hello! I'm SARA. Tap the microphone or say 'Hey SARA' to get started.",
    val statusMessage: String = "Ready",
    val isAccessibilityEnabled: Boolean = false,
    val currentLanguage: String = "en-IN",
    val errorMessage: String? = null
)

class VoiceAssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversationRepository(AppDatabase.getDatabase(application).conversationDao())
    private val commandRouter = CommandRouter(application)
    private val geminiService = GeminiAiService()

    val conversationHistory: StateFlow<List<ConversationEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var speechManager: SpeechRecognizerManager? = null
    private var ttsManager: TtsManager? = null

    init {
        checkAccessibilityStatus()
        setupVoiceEngine()
    }

    fun checkAccessibilityStatus() {
        _uiState.value = _uiState.value.copy(
            isAccessibilityEnabled = SaraAccessibilityService.isEnabled()
        )
    }

    private fun setupVoiceEngine() {
        ttsManager = TtsManager(
            context = getApplication(),
            onSpeakingStarted = {
                _uiState.value = _uiState.value.copy(status = AssistantStatus.SPEAKING, statusMessage = "Speaking...")
            },
            onSpeakingFinished = {
                if (_uiState.value.status == AssistantStatus.SPEAKING) {
                    _uiState.value = _uiState.value.copy(status = AssistantStatus.IDLE, statusMessage = "Ready")
                }
            }
        )

        speechManager = SpeechRecognizerManager(
            context = getApplication(),
            onListeningStarted = {
                _uiState.value = _uiState.value.copy(
                    status = AssistantStatus.LISTENING,
                    recognizedText = "",
                    statusMessage = "Listening..."
                )
            },
            onPartialSpeech = { text ->
                _uiState.value = _uiState.value.copy(recognizedText = text)
            },
            onSpeechRecognized = { text ->
                _uiState.value = _uiState.value.copy(
                    recognizedText = text,
                    status = AssistantStatus.PROCESSING,
                    statusMessage = "Processing request..."
                )
                processUserInput(text)
            },
            onError = { err ->
                _uiState.value = _uiState.value.copy(
                    status = AssistantStatus.ERROR,
                    statusMessage = err,
                    errorMessage = err
                )
                ttsManager?.speak("Sorry, I didn't hear that. Please try again.")
            }
        )
    }

    fun toggleListening() {
        if (_uiState.value.status == AssistantStatus.LISTENING) {
            speechManager?.stopListening()
            _uiState.value = _uiState.value.copy(status = AssistantStatus.IDLE, statusMessage = "Stopped")
        } else {
            ttsManager?.stop()
            speechManager?.startListening(_uiState.value.currentLanguage)
        }
    }

    fun setLanguage(lang: String) {
        _uiState.value = _uiState.value.copy(currentLanguage = lang)
    }

    fun processUserInput(text: String) {
        if (text.isBlank()) return

        ttsManager?.stop()
        _uiState.value = _uiState.value.copy(
            status = AssistantStatus.PROCESSING,
            recognizedText = text,
            statusMessage = "Analyzing intent..."
        )

        viewModelScope.launch {
            try {
                // 1. Try Gemini AI Service
                var request = geminiService.processUserRequest(text)

                // 2. Local fallback if Gemini was offline/unconfigured or returned generic
                if (request.spokenAnswer == null || request.spokenAnswer.contains("having trouble") || request.spokenAnswer.contains("configure your Gemini API")) {
                    val localReq = commandRouter.parseLocalCommand(text)
                    if (localReq.type != com.example.saraai.commands.CommandType.GENERAL_AI) {
                        request = localReq
                    }
                }

                // 3. Route & execute structured command
                val result = commandRouter.executeCommand(request)

                val responseText = result.spokenResponse.ifBlank { "Action completed." }

                _uiState.value = _uiState.value.copy(
                    status = AssistantStatus.SPEAKING,
                    aiResponseText = responseText,
                    statusMessage = "Executing ${result.type.name}..."
                )

                // 4. Save to Room database
                repository.insert(
                    ConversationEntity(
                        userPrompt = text,
                        aiResponse = responseText,
                        actionType = result.type.name,
                        isError = !result.success
                    )
                )

                // 5. Speak response
                ttsManager?.speak(responseText)

            } catch (e: Exception) {
                val errText = "Sorry, I ran into an error processing that."
                _uiState.value = _uiState.value.copy(
                    status = AssistantStatus.ERROR,
                    aiResponseText = errText,
                    statusMessage = e.localizedMessage ?: "Error"
                )
                ttsManager?.speak(errText)
            }
        }
    }

    fun stopSpeaking() {
        ttsManager?.stop()
        _uiState.value = _uiState.value.copy(status = AssistantStatus.IDLE, statusMessage = "Ready")
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun testTtsVoice() {
        ttsManager?.speak("Hello! I am SARA, your fast Android voice assistant. SARA AI completely active and ready.")
    }

    override fun onCleared() {
        super.onCleared()
        speechManager?.destroy()
        ttsManager?.destroy()
    }
}
