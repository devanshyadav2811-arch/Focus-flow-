package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.api.RetrofitClient
import com.example.data.database.FocusFlowDatabase
import com.example.data.entity.AiChatMessage
import com.example.data.entity.StudySession
import com.example.data.entity.Subject
import com.example.data.entity.Task
import com.example.data.repository.FocusFlowRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FocusFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FocusFlowDatabase.getDatabase(application)
    private val repository = FocusFlowRepository(database.focusFlowDao())

    // --- Database Flows ---
    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<StudySession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiMessages: StateFlow<List<AiChatMessage>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Timer States ---
    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning = _isTimerRunning.asStateFlow()

    private val _timerSecondsRemaining = MutableStateFlow(25 * 60)
    val timerSecondsRemaining = _timerSecondsRemaining.asStateFlow()

    private val _timerSecondsTotal = MutableStateFlow(25 * 60)
    val timerSecondsTotal = _timerSecondsTotal.asStateFlow()

    private val _timerMode = MutableStateFlow("FOCUS") // "FOCUS", "SHORT_BREAK", "LONG_BREAK"
    val timerMode = _timerMode.asStateFlow()

    private val _ambientSoundMode = MutableStateFlow("None") // "None", "Rain", "Waves", "Deep Space", "Lo-Fi Glow"
    val ambientSoundMode = _ambientSoundMode.asStateFlow()

    private val _selectedSubject = MutableStateFlow<Subject?>(null)
    val selectedSubject = _selectedSubject.asStateFlow()

    // Lock Screen Mode
    private val _isFocusLockEnabled = MutableStateFlow(false)
    val isFocusLockEnabled = _isFocusLockEnabled.asStateFlow()

    private var timerJob: Job? = null

    // --- AI Chat States ---
    private val _aiResponseState = MutableStateFlow<String?>(null) // null = idle, "loading" = processing, message = error or status
    val aiResponseState = _aiResponseState.asStateFlow()

    private val _suggestedPrompts = listOf(
        "Explain quantum physics simply",
        "Create a 4-hour study plan for finals",
        "Explain the core components of Jetpack Compose",
        "Give me some academic motivation for procrastination"
    )
    val suggestedPrompts = _suggestedPrompts

    init {
        // Create initial subjects first launch if empty
        viewModelScope.launch {
            subjects.first { it.isEmpty() || it.isNotEmpty() }
            if (subjects.value.isEmpty()) {
                val demoSubjects = listOf(
                    Subject(name = "Mathematics", colorHex = "#6366F1", goalMinutes = 120),
                    Subject(name = "Computer Science", colorHex = "#10B981", goalMinutes = 150),
                    Subject(name = "Physics", colorHex = "#F43F5E", goalMinutes = 90),
                    Subject(name = "General Studying", colorHex = "#8B5CF6", goalMinutes = 60)
                )
                demoSubjects.forEach { repository.insertSubject(it) }
            }
        }
    }

    // --- Timer Logic ---
    fun startTimer() {
        if (_isTimerRunning.value) return
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerSecondsRemaining.value > 0) {
                delay(1000)
                _timerSecondsRemaining.value -= 1
            }
            onTimerComplete()
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _timerSecondsRemaining.value = _timerSecondsTotal.value
    }

    fun setTimerDuration(minutes: Int, mode: String) {
        pauseTimer()
        _timerMode.value = mode
        val seconds = minutes * 60
        _timerSecondsTotal.value = seconds
        _timerSecondsRemaining.value = seconds
    }

    fun selectSubject(subject: Subject?) {
        _selectedSubject.value = subject
    }

    fun toggleFocusLock() {
        _isFocusLockEnabled.value = !_isFocusLockEnabled.value
    }

    fun setAmbientSoundMode(mode: String) {
        _ambientSoundMode.value = mode
    }

    private suspend fun onTimerComplete() {
        _isTimerRunning.value = false
        timerJob?.cancel()

        // Play Beep Tone
        try {
            val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneG.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 800)
        } catch (e: Exception) {
            Log.e("FocusFlowViewModel", "Could not play alarm sound: ${e.message}")
        }

        // Vibrate system
        try {
            val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        } catch (e: Exception) {
            Log.e("FocusFlowViewModel", "Could not vibrate device: ${e.message}")
        }

        // Log focus session automatically to DB
        if (_timerMode.value == "FOCUS") {
            val currentSubject = _selectedSubject.value
            val durationSeconds = _timerSecondsTotal.value - _timerSecondsRemaining.value
            val loggedDuration = if (durationSeconds > 0) durationSeconds else _timerSecondsTotal.value

            val session = StudySession(
                subjectId = currentSubject?.id,
                subjectName = currentSubject?.name ?: "General studying",
                durationSeconds = loggedDuration,
                timestamp = System.currentTimeMillis()
            )
            repository.insertSession(session)
        }

        // Cycle complete behavior
        if (_timerMode.value == "FOCUS") {
            // suggest short break
            setTimerDuration(5, "SHORT_BREAK")
        } else {
            // go back to focus
            setTimerDuration(25, "FOCUS")
        }
    }

    // --- Subject Operations ---
    fun addSubject(name: String, colorHex: String, goalMinutes: Int) {
        viewModelScope.launch {
            repository.insertSubject(Subject(name = name, colorHex = colorHex, goalMinutes = goalMinutes))
        }
    }

    fun deleteSubject(id: Int) {
        viewModelScope.launch {
            repository.deleteSubject(id)
            if (_selectedSubject.value?.id == id) {
                _selectedSubject.value = null
            }
        }
    }

    // --- Task Operations ---
    fun addTask(title: String, priority: String, deadline: Long?, subjectId: Int?, subjectName: String?) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = title,
                    priority = priority,
                    deadline = deadline,
                    subjectId = subjectId,
                    subjectName = subjectName
                )
            )
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    // --- Study Stats Log Actions (Manual log if desired) ---
    fun addManualSession(subjectId: Int?, subjectName: String, durationSeconds: Int, notes: String?) {
        viewModelScope.launch {
            repository.insertSession(
                StudySession(
                    subjectId = subjectId,
                    subjectName = subjectName,
                    durationSeconds = durationSeconds,
                    timestamp = System.currentTimeMillis(),
                    notes = notes
                )
            )
        }
    }

    fun deleteSession(id: Int) {
        viewModelScope.launch {
            repository.deleteSession(id)
        }
    }

    // --- AI Chat Companion & Gemini integration ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Save user message
            val userMsg = AiChatMessage(text = text, sender = "USER")
            repository.insertChatMessage(userMsg)

            _aiResponseState.value = "loading"

            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                // Return placeholder alert if API check fails
                val errorText = "Hey! It looks like you haven't configured your Gemini API Key in the AI Studio secrets panel. Please click the Secrets panel in AI Studio to set GEMINI_API_KEY."
                repository.insertChatMessage(AiChatMessage(text = errorText, sender = "AI"))
                _aiResponseState.value = null
                return@launch
            }

            try {
                // Generate content using direct REST connection
                val history = aiMessages.value.takeLast(10).map { msg ->
                    val role = if (msg.sender == "USER") "user" else "model"
                    GeminiContent(parts = listOf(GeminiPart(text = msg.text)))
                }

                val currentContent = GeminiContent(parts = listOf(GeminiPart(text = text)))
                val contentsList = history + currentContent

                val systemInstruction = GeminiContent(parts = listOf(GeminiPart(
                    text = "You are FocusFlow AI - a brilliant, highly encouraging, and empathetic digital study guide and academic companion. Help students stay calm, organize study, solve doubts systemically, make brief custom revision plan lists, compile chapter conceptual notes, and encourage them to build productive habits. Keep formatting beautiful and readable with bullet points. Avoid clinical jargon or sales pitch. Keep responses short and extremely focused."
                )))

                val requestBody = GeminiRequest(
                    contents = contentsList,
                    systemInstruction = systemInstruction
                )

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.service.generateContent(apiKey, requestBody)
                }

                val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!aiText.isNullOrBlank()) {
                    repository.insertChatMessage(AiChatMessage(text = aiText, sender = "AI"))
                } else {
                    repository.insertChatMessage(AiChatMessage(text = "I processed your request, but received an empty response. Let's try rephrasing your topic directly!", sender = "AI"))
                }
                _aiResponseState.value = null
            } catch (e: Exception) {
                Log.e("FocusFlowViewModel", "Gemini error: ${e.message}", e)
                val errorMessage = "Sorry! I ran into an error connecting with the study advisor: ${e.localizedMessage}. Please double check your internet connection or API keys and try again."
                repository.insertChatMessage(AiChatMessage(text = errorMessage, sender = "AI"))
                _aiResponseState.value = null
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatMessages()
        }
    }
}
