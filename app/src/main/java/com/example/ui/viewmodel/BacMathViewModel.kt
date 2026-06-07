package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiRepository
import com.example.network.pairChat
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface UiScreen {
    object Onboarding : UiScreen
    object Dashboard : UiScreen
    data class UnitDetail(val unit: MathUnit) : UiScreen
    data class LessonDetail(val lesson: Lesson, val unit: MathUnit) : UiScreen
    data class Quiz(val unit: MathUnit) : UiScreen
    object FormulaBook : UiScreen
    object GeminiTutor : UiScreen
    object SequenceSandbox : UiScreen
}

class BacMathViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val bookmarkDao = db.bookmarkDao()
    private val lessonProgressDao = db.lessonProgressDao()
    private val quizScoreDao = db.quizScoreDao()
    private val geminiRepo = GeminiRepository()

    // --- State-based Navigation ---
    private val _currentScreen = MutableStateFlow<UiScreen>(UiScreen.Onboarding)
    val currentScreen: StateFlow<UiScreen> = _currentScreen.asStateFlow()

    private val screenHistory = mutableListOf<UiScreen>()

    fun navigateTo(screen: UiScreen) {
        screenHistory.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (screenHistory.isNotEmpty()) {
            _currentScreen.value = screenHistory.removeAt(screenHistory.size - 1)
        } else {
            _currentScreen.value = UiScreen.Dashboard
        }
    }

    // --- Selected Stream ---
    private val _selectedStream = MutableStateFlow<AcademicStream?>(null)
    val selectedStream: StateFlow<AcademicStream?> = _selectedStream.asStateFlow()

    fun selectStream(stream: AcademicStream) {
        _selectedStream.value = stream
        navigateTo(UiScreen.Dashboard)
    }

    fun changeStreamOnboarding() {
        _selectedStream.value = null
        _currentScreen.value = UiScreen.Onboarding
        screenHistory.clear()
    }

    // --- Persistent Data Flows ---
    val bookmarkedFormulas: StateFlow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonProgress: StateFlow<List<LessonProgressEntity>> = lessonProgressDao.getAllProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizScores: StateFlow<List<QuizScoreEntity>> = quizScoreDao.getAllScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered Units ---
    val filteredUnits: StateFlow<List<MathUnit>> = selectedStream
        .map { stream ->
            if (stream == null) emptyList()
            else LessonsData.units.filter { it.streams.contains(stream.id) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Bookmark operations ---
    fun toggleFormulaBookmark(formula: Formula, unitName: String) {
        viewModelScope.launch {
            val isAlreadyBookmarked = bookmarkedFormulas.value.any { it.id == formula.id }
            if (isAlreadyBookmarked) {
                bookmarkDao.deleteBookmarkById(formula.id)
            } else {
                bookmarkDao.insertBookmark(
                    BookmarkEntity(
                        id = formula.id,
                        unitId = formula.unitId,
                        title = formula.title,
                        expression = formula.expression,
                        description = formula.description
                    )
                )
            }
        }
    }

    fun isFormulaBookmarked(formulaId: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(formulaId)
    }

    // --- Progress operations ---
    fun toggleLessonCompletion(lessonId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            if (isCompleted) {
                lessonProgressDao.markLessonCompleted(
                    LessonProgressEntity(lessonId = lessonId, isCompleted = true)
                )
            } else {
                lessonProgressDao.resetLessonProgress(lessonId)
            }
        }
    }

    // --- Quiz Scoring and Logic ---
    private val _activeQuizState = MutableStateFlow<QuizState?>(null)
    val activeQuizState: StateFlow<QuizState?> = _activeQuizState.asStateFlow()

    fun startQuiz(unit: MathUnit) {
        val stream = _selectedStream.value ?: return
        val questionsForUnit = QuizQuestions.questions.filter { 
            it.unitId == unit.id && it.streamIds.contains(stream.id) 
        }

        if (questionsForUnit.isEmpty()) {
            // fallback questions if none matched
            val fallbackQuestions = QuizQuestions.questions.filter { it.unitId == unit.id }
            if (fallbackQuestions.isNotEmpty()) {
                _activeQuizState.value = QuizState(unit = unit, questions = fallbackQuestions)
            } else {
                _activeQuizState.value = null
            }
        } else {
            _activeQuizState.value = QuizState(unit = unit, questions = questionsForUnit)
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val state = _activeQuizState.value ?: return
        if (state.checkedAnswer) return // already answered

        val isCorrect = optionIndex == state.currentQuestion.correctOptionIndex
        val updatedQuestionsState = state.copy(
            selectedOptionIndex = optionIndex,
            checkedAnswer = true,
            score = if (isCorrect) state.score + 1 else state.score
        )
        _activeQuizState.value = updatedQuestionsState
    }

    fun nextQuestion() {
        val state = _activeQuizState.value ?: return
        if (state.currentQuestionIndex < state.questions.size - 1) {
            _activeQuizState.value = state.copy(
                currentQuestionIndex = state.currentQuestionIndex + 1,
                selectedOptionIndex = null,
                checkedAnswer = false
            )
        } else {
            // Quiz Finished! Save Score
            val total = state.questions.size
            val correct = state.score
            val percent = (correct.toFloat() / total.toFloat()) * 100f
            
            viewModelScope.launch {
                quizScoreDao.saveQuizScore(
                    QuizScoreEntity(
                        unitId = state.unit.id,
                        totalQuestions = total,
                        correctAnswers = correct,
                        percentage = percent
                    )
                )
            }
            _activeQuizState.value = state.copy(isFinished = true)
        }
    }

    fun resetQuiz() {
        val unit = _activeQuizState.value?.unit
        if (unit != null) {
            startQuiz(unit)
        }
    }

    // --- Gemini AI Chat Assistant ---
    private val _tutorChatHistory = MutableStateFlow<List<pairChat>>(emptyList())
    val tutorChatHistory: StateFlow<List<pairChat>> = _tutorChatHistory.asStateFlow()

    private val _isTutorLoading = MutableStateFlow(false)
    val isTutorLoading: StateFlow<Boolean> = _isTutorLoading.asStateFlow()

    fun askTutor(message: String) {
        if (message.isBlank()) return
        
        _isTutorLoading.value = true
        // Add optimistic user prompt to chat interface
        val newChat = pairChat(prompt = message, response = "يكتب الآن...")
        _tutorChatHistory.value = _tutorChatHistory.value + newChat

        viewModelScope.launch {
            val historyWithoutPlaceholder = _tutorChatHistory.value.dropLast(1)
            val tutorResponse = geminiRepo.consultTutor(message, historyWithoutPlaceholder)
            
            // Swap placeholder with actual response
            _tutorChatHistory.value = historyWithoutPlaceholder + pairChat(prompt = message, response = tutorResponse)
            _isTutorLoading.value = false
        }
    }

    fun clearTutorChat() {
        _tutorChatHistory.value = emptyList()
    }

    // --- Question of the Day ---
    private val _qotdAnswerRevealed = MutableStateFlow(false)
    val qotdAnswerRevealed: StateFlow<Boolean> = _qotdAnswerRevealed.asStateFlow()

    fun toggleQotdReveal() {
        _qotdAnswerRevealed.value = !_qotdAnswerRevealed.value
    }

    // --- Sequence Simulator Visual Sandbox ---
    private val _sequenceType = MutableStateFlow(0) // 0 for Arithmetic, 1 for Geometric
    val sequenceType: StateFlow<Int> = _sequenceType.asStateFlow()

    private val _seqFirstTerm = MutableStateFlow(2.0f)
    val seqFirstTerm: StateFlow<Float> = _seqFirstTerm.asStateFlow()

    private val _seqFactor = MutableStateFlow(1.5f) // Reason r or q
    val seqFactor: StateFlow<Float> = _seqFactor.asStateFlow()

    fun updateSeqParams(type: Int, firstTerm: Float, factor: Float) {
        _sequenceType.value = type
        _seqFirstTerm.value = firstTerm
        _seqFactor.value = factor
    }

    val simulatedSequenceValues: StateFlow<List<Float>> = combine(
        _sequenceType, _seqFirstTerm, _seqFactor
    ) { type, first, factor ->
        val list = mutableListOf<Float>()
        var term = first
        list.add(term)
        for (i in 1..9) {
            if (type == 0) {
                term += factor
            } else {
                term *= factor
            }
            list.add(term)
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(2.0f))
}

data class QuizState(
    val unit: MathUnit,
    val questions: List<QuizQuestion>,
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val checkedAnswer: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false
) {
    val currentQuestion: QuizQuestion
        get() = questions[currentQuestionIndex]
}
