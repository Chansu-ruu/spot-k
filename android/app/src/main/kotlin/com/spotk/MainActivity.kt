package com.spotk

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import com.spotk.ui.QuizViewModel
import com.spotk.ui.CaptureViewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.barabara.core.application.AcknowledgeMeaningUseCase
import com.barabara.core.application.CommitReviewResult
import com.barabara.core.application.CommitReviewUseCase
import com.barabara.core.application.IdentifierGenerator
import com.barabara.core.application.QuizEngine
import com.barabara.core.application.StartSessionUseCase
import com.barabara.core.application.LoadActiveSessionUseCase
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.application.CaptureSignUseCase
import com.barabara.core.application.CaptureSignResult
import com.barabara.core.application.LoadLearnerProfileUseCase
import com.barabara.core.application.UpdateLearnerProfileUseCase
import com.barabara.core.application.LoadCapturedSignCollectionUseCase
import com.barabara.core.application.ToggleSavedPocketUseCase
import com.barabara.core.application.LoadSavedPocketUseCase
import com.barabara.core.application.UpdateCapturedSignUseCase
import com.barabara.core.application.DeleteCapturedSignUseCase
import com.barabara.core.application.LearningStatsUseCase
import com.barabara.core.application.LearningStats
import com.barabara.core.model.LearnerProfile
import com.barabara.core.model.CapturedSign
import com.barabara.core.model.SignId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewChoice
import com.spotk.ui.SpotKApp
import com.spotk.platform.SignPhotoCatalog
import com.spotk.platform.KoreanSpeech
import com.spotk.platform.StudyStreak
import com.spotk.platform.StudyStreakStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The activity owns no learning rule. Hilt supplies the use case and the
 * Compose layer only emits a user intent to it.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var startSession: StartSessionUseCase

    @Inject
    lateinit var loadActiveSession: LoadActiveSessionUseCase

    @Inject
    lateinit var commitReview: CommitReviewUseCase

    @Inject
    lateinit var identifiers: IdentifierGenerator

    @Inject
    lateinit var catalog: SignCatalogPort

    @Inject
    lateinit var photos: SignPhotoCatalog

    @Inject
    lateinit var speech: KoreanSpeech

    @Inject
    lateinit var quizEngine: QuizEngine

    @Inject
    lateinit var studyStreakStore: StudyStreakStore

    private val quizModel: QuizViewModel by viewModels()
    private val captureModel: CaptureViewModel by viewModels()

    @Inject
    lateinit var loadLearnerProfile: LoadLearnerProfileUseCase

    @Inject
    lateinit var updateLearnerProfile: UpdateLearnerProfileUseCase

    @Inject
    lateinit var loadCapturedSigns: LoadCapturedSignCollectionUseCase

    @Inject
    lateinit var toggleSavedPocket: ToggleSavedPocketUseCase

    @Inject
    lateinit var loadSavedPocket: LoadSavedPocketUseCase

    @Inject
    lateinit var updateCaptureUseCase: UpdateCapturedSignUseCase

    @Inject
    lateinit var deleteCaptureUseCase: DeleteCapturedSignUseCase

    @Inject
    lateinit var learningStatsUseCase: LearningStatsUseCase

    @Inject lateinit var undoLastReview: com.barabara.core.application.UndoLastReviewUseCase
    private var lastReview by mutableStateOf<com.barabara.core.application.ReviewUndoSnapshot?>(null)

    @Inject lateinit var capturePhotos: com.barabara.core.application.CapturePhotoPort

    @Inject lateinit var acknowledgeMeaning: AcknowledgeMeaningUseCase

    private val learningGate = com.barabara.core.application.LearningOperationGate()
    private var sessionReady by mutableStateOf(false)
    private var sessionRestoreError by mutableStateOf<String?>(null)
    private var learningError by mutableStateOf<String?>(null)
    private var starting by mutableStateOf(false)
    private var activeSession by mutableStateOf<LearningSession?>(null)
    private var reviewInFlight by mutableStateOf(false)
    private var learnerProfile by mutableStateOf<LearnerProfile?>(null)
    private var capturedSigns by mutableStateOf<List<CapturedSign>>(emptyList())
    @Inject lateinit var loadStudyHistory: com.barabara.core.application.LoadStudyHistoryUseCase
    private var studyHistory by mutableStateOf<List<com.barabara.core.application.StudyHistoryEntry>>(emptyList())
    private var quizHistory by mutableStateOf<List<com.barabara.core.model.QuizRun>>(emptyList())
    @Inject lateinit var quizStore: com.barabara.core.application.QuizRunPort

    private var studySignIds by mutableStateOf<Set<SignId>>(emptySet())
    private var savedSignIds by mutableStateOf<Set<SignId>>(emptySet())
    private var learningStatsState by mutableStateOf(LearningStats(0, 0, 0))
    private var streak by mutableStateOf(StudyStreak(0, false))
    private var slowAudio by mutableStateOf(true)
    @Inject lateinit var resetStudy: com.barabara.core.application.StudyResetPort
    private var resettingStudy by mutableStateOf(false)
    private var resetError by mutableStateOf<String?>(null)
    private var profileError by mutableStateOf<String?>(null)
    private var profileSaveInFlight by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val captureUi by captureModel.state.collectAsState()
            val quizUi by quizModel.state.collectAsState()
            val resetGeneration by quizModel.resetGeneration.collectAsState()
            LaunchedEffect(resetGeneration) {
                if (resetGeneration > 0) {
                    lastReview = null
                    restoreActiveSession()
                    refreshLearningStats()
                    runCatching { withContext(Dispatchers.IO) { studyStreakStore.load() } }.onSuccess { streak = it }
                }
            }
            LaunchedEffect(quizUi.run?.finished, quizUi.run?.attempts?.size) { refreshHistory(); runCatching { withContext(Dispatchers.IO) { studyStreakStore.load() } }.onSuccess { streak = it } }
            LaunchedEffect(captureUi.result?.capturedSign?.id) {
                if (captureUi.result != null) refreshCapturedSigns()
            }
            SpotKApp(
                catalog = catalog,
                photos = photos,
                quizEngine = quizEngine,
                quizModel = quizModel,
                session = activeSession,
                reviewInFlight = reviewInFlight || starting || resettingStudy,
                sessionReady = sessionReady && !quizUi.resetting,
                sessionRestoreError = if (quizUi.resetting) null else sessionRestoreError,
                onRetryRestore = ::restoreActiveSession,
                onStartLearning = { startLearning(it) },
                onReview = ::submitReview,
                onNextMeaning = ::nextMeaning,
                canUndo = lastReview != null,
                onUndo = ::undoReview,
                learningError = learningError,
                onStopAudio = speech::stop,
                onSpeak = { speech.speak(it) },
                captureResult = captureUi.result,
                captureInFlight = captureUi.recognizing || captureUi.saving,
                captureError = captureUi.error,
                onCaptureSign = captureModel::recognizePhoto,
                captureUiState = captureUi,
                onCaptureTextChange = captureModel::updateText,
                onCaptureCategoryChange = captureModel::updateCategory,
                onCaptureSegment = captureModel::selectSegment,
                onConfirmCapture = captureModel::saveConfirmed,
                onCancelCapture = captureModel::cancel,
                onDiscardCapturePhoto = { uri -> lifecycleScope.launch(Dispatchers.IO) { runCatching { capturePhotos.discard(uri) } }; Unit },
                capturedSigns = capturedSigns,
                savedSignIds = savedSignIds,
                studySignIds = studySignIds,
                onStartSavedLearning = ::startSavedLearning,
                onToggleSavedSign = ::toggleSavedSign,
                onUpdateCapturedSign = ::updateCapturedSign,
                onDeleteCapturedSign = ::deleteCapturedSign,
                learningStats = learningStatsState,
                studyHistory = studyHistory,
                quizHistory = quizHistory,
                streakDays = streak.days,
                learnerProfile = learnerProfile,
                profileSaveInFlight = profileSaveInFlight,
                profileError = profileError,
                slowAudio = slowAudio,
                resettingStudy = resettingStudy,
                resetError = resetError,
                onResetStudy = ::resetLearning,
                onAudioSpeedChange = { slow -> runCatching { speech.setSlow(slow) }.onSuccess { slowAudio = slow } },
                onSaveProfile = ::saveProfile,
            )
        }

        restoreActiveSession()
        restoreProfile()
        restoreCapturedSigns()
        restoreSavedPocket()
        refreshLearningStats()
        lifecycleScope.launch { runCatching { withContext(Dispatchers.IO) { studyStreakStore.load() } }.onSuccess { streak = it } }
        slowAudio = speech.isSlow()
    }

    private fun finishLearningOperation(ticket: com.barabara.core.application.LearningOperationTicket, succeeded: Boolean) {
        if (learningGate.finish(ticket, succeeded)) restoreActiveSession()
    }

    private fun startLearning(category: com.barabara.core.model.SignCategory?, savedOnly: Boolean = false) {
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.START) ?: return
        starting = true
        learningError = null
        lifecycleScope.launch {
            try {
                activeSession = withContext(Dispatchers.IO) { startSession.execute(category = category, replaceActive = true, savedOnly = savedOnly) }
                lastReview = null
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { learningError = "Could not start your lesson. Please try again." }
            finally { finishLearningOperation(ticket, true); starting = false }
        }
    }

    private fun startSavedLearning() = startLearning(null, savedOnly = true)

    private fun nextMeaning() {
        val session = activeSession ?: return
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.REVIEW) ?: return
        reviewInFlight = true
        lifecycleScope.launch {
            try {
                activeSession = withContext(Dispatchers.IO) { acknowledgeMeaning.execute(session.id) }
                learningError = null
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { learningError = "Could not save your position. Please try again." }
            finally { finishLearningOperation(ticket, true); reviewInFlight = false }
        }
    }

    private fun restoreActiveSession() {
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.RESTORE) ?: return
        sessionReady = false
        sessionRestoreError = null
        lifecycleScope.launch {
            var succeeded = false
            try {
                activeSession = withContext(Dispatchers.IO) { loadActiveSession.execute() }
                sessionReady = true
                succeeded = true
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { sessionRestoreError = "Could not restore your lesson. Your saved data has not been erased." }
            finally { finishLearningOperation(ticket, succeeded) }
        }
    }

    private fun submitReview(choice: ReviewChoice) {
        val session = activeSession ?: return
        val exposure = session.currentExposure() ?: return
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.REVIEW) ?: return
        reviewInFlight = true
        learningError = null
        lifecycleScope.launch {
            try {
                val eventId = identifiers.newEventId()
                val result = withContext(Dispatchers.IO) {
                    commitReview.execute(eventId, session.id, exposure.id, exposure.signId, choice)
                }
                when (result) {
                    is CommitReviewResult.Committed -> {
                        activeSession = result.session
                        lastReview = result.undoSnapshot
                        withContext(Dispatchers.IO) { runCatching { studyStreakStore.recordStudy(sourceId = eventId.value) } }
                            .onSuccess { streak = it }
                    }
                    is CommitReviewResult.AlreadyCommitted -> activeSession = result.session
                    else -> {
                        activeSession = withContext(Dispatchers.IO) { loadActiveSession.execute() }
                        lastReview = null
                        learningError = "Your lesson was refreshed. Please try your answer again."
                    }
                }
                refreshLearningStats()
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { learningError = "Could not save your answer. Please try again." }
            finally { finishLearningOperation(ticket, true); reviewInFlight = false }
        }
    }

    private fun undoReview() {
        val snapshot = lastReview ?: return
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.REVIEW) ?: return
        reviewInFlight = true
        lifecycleScope.launch {
            try {
                activeSession = withContext(Dispatchers.IO) { undoLastReview.execute(snapshot) }
                lastReview = null
                withContext(Dispatchers.IO) { runCatching { studyStreakStore.removeStudy(snapshot.eventId.value) } }.onSuccess { streak = it }
                learningError = null
                refreshLearningStats()
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { learningError = "Could not undo this answer. Please try again." }
            finally { finishLearningOperation(ticket, true); reviewInFlight = false }
        }
    }

    private fun resetLearning() {
        val ticket = learningGate.begin(com.barabara.core.application.LearningOperation.START) ?: return
        if (!quizModel.beginReset()) { finishLearningOperation(ticket, true); resetError = "Please wait for your quiz to finish saving."; return }
        resettingStudy = true
        resetError = null
        lifecycleScope.launch {
            val committed = java.util.concurrent.atomic.AtomicBoolean(false)
            try {
                withContext(Dispatchers.IO) { resetStudy.resetLearning(); committed.set(true) }
                activeSession = null
                lastReview = null
                learningError = null
                refreshLearningStats()
                streak = withContext(Dispatchers.IO) { studyStreakStore.load() }
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { if (!committed.get()) resetError = "Could not reset learning. Please try again." }
            finally { quizModel.finishReset(committed.get()); finishLearningOperation(ticket, true); resettingStudy = false }
        }
    }

    private fun restoreProfile() {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { loadLearnerProfile.execute() }
                .getOrNull()
                ?.let { profile -> withContext(Dispatchers.Main) { learnerProfile = profile } }
        }
    }

    private fun saveProfile(nickname: String, avatarUri: String?, locale: String) {
        if (profileSaveInFlight) return
        profileSaveInFlight = true
        profileError = null
        lifecycleScope.launch(Dispatchers.IO) {
            val profile = runCatching { updateLearnerProfile.execute(nickname, avatarUri, locale) }.getOrNull()
            withContext(Dispatchers.Main) {
                profile?.let { learnerProfile = it }
                profileError = if (profile == null) "Could not save your profile. Please try another photo or check storage." else null
                profileSaveInFlight = false
            }
        }
    }

    private fun restoreCapturedSigns() = refreshCapturedSigns()

    private fun refreshCapturedSigns() {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { loadCapturedSigns.execute() }
                .getOrNull()
                ?.let { collection -> withContext(Dispatchers.Main) { capturedSigns = collection } }
        }
    }

    private fun restoreSavedPocket() {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { loadSavedPocket.execute().map { it.signId }.toSet() }
                .getOrNull()
                ?.let { ids -> withContext(Dispatchers.Main) { savedSignIds = ids } }
        }
    }

    private fun toggleSavedSign(signId: SignId) {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { toggleSavedPocket.execute(signId) }
            restoreSavedPocket()
        }
    }

    private fun updateCapturedSign(id: String, text: String, category: com.barabara.core.model.CapturedSignCategory) {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { updateCaptureUseCase.execute(id, text, category) }
            refreshCapturedSigns()
        }
    }

    private fun deleteCapturedSign(id: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { deleteCaptureUseCase.execute(id) }
            refreshCapturedSigns()
        }
    }

    private fun refreshHistory() {
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { loadStudyHistory.execute() to quizStore.history() } }
                .onSuccess { studyHistory = it.first; quizHistory = it.second }
        }
    }

    private fun refreshLearningStats() {
        refreshHistory()
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { learningStatsUseCase.execute() to learningStatsUseCase.savedSignIds() }
                .getOrNull()
                ?.let { summary -> withContext(Dispatchers.Main) { learningStatsState = summary.first; studySignIds = summary.second } }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(RESTORE_ACTIVE_SESSION, activeSession != null)
        super.onSaveInstanceState(outState)
    }

    override fun onStop() {
        speech.stop()
        super.onStop()
    }

    override fun onDestroy() {
        speech.close()
        super.onDestroy()
    }

    private companion object {
        const val RESTORE_ACTIVE_SESSION = "restore_active_session"
    }
}
