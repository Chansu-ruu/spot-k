package com.spotk.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barabara.core.application.*
import com.barabara.core.model.*
import com.spotk.platform.StudyStreakStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

data class QuizUiState(val run: QuizRun? = null, val busy: Boolean = false, val error: String? = null, val resetting: Boolean = false)

@HiltViewModel
class QuizViewModel @Inject constructor(private val store: QuizRunPort, private val catalog: SignCatalogPort,
    private val engine: QuizEngine, private val random: RandomSource, private val streak: StudyStreakStore) : ViewModel() {
    private val mutable = MutableStateFlow(QuizUiState(busy = true))
    val state = mutable.asStateFlow()
    private val resetVersion = MutableStateFlow(0L)
    val resetGeneration = resetVersion.asStateFlow()
    init {
        viewModelScope.launch {
            try { mutable.value = QuizUiState(withContext(Dispatchers.IO) { store.load() }) }
            catch (_: Exception) { mutable.value = QuizUiState(error = "Could not open your quiz. Your saved answers have not been erased.") }
        }
    }

    fun beginReset(): Boolean {
        if (mutable.value.busy) return false
        mutable.value = mutable.value.copy(busy = true, resetting = true)
        return true
    }
    fun finishReset(succeeded: Boolean) {
        mutable.value = if (succeeded) QuizUiState() else mutable.value.copy(busy = false, resetting = false)
        if (succeeded) resetVersion.value += 1
    }

    fun start(mode: QuizMode, japanese: Boolean) {
        if (mutable.value.busy) return
        val cards = random.shuffle(catalog.cards())
        val locale = if (japanese) LocaleTag.japanese() else LocaleTag.english()
        val questions = cards.take(10).map { engine.questionFor(it, cards, locale, mode).let { q ->
            q.copy(choices = random.shuffle(q.choices))
        } }
        if (questions.isNotEmpty()) save(QuizRun(UUID.randomUUID().toString(), mode, questions))
    }

    fun answer(answer: String?) { state.value.run?.let { save(QuizRules.answer(it, answer)) } }
    fun next() { state.value.run?.let { save(QuizRules.next(it)) } }
    fun hint() { state.value.run?.let { save(QuizRules.hint(it)) } }
    fun retry() { state.value.run?.takeIf { it.finished && it.result().incorrectSignIds.isNotEmpty() }?.let {
        save(QuizRules.retry(it, UUID.randomUUID().toString()))
    } }

    private fun save(next: QuizRun) {
        val current = mutable.value
        if (current.busy || next == current.run) return
        mutable.value = current.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { store.save(next) }
                if (next.attempts.values.count { it.correct } > (current.run?.takeIf { it.id == next.id }?.attempts?.values?.count { it.correct } ?: 0)) {
                    runCatching { withContext(Dispatchers.IO) { streak.recordStudy(sourceId = "quiz:${next.id}:${next.cursor}") } }
                }
                mutable.value = QuizUiState(next)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { mutable.value = current.copy(busy = false, error = "Could not save your answer. Please try again.") }
        }
    }
}
