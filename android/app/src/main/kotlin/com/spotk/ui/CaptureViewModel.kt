package com.spotk.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barabara.core.application.CaptureDraft
import com.barabara.core.application.CaptureSignResult
import com.barabara.core.application.ConfirmCapturedSignUseCase
import com.barabara.core.application.RecognizeSignUseCase
import com.barabara.core.application.RecognizedTextSegment
import com.barabara.core.application.SignCategoryClassifier
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.TargetRegion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject

data class CaptureUiState(
    val draft: CaptureDraft? = null,
    val recognizing: Boolean = false,
    val saving: Boolean = false,
    val result: CaptureSignResult? = null,
    val error: String? = null,
)

/** Keeps transient OCR separate from the confirmed collection, including rotation/restoration. */
@HiltViewModel
class CaptureViewModel @Inject constructor(
    private val recognize: RecognizeSignUseCase,
    private val confirm: ConfirmCapturedSignUseCase,
    private val savedState: SavedStateHandle,
    private val classifier: SignCategoryClassifier,
    private val photos: com.barabara.core.application.CapturePhotoPort,
) : ViewModel() {
    private val mutableState = MutableStateFlow(CaptureUiState(draft = restoreDraft()))
    val state = mutableState.asStateFlow()
    private var request = 0L
    private var work: Job? = null

    fun recognizePhoto(uri: String) {
        if (uri.isBlank() || mutableState.value.saving) return
        val previous = mutableState.value.draft?.imageUri ?: savedState.get<String>(PENDING_KEY)
        val generation = ++request
        work?.cancel()
        if (previous != null && previous != uri) viewModelScope.launch(Dispatchers.IO) { runCatching { photos.discard(previous) } }
        savedState[PENDING_KEY] = uri
        savedState.remove<String>(DRAFT_KEY)
        mutableState.value = CaptureUiState(recognizing = true)
        work = viewModelScope.launch {
            try {
                val draft = withContext(Dispatchers.IO) { recognize.execute(uri, UUID.randomUUID().toString()) }
                if (generation == request) {
                    persist(draft)
                    mutableState.value = CaptureUiState(draft = draft)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (generation == request) {
                    val draft = CaptureDraft(UUID.randomUUID().toString(), uri, "", "", CapturedSignCategory.OTHER, null)
                    persist(draft)
                    mutableState.value = CaptureUiState(draft = draft,
                        error = "Could not read this photo. Enter the sign text or choose another photo.")
                }
            }
        }
    }

    fun updateText(value: String) {
        val current = mutableState.value
        val draft = current.draft ?: return
        if (current.saving) return
        val updated = draft.copy(koreanText = value, category = classifier.classify(value),
            targetRegion = draft.targetRegion.takeIf { value == draft.koreanText })
        persist(updated)
        mutableState.value = current.copy(draft = updated, error = null)
    }

    fun selectSegment(index: Int) {
        val current = mutableState.value
        val draft = current.draft ?: return
        val segment = draft.segments.getOrNull(index) ?: return
        if (current.saving) return
        val updated = draft.copy(koreanText = segment.text, targetRegion = segment.region,
            category = classifier.classify(segment.text))
        persist(updated)
        mutableState.value = current.copy(draft = updated, error = null)
    }

    fun updateCategory(category: CapturedSignCategory) {
        val current = mutableState.value
        val draft = current.draft ?: return
        if (current.saving) return
        val updated = draft.copy(category = category)
        persist(updated)
        mutableState.value = current.copy(draft = updated, error = null)
    }

    fun saveConfirmed() {
        val current = mutableState.value
        val draft = current.draft ?: return
        if (current.saving || current.recognizing) return
        val generation = ++request
        mutableState.value = current.copy(saving = true, error = null)
        work = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { confirm.execute(draft, draft.koreanText, draft.category) }
                if (generation == request) {
                    savedState.remove<String>(DRAFT_KEY)
                    mutableState.value = CaptureUiState(result = result)
                    withContext(Dispatchers.IO) { runCatching { photos.discard(draft.imageUri) } }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (generation == request) mutableState.value = current.copy(
                    error = "Could not save. Check the text and your device storage, then try again.")
            }
        }
    }

    fun cancel() {
        if (mutableState.value.saving) return
        val discarded = mutableState.value.draft?.imageUri ?: savedState.get<String>(PENDING_KEY)
        request++
        work?.cancel()
        if (discarded != null) viewModelScope.launch(Dispatchers.IO) { runCatching { photos.discard(discarded) } }
        savedState.remove<String>(DRAFT_KEY)
        savedState.remove<String>(PENDING_KEY)
        mutableState.value = CaptureUiState()
    }

    private fun persist(draft: CaptureDraft) {
        savedState.remove<String>(PENDING_KEY)
        fun region(value: TargetRegion?) = value?.let { JSONArray(listOf(it.left, it.top, it.right, it.bottom)) }
        val json = JSONObject().put("id", draft.requestId).put("image", draft.imageUri)
            .put("raw", draft.rawText).put("text", draft.koreanText).put("category", draft.category.name)
            .put("region", region(draft.targetRegion))
        json.put("segments", JSONArray().apply {
            draft.segments.forEach { put(JSONObject().put("text", it.text).put("region", region(it.region))) }
        })
        savedState[DRAFT_KEY] = json.toString()
    }

    private fun restoreDraft(): CaptureDraft? = runCatching {
        val raw = savedState.get<String>(DRAFT_KEY) ?: return savedState.get<String>(PENDING_KEY)?.let {
            CaptureDraft(UUID.randomUUID().toString(), it, "", "", CapturedSignCategory.OTHER)
        }
        val json = JSONObject(raw)
        fun region(value: JSONArray?) = value?.let {
            TargetRegion(it.getDouble(0), it.getDouble(1), it.getDouble(2), it.getDouble(3))
        }
        val segments = json.optJSONArray("segments") ?: JSONArray()
        CaptureDraft(json.getString("id"), json.getString("image"), json.getString("raw"),
            json.getString("text"), CapturedSignCategory.valueOf(json.getString("category")),
            region(json.optJSONArray("region")), (0 until segments.length()).map { index ->
                val item = segments.getJSONObject(index)
                RecognizedTextSegment(item.getString("text"), region(item.optJSONArray("region")))
            })
    }.getOrNull()

    private companion object { const val DRAFT_KEY = "confirmed-capture-draft"; const val PENDING_KEY = "pending-photo" }
}
