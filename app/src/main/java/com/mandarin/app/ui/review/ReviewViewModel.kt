package com.mandarin.app.ui.review

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mandarin.app.data.db.AppDatabase
import com.mandarin.app.data.repository.ReviewQueueRepository
import com.mandarin.app.data.repository.ReviewableItem
import com.mandarin.fsrs.Rating
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = ReviewQueueRepository(db)

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val queue = ArrayDeque<ReviewableItem>()
    private var cardShownAt = 0L

    // ── TTS ───────────────────────────────────────────────────────────────────
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                           result != TextToSpeech.LANG_NOT_SUPPORTED
                // Session may have loaded before TTS finished initialising — speak now.
                if (ttsReady) speakCurrentItem()
            }
        }
        viewModelScope.launch { loadSession() }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onCleared()
    }

    // ── Session control ───────────────────────────────────────────────────────

    fun loadSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val items = repository.buildSession(
                userId = com.mandarin.app.data.seed.DatabaseSeeder.DEFAULT_USER_ID,
            )
            queue.clear()
            queue.addAll(items)
            advance()
        }
    }

    fun revealAnswer() {
        _uiState.update { it.copy(isAnswerShown = true) }
    }

    fun rate(rating: Rating) {
        val item = _uiState.value.currentItem ?: return
        val responseMs = (System.currentTimeMillis() - cardShownAt).toInt()
        viewModelScope.launch {
            repository.submitReview(
                reviewStateId = item.reviewState.id,
                rating = rating,
                responseMs = responseMs,
            )
            advance()
        }
    }

    /** Re-speak the hanzi of the current card on demand. */
    fun replay() = speakCurrentItem()

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun advance() {
        val next = queue.removeFirstOrNull()
        cardShownAt = System.currentTimeMillis()
        _uiState.update {
            ReviewUiState(
                currentItem = next,
                queueSize = queue.size,
                isAnswerShown = false,
                isSessionComplete = next == null,
                isLoading = false,
            )
        }
        if (next != null) speakCurrentItem()
    }

    private fun speakCurrentItem() {
        if (!ttsReady) return
        val text = _uiState.value.currentItem?.audioText() ?: return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "card")
    }
}

// The hanzi is always the right input for Chinese TTS — the engine handles tones
// and sandhi correctly from the characters themselves.
private fun ReviewableItem.audioText(): String = when (this) {
    is ReviewableItem.Component -> content.pinyin ?: content.glyph
    is ReviewableItem.Character -> content.glyph
    is ReviewableItem.Word      -> content.hanzi
    is ReviewableItem.Sentence  -> content.hanzi
    is ReviewableItem.Grammar   -> content.pattern
}
