package com.spotk.ui

import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.IconButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.application.QuizEngine
import com.barabara.core.application.SwipeGestureInterpreter
import com.barabara.core.application.CaptureSignResult
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewChoice
import com.barabara.core.model.LearnerProfile
import com.barabara.core.model.CapturedSign
import com.barabara.core.model.SignId
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.SessionStatus
import com.barabara.core.application.LearningStats
import com.spotk.platform.SignPhotoCatalog
import com.spotk.platform.SignCrop
import com.spotk.platform.SignPhotoCropper
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SpotKDestination(val route: String, val label: String, val mark: String) {
    HOME("home", "Home", "⌂"),
    LEARN("learn", "Learn", "▣"),
    COLLECTION("collection", "Collection", "▦"),
    PROFILE("profile", "Profile", "◎"),
}

private val Ink = Color(0xFF162033)
private val Berry = Color(0xFF0856FF)
private val BerrySoft = Color(0xFFEDF3FF)
private val Canvas = Color(0xFFFDFDFF)
private val Mint = Color(0xFF00AF70)

private fun collectionTierFor(count: Int): String =
    com.barabara.core.application.TierCalculator().calculate(count).tier.name.lowercase().replaceFirstChar { it.titlecase() }


/** Thin UI shell. Learning decisions are committed only through the injected use case callback. */
@Composable
fun SpotKApp(
    catalog: SignCatalogPort,
    photos: SignPhotoCatalog,
    quizEngine: QuizEngine,
    quizModel: QuizViewModel,
    session: LearningSession?,
    reviewInFlight: Boolean,
    sessionReady: Boolean,
    sessionRestoreError: String?,
    onRetryRestore: () -> Unit,
    onStartLearning: (com.barabara.core.model.SignCategory?) -> Unit,
    onReview: (ReviewChoice) -> Unit,
    onNextMeaning: () -> Unit,
    canUndo: Boolean,
    onUndo: () -> Unit,
    learningError: String?,
    onStopAudio: () -> Unit,
    onSpeak: (String) -> Boolean,
    captureResult: CaptureSignResult?,
    captureInFlight: Boolean,
    captureError: String?,
    onCaptureSign: (String) -> Unit,
    captureUiState: CaptureUiState,
    onCaptureTextChange: (String) -> Unit,
    onCaptureCategoryChange: (CapturedSignCategory) -> Unit,
    onCaptureSegment: (Int) -> Unit,
    onConfirmCapture: () -> Unit,
    onCancelCapture: () -> Unit,
    onDiscardCapturePhoto: (String) -> Unit,
    capturedSigns: List<CapturedSign>,
    savedSignIds: Set<SignId>,
    studySignIds: Set<SignId>,
    onStartSavedLearning: () -> Unit,
    onToggleSavedSign: (SignId) -> Unit,
    onUpdateCapturedSign: (String, String, CapturedSignCategory) -> Unit,
    onDeleteCapturedSign: (String) -> Unit,
    learningStats: LearningStats,
    studyHistory: List<com.barabara.core.application.StudyHistoryEntry>,
    quizHistory: List<com.barabara.core.model.QuizRun>,
    streakDays: Int,
    learnerProfile: LearnerProfile?,
    profileSaveInFlight: Boolean,
    profileError: String?,
    slowAudio: Boolean,
    resettingStudy: Boolean,
    resetError: String?,
    onResetStudy: () -> Unit,
    onAudioSpeedChange: (Boolean) -> Unit,
    onSaveProfile: (nickname: String, avatarUri: String?, locale: String) -> Unit,
) {
    if (!sessionReady) {
        Column(Modifier.fillMaxSize().background(Color.White).padding(24.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            if (sessionRestoreError == null) androidx.compose.material3.CircularProgressIndicator()
            else {
                Text(sessionRestoreError, color = Color(0xFFC5284A))
                Button(onClick = onRetryRestore) { Text(ui("Retry", "もう一度試す")) }
            }
        }
        return
    }
    val navController = rememberNavController()
    val backStack = navController.currentBackStackEntryAsState()
    val currentRoute = backStack.value?.destination?.route ?: SpotKDestination.HOME.route
    DisposableEffect(currentRoute) { onDispose { onStopAudio() } }
    var scanRequested by rememberSaveable { mutableStateOf(false) }
    var newLessonConfirmation by remember { mutableStateOf(false) }
    var requestedCategory by remember { mutableStateOf<com.barabara.core.model.SignCategory?>(null) }
    var requestedSaved by remember { mutableStateOf(false) }
    val requestLesson: (com.barabara.core.model.SignCategory?, Boolean) -> Unit = request@{ category, saved ->
        if (reviewInFlight) return@request
        requestedCategory = category
        requestedSaved = saved
        if (session?.status == SessionStatus.ACTIVE || session?.pendingMeaning != null) newLessonConfirmation = true
        else {
            if (saved) onStartSavedLearning() else onStartLearning(category)
            navController.navigate("lesson") { launchSingleTop = true }
        }
    }


    CompositionLocalProvider(LocalSpotJapanese provides (learnerProfile?.interfaceLocale?.language == "ja")) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Berry,
            onPrimary = Color.White,
            primaryContainer = BerrySoft, onPrimaryContainer = Berry,
            secondaryContainer = BerrySoft, onSecondaryContainer = Berry,
            secondary = Mint,
            background = Canvas,
            surface = Color.White,
            surfaceVariant = Color(0xFFF0F2F7),
            onSurface = Ink,
        ),
    ) {
        if (newLessonConfirmation) {
            androidx.compose.material3.AlertDialog(onDismissRequest = { newLessonConfirmation = false },
                title = { Text(ui("Start a new lesson?", "新しい学習を始めますか？")) },
                text = { Text(ui("Your saved answers stay. The unfinished lesson will be replaced.", "学習記録は残ります。途中の学習は新しい学習に切り替わります。")) },
                confirmButton = { Button(onClick = {
                    newLessonConfirmation = false
                    if (requestedSaved) onStartSavedLearning() else onStartLearning(requestedCategory)
                    navController.navigate("lesson") { launchSingleTop = true }
                }) { Text(ui("Start", "始める")) } },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { newLessonConfirmation = false }) { Text(ui("Cancel", "キャンセル")) } })
        }
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    SpotKDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = Berry, selectedTextColor = Berry,
                                indicatorColor = BerrySoft, unselectedIconColor = Color(0xFF8590A4),
                                unselectedTextColor = Color(0xFF8590A4)),
                            selected = (if (currentRoute in listOf("lesson", "quiz", "saved") || currentRoute.startsWith("word/")) "learn" else if (currentRoute in listOf("history", "profile-edit", "settings", "favorites")) "profile" else currentRoute) == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    launchSingleTop = true
                                    popUpTo(SpotKDestination.HOME.route) { saveState = true }
                                    restoreState = true
                                }
                            },
                            icon = {
                                Surface(
                                    color = if (currentRoute == destination.route) BerrySoft else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Text(destination.mark, modifier = Modifier.padding(horizontal = 13.dp, vertical = 3.dp), fontWeight = FontWeight.Black)
                                }
                            },
                            label = { Text(when(destination) { SpotKDestination.HOME -> ui("Home", "ホーム"); SpotKDestination.LEARN -> ui("Learn", "学習"); SpotKDestination.COLLECTION -> ui("Collection", "コレクション"); SpotKDestination.PROFILE -> ui("Profile", "プロフィール") }, fontWeight = FontWeight.Bold) },
                        )
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = SpotKDestination.HOME.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(SpotKDestination.HOME.route) {
                    PrototypeHome(catalog, photos, learnerProfile, learningStats, streakDays, capturedSigns.size,
                        onLesson = { if (session == null || (session.status != SessionStatus.ACTIVE && session.pendingMeaning == null)) onStartLearning(null); navController.navigate("lesson") },
                        onScan = { scanRequested = true; navController.navigate(SpotKDestination.COLLECTION.route) },
                        onCollection = { navController.navigate(SpotKDestination.COLLECTION.route) },
                        onProfile = { navController.navigate(SpotKDestination.PROFILE.route) },
                        onHistory = { navController.navigate("history") })
                }
                composable(SpotKDestination.LEARN.route) {
                    PrototypeLearn(catalog, photos, session?.status == SessionStatus.ACTIVE || session?.pendingMeaning != null,
                        onStart = { category -> requestLesson(category, false) },
                        onResume = { navController.navigate("lesson") },
                        onSaved = { navController.navigate("saved") }, onQuiz = { navController.navigate("quiz") },
                        onHistory = { navController.navigate("history") },
                        onWord = { id -> navController.navigate("word/${id.value}") })
                }
                composable("lesson") {
                    LearnDeckScreen(
                        catalog = catalog,
                        photos = photos,
                        session = session,
                        reviewInFlight = reviewInFlight,
                        onReview = onReview,
                        onNextMeaning = onNextMeaning,
                        canUndo = canUndo,
                        onUndo = onUndo,
                        onCloseLesson = { navController.popBackStack() },
                        learningError = learningError,
                        onStopAudio = onStopAudio,
                        onSpeak = onSpeak,
                        savedSignIds = savedSignIds,
                        onToggleSavedSign = onToggleSavedSign,
                        learningStats = learningStats,
                        streakDays = streakDays,
                    )
                }
                composable("quiz") { QuizScreen(catalog, photos, quizModel, onSpeak, onStopAudio) }
                composable(SpotKDestination.COLLECTION.route) {
                    CollectionScreen(
                        autoScan = scanRequested,
                        onScanStarted = { scanRequested = false },
                        onSpeak = onSpeak,
                        result = captureResult,
                        inFlight = captureInFlight,
                        error = captureError,
                        onCaptureSign = onCaptureSign,
                        captureUiState = captureUiState,
                        onCaptureTextChange = onCaptureTextChange,
                        onCaptureCategoryChange = onCaptureCategoryChange,
                        onCaptureSegment = onCaptureSegment,
                        onConfirmCapture = onConfirmCapture,
                        onCancelCapture = onCancelCapture,
                        onDiscardCapturePhoto = onDiscardCapturePhoto,
                        capturedSigns = capturedSigns,
                        onUpdateCapturedSign = onUpdateCapturedSign,
                        onDeleteCapturedSign = onDeleteCapturedSign,
                    )
                }
                composable(SpotKDestination.PROFILE.route) {
                    PrototypeProfile(learnerProfile, learningStats, streakDays, capturedSigns.size, catalog.cards().size,
                        onEdit = { navController.navigate("profile-edit") }, onSaved = { navController.navigate("saved") },
                        onFavorites = { navController.navigate("favorites") }, onHistory = { navController.navigate("history") },
                        onSettings = { navController.navigate("settings") })
                }
                composable("word/{id}") { entry ->
                    catalog.cardFor(SignId(checkNotNull(entry.arguments?.getString("id"))))?.let { card ->
                        WordDetailScreen(card, photos, onSpeak) { navController.popBackStack() }
                    }
                }
                composable("saved") { SavedWordsScreen(catalog, studySignIds, photos, onSpeak, "Saved words", onPractice = { requestLesson(null, true) }) }
                composable("favorites") { SavedWordsScreen(catalog, savedSignIds, photos, onSpeak, "Favorites") }
                composable("history") { HistoryScreen(learningStats, streakDays, studyHistory, quizHistory, catalog) }
                composable("settings") {
                    SettingsScreen(learnerProfile, slowAudio, onAudioSpeedChange, resettingStudy, resetError, onResetStudy) { locale ->
                        onSaveProfile(learnerProfile?.nickname ?: "Explorer", learnerProfile?.avatarUri, locale)
                    }
                }
                composable("profile-edit") {
                    ProfileScreen(
                        profile = learnerProfile,
                        saveInFlight = profileSaveInFlight,
                        error = profileError,
                        onCancel = { navController.popBackStack() },
                        onSaveProfile = onSaveProfile,
                        catalog = catalog,
                        savedSignIds = savedSignIds,
                        stats = learningStats,
                    )
                }
            }
        }
    }
}
}

@Composable
private fun LearnDeckScreen(
    catalog: SignCatalogPort,
    photos: SignPhotoCatalog,
    session: LearningSession?,
    reviewInFlight: Boolean,
    onReview: (ReviewChoice) -> Unit,
    onNextMeaning: () -> Unit,
    onCloseLesson: () -> Unit,
    canUndo: Boolean,
    onUndo: () -> Unit,
    learningError: String?,
    onStopAudio: () -> Unit,
    onSpeak: (String) -> Boolean,
    savedSignIds: Set<SignId>,
    onToggleSavedSign: (SignId) -> Unit,
    learningStats: LearningStats,
    streakDays: Int,
) {
    DisposableEffect(Unit) { onDispose { onStopAudio() } }
    val exposure = session?.currentExposure()
    val card = (session?.pendingMeaning ?: exposure?.signId)?.let(catalog::cardFor)
    val reviewing = session?.pendingMeaning != null
    var speechUnavailable by remember(exposure?.id) { mutableStateOf(false) }
    var dragFraction by remember(exposure?.id) { mutableFloatStateOf(0f) }
    val interpreter = remember { SwipeGestureInterpreter() }
    val isJapanese = LocalSpotJapanese.current
    val submitChoice: (ReviewChoice) -> Unit = { choice ->
        onReview(choice)
    }
    val previewColor = when {
        dragFraction >= SwipeGestureInterpreter.DEFAULT_THRESHOLD -> Color(0xFFE6F7EE)
        dragFraction <= -SwipeGestureInterpreter.DEFAULT_THRESHOLD -> Color(0xFFFFE7EA)
        else -> MaterialTheme.colorScheme.surface
    }

    if (card == null || session == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(Canvas).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (session?.status == SessionStatus.COMPLETED) {
                Surface(color = Color(0xFFE8FAF1), shape = RoundedCornerShape(32.dp), modifier = Modifier.size(94.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("✓", style = MaterialTheme.typography.displayLarge, color = Mint, fontWeight = FontWeight.Black) }
                }
                Spacer(Modifier.height(18.dp))
                Text(ui("Session complete!", "学習おつかれさま！"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Ink)
                Text(ui("You reviewed ${session.baseSignIds.size} signs today.", "${session.baseSignIds.size}個の看板を学習しました。"), color = Color(0xFF68758C))
                Spacer(Modifier.height(24.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
                    TextButtonWithUndo(canUndo && !reviewInFlight, onUndo)
                }
            } else {
                Text(ui("Start learning from Home", "ホームから学習を始めましょう"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Canvas)
            .then(if (reviewing) Modifier.verticalScroll(rememberScrollState()) else Modifier).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Text("×", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.clickable(onClick = onCloseLesson).padding(horizontal = 13.dp, vertical = 6.dp), color = Ink)
            }
            Spacer(Modifier.width(14.dp))
            LinearProgressIndicator(
                progress = { session.queue.take(session.cursor).map { it.signId }.distinct().size.toFloat() / session.baseSignIds.size.coerceAtLeast(1) },
                modifier = Modifier.weight(1f).height(10.dp),
                color = Berry,
                trackColor = Color(0xFFE7EAF0),
            )
            Spacer(Modifier.width(14.dp))
            Text("${session.queue.take(session.cursor).map { it.signId }.distinct().size} / ${session.baseSignIds.size}", color = Ink)
        }
        learningError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Box(modifier = Modifier.fillMaxWidth().then(if (reviewing) Modifier.height(420.dp) else Modifier.weight(1f)), contentAlignment = Alignment.Center) {
            // Two quiet cards behind the active card preserve a real deck affordance.
            Card(
                modifier = Modifier.matchParentSize().graphicsLayer { scaleX = .94f; scaleY = .98f; translationY = 9.dp.toPx() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {}
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = dragFraction * size.width * .22f; rotationZ = dragFraction * 7f }
                    .pointerInput(exposure?.id, reviewInFlight, reviewing) {
                        if (!reviewing && !reviewInFlight) detectHorizontalDragGestures(
                            onHorizontalDrag = { change, amount ->
                                change.consume()
                                dragFraction = (dragFraction + amount / size.width).coerceIn(-1f, 1f)
                            },
                            onDragEnd = {
                                interpreter.choiceFor(dragFraction.toDouble())?.let { choice ->
                                    if (!reviewInFlight && !reviewing) submitChoice(choice)
                                }
                                dragFraction = 0f
                            },
                            onDragCancel = { dragFraction = 0f },
                        )
                    },
                colors = CardDefaults.cardColors(containerColor = previewColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SignPhoto(photos, card.sign.id, showTargetOutline = true, modifier = Modifier.weight(1f).fillMaxWidth())
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (reviewing) {
                            Text(card.sign.targetTextKo, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Ink)
                            Text(if (isJapanese) card.japaneseMeaning else card.englishMeaning, style = MaterialTheme.typography.headlineSmall)
                        }

                    }
                }
            }
        }
        if (reviewing) {
            Button(onClick = { speechUnavailable = !onSpeak(card.sign.targetTextKo) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF9F4), contentColor = Mint)) {
                Text(ui("🔊 Listen", "🔊 発音を聞く"), fontWeight = FontWeight.Black)
            }
            OutlinedButton(
                onClick = { onToggleSavedSign(card.sign.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) { Text(if (card.sign.id in savedSignIds) ui("★ Favorited", "★ お気に入り") else ui("☆ Add to favorites", "☆ お気に入りに追加"), fontWeight = FontWeight.Bold) }
            if (speechUnavailable) Text(ui("Korean speech is unavailable on this device.", "韓国語の音声を再生できません。端末の音声設定をご確認ください。"))
            Button(onClick = onNextMeaning, enabled = !reviewInFlight, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Mint)) {
                Text(ui("Got it, next sign  →", "次の看板へ →"), fontWeight = FontWeight.Black)
            }
        } else {
            Text(ui("← Learn it     ·     Know it →", "← 覚える     ·     わかる →"), modifier = Modifier.align(Alignment.CenterHorizontally), color = Color(0xFF748197), fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { submitChoice(ReviewChoice.LEARN) },
                    enabled = !reviewInFlight,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC5284A)),
                ) { Text(ui("I don't know", "わからない"), fontWeight = FontWeight.Black) }
                Button(
                    onClick = { onReview(ReviewChoice.KNOW) },
                    enabled = !reviewInFlight,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint),
                ) { Text(ui("I know it", "わかる"), fontWeight = FontWeight.Black) }
            }
        }
        if (canUndo) TextButtonWithUndo(!reviewInFlight, onUndo)
    }
}

@Composable
private fun TextButtonWithUndo(enabled: Boolean, onUndo: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onUndo, enabled = enabled) {
        Text(ui("↶ Undo last swipe", "↶ 直前の回答を戻す"))
    }
}

@Composable
private fun CollectionScreen(
    autoScan: Boolean,
    onScanStarted: () -> Unit,
    onSpeak: (String) -> Boolean,
    result: CaptureSignResult?,
    inFlight: Boolean,
    error: String?,
    onCaptureSign: (String) -> Unit,
    captureUiState: CaptureUiState,
    onCaptureTextChange: (String) -> Unit,
    onCaptureCategoryChange: (CapturedSignCategory) -> Unit,
    onCaptureSegment: (Int) -> Unit,
    onConfirmCapture: () -> Unit,
    onCancelCapture: () -> Unit,
    onDiscardCapturePhoto: (String) -> Unit,
    capturedSigns: List<CapturedSign>,
    onUpdateCapturedSign: (String, String, CapturedSignCategory) -> Unit,
    onDeleteCapturedSign: (String) -> Unit,
) {
    val context = LocalContext.current
    val cropper = remember(context) { SignPhotoCropper(context) }
    val cropScope = androidx.compose.runtime.rememberCoroutineScope()
    var preparingPhoto by remember { mutableStateOf(false) }
    var selectedPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            selectedPhotoUri = it.toString()
        }
    }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) selectedPhotoUri = pendingCameraUri
        else pendingCameraUri?.let(onDiscardCapturePhoto)
        pendingCameraUri = null
    }
    var filter by remember { mutableStateOf<CapturedSignCategory?>(null) }
    var selectedCapture by remember { mutableStateOf<CapturedSign?>(null) }
    var editingCapture by remember { mutableStateOf<CapturedSign?>(null) }
    val filteredSigns = remember(capturedSigns, filter) {
        capturedSigns.filter { filter == null || it.category == filter }
    }
    val tier = com.barabara.core.application.TierCalculator().calculate(capturedSigns.size)
    var showGoals by rememberSaveable { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val openCamera: () -> Unit = {
        runCatching {
            val folder = File(context.filesDir, "captured_signs").apply { mkdirs() }
            val file = File.createTempFile("spotk-sign-", ".jpg", folder)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri.toString()
            camera.launch(uri)
        }.onFailure { photoError = "Camera is unavailable. Choose a photo instead." }
    }
    androidx.compose.runtime.LaunchedEffect(autoScan) { if (autoScan) { onScanStarted(); openCamera() } }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(ui("Collection", "コレクション"), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Ink)
        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF081E38)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(ui("Total collected", "集めた看板"), color = Color(0xFFB8C8E0))
                        Text(capturedSigns.size.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(ui("Current tier", "現在のティア"), color = Color(0xFFB8C8E0))
                        Text(tier.tier.name.lowercase().replaceFirstChar { it.titlecase() }, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("⬡", color = Color(0xFF7EACFF), style = MaterialTheme.typography.displayMedium)
                }
                LinearProgressIndicator(progress = { tier.progressPercent / 100f }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF70A5FF), trackColor = Color(0xFF263F5A))
                Text(tier.nextTierAt?.let { ui("${it - capturedSigns.size} to the next tier", "次のティアまであと${it - capturedSigns.size}個") }
                    ?: ui("Highest tier reached", "最高ティアに到達"), color = Color(0xFFB8C8E0))
            }
        }
        androidx.compose.material3.TextButton(onClick = { showGoals = !showGoals }) { Text(ui("Tier goals", "ティアの目標")) }
        if (showGoals) com.barabara.core.model.CollectionTier.entries.forEach { item ->
            Text("${item.name.lowercase().replaceFirstChar { it.titlecase() }} · ${item.minimumCaptures}~${item.nextTierAt?.minus(1) ?: ""}")
        }
        Text(ui("Categories", "カテゴリー"), style = MaterialTheme.typography.titleMedium, color = Ink)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CollectionFilterChip(ui("All", "すべて"), filter == null) { filter = null }
            CapturedSignCategory.entries.forEach { category ->
                CollectionFilterChip(captureCategoryName(category, LocalSpotJapanese.current), filter == category) { filter = category }
            }
        }
        Text(ui("Recent captures", "最近集めた看板"), style = MaterialTheme.typography.titleMedium, color = Ink)
        filteredSigns.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { sign ->
                    Column(Modifier.weight(1f).clickable { selectedCapture = sign }, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp)) { LocalPhoto(sign.imageUri, Modifier.fillMaxWidth().aspectRatio(1f), maxEdge = 256) }
                        Text(sign.koreanText, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(captureCategoryName(sign.category, LocalSpotJapanese.current), style = MaterialTheme.typography.labelSmall, color = Color(0xFF7E8BA2))
                        Text(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd").withZone(java.time.ZoneId.systemDefault()).format(sign.capturedAt),
                            style = MaterialTheme.typography.labelSmall, color = Color(0xFF9BA4B5))
                    }
                }
                repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (filteredSigns.isEmpty()) Text(ui("No signs here yet", "まだ看板がありません"), color = Color(0xFF8A96AB))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { Text(ui("Saved: ", "保存しました：") + it.capturedSign.koreanText, color = Berry) }
        Button(onClick = openCamera, enabled = !inFlight, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(14.dp)) {
            Text(if (inFlight) ui("Reading your sign…", "看板を読み取っています…") else ui("Scan Sign", "看板を撮る"), fontWeight = FontWeight.Bold)
        }
        OutlinedButton(onClick = { runCatching { picker.launch(arrayOf("image/*")) }.onFailure { photoError = "Could not open gallery." } },
            enabled = !inFlight, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text(ui("Choose photo", "写真を選ぶ")) }
        if (inFlight && !captureUiState.saving) androidx.compose.material3.TextButton(onClick = onCancelCapture) { Text(ui("Cancel recognition", "読み取りを中止")) }
    }
    selectedCapture?.let { sign ->
        Dialog(onDismissRequest = { selectedCapture = null }) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LocalPhoto(sign.imageUri, Modifier.fillMaxWidth().height(270.dp), sign.targetRegion)
                    Text(sign.koreanText.ifBlank { "Unrecognized sign" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = Ink)
                    Text(sign.category.name.lowercase().replaceFirstChar { it.titlecase() }, color = Berry, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { onSpeak(sign.koreanText) }) { Text(ui("Listen", "発音を聞く")) }
                    OutlinedButton(onClick = { editingCapture = sign }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(ui("Edit recognition", "読み取り結果を修正"), fontWeight = FontWeight.Bold) }
                    OutlinedButton(onClick = { onDeleteCapturedSign(sign.id); selectedCapture = null }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Berry)) { Text(ui("Remove from collection", "コレクションから削除"), fontWeight = FontWeight.Bold) }
                    Button(onClick = { selectedCapture = null }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(ui("Done", "完了"), fontWeight = FontWeight.Black) }
                }
            }
        }
    }
    editingCapture?.let { sign ->
        EditCapturedSignDialog(
            capture = sign,
            onDismiss = { editingCapture = null },
            onSave = { text, category ->
                onUpdateCapturedSign(sign.id, text, category)
                editingCapture = null
                selectedCapture = null
            },
        )
    }
    if (captureUiState.draft != null) {
        CaptureReviewDialog(captureUiState, onCaptureTextChange, onCaptureCategoryChange,
            onCaptureSegment, onConfirmCapture, onCancelCapture)
    }
    selectedPhotoUri?.let { sourceUri ->
        CropAndScanDialog(
            sourceUri = sourceUri,
            preparing = preparingPhoto,
            preparationError = photoError,
            onDismiss = { if (!preparingPhoto) { onDiscardCapturePhoto(sourceUri); selectedPhotoUri = null } },
            onScanWholePhoto = {
                if (!preparingPhoto) {
                preparingPhoto = true
                cropScope.launch {
                    runCatching { withContext(Dispatchers.IO) { cropper.crop(sourceUri, SignCrop(0f, 0f, 1f)) } }
                        .onSuccess { selectedPhotoUri = null; onDiscardCapturePhoto(sourceUri); onCaptureSign(it) }
                        .onFailure { photoError = "Could not prepare this photo. Try another image." }
                    preparingPhoto = false
                }
                }
            },
            onScanCrop = { crop ->
                if (!preparingPhoto) {
                preparingPhoto = true
                cropScope.launch {
                    val croppedUri = withContext(Dispatchers.IO) {
                        runCatching { cropper.crop(sourceUri, crop) }.getOrNull()
                    }
                    if (croppedUri == null) photoError = "Could not prepare the selected area. Please try again."
                    else { selectedPhotoUri = null; onDiscardCapturePhoto(sourceUri); onCaptureSign(croppedUri) }
                    preparingPhoto = false
                }
                }
            },
        )
    }
}

@Composable
private fun CollectionFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) Berry else Color.White,
        contentColor = if (selected) Color.White else Ink,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable(onClick = onClick),
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CropAndScanDialog(
    sourceUri: String,
    preparing: Boolean,
    preparationError: String?,
    onDismiss: () -> Unit,
    onScanWholePhoto: () -> Unit,
    onScanCrop: (SignCrop) -> Unit,
) {
    var horizontal by rememberSaveable(sourceUri) { mutableFloatStateOf(0f) }
    var vertical by rememberSaveable(sourceUri) { mutableFloatStateOf(0f) }
    var zoom by rememberSaveable(sourceUri) { mutableFloatStateOf(1.5f) }
    Dialog(onDismissRequest = { if (!preparing) onDismiss() }) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(ui("Choose the sign area", "読み取る範囲を選択"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Ink)
                Text(ui("Move the focus toward the word you want to learn.", "知りたい言葉が枠に入るように調整してください。"), color = Color(0xFF68758C))
                LocalPhoto(sourceUri, Modifier.fillMaxWidth().height(230.dp), com.barabara.core.model.PhotoGeometry.cropRegion(horizontal.toDouble(), vertical.toDouble(), zoom.toDouble()))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SmallCropButton("←") { horizontal = (horizontal - .25f).coerceAtLeast(-1f) }
                    SmallCropButton("↑") { vertical = (vertical - .25f).coerceAtLeast(-1f) }
                    SmallCropButton("↓") { vertical = (vertical + .25f).coerceAtMost(1f) }
                    SmallCropButton("→") { horizontal = (horizontal + .25f).coerceAtMost(1f) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { zoom = (zoom - .25f).coerceAtLeast(1f) }, modifier = Modifier.weight(1f)) { Text(ui("Wider", "範囲を広げる")) }
                    OutlinedButton(onClick = { zoom = (zoom + .25f).coerceAtMost(2.5f) }, modifier = Modifier.weight(1f)) { Text(ui("Zoom in", "範囲を絞る")) }
                }
                Button(
                    onClick = { onScanCrop(SignCrop(horizontal, vertical, zoom)) },
                    enabled = !preparing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Berry),
                ) { Text(ui("Scan selected area", "この範囲を読み取る"), fontWeight = FontWeight.Black) }
                preparationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                OutlinedButton(onClick = onScanWholePhoto, enabled = !preparing, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp)) { Text(ui("Scan whole photo", "写真全体を読み取る")) }
            }
        }
    }
}

@Composable
private fun SmallCropButton(label: String, onClick: () -> Unit) {
    Surface(
        color = Color(0xFFF1F3F8),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(48.dp).clickable(onClick = onClick),
    ) {
        Text(
            label,
            modifier = Modifier.padding(vertical = 9.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun EditCapturedSignDialog(
    capture: CapturedSign,
    onDismiss: () -> Unit,
    onSave: (String, CapturedSignCategory) -> Unit,
) {
    var text by rememberSaveable(capture.id) { mutableStateOf(capture.koreanText) }
    var category by rememberSaveable(capture.id) { mutableStateOf(capture.category) }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(ui("Correct this sign", "読み取り結果を修正"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Ink)
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(ui("Korean text", "韓国語の表記")) }, modifier = Modifier.fillMaxWidth())
                CapturedSignCategory.entries.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { item ->
                            CollectionFilterChip(item.name.lowercase().replaceFirstChar { it.titlecase() }, category == item) { category = item }
                        }
                    }
                }
                Button(onClick = { onSave(text, category) }, enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(ui("Save correction", "修正を保存"), fontWeight = FontWeight.Black) }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    profile: LearnerProfile?,
    saveInFlight: Boolean,
    error: String?,
    onCancel: () -> Unit,
    onSaveProfile: (nickname: String, avatarUri: String?, locale: String) -> Unit,
    catalog: SignCatalogPort,
    savedSignIds: Set<SignId>,
    stats: LearningStats,
) {
    var profilePhotoError by remember { mutableStateOf<String?>(null) }
    var nickname by remember(profile?.nickname) { mutableStateOf(profile?.nickname ?: "Explorer") }
    var avatarUri by remember(profile?.avatarUri) { mutableStateOf(profile?.avatarUri) }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            avatarUri = it.toString()
        }
    }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) avatarUri = pendingCameraUri ?: avatarUri
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Canvas).verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(ui("My profile", "プロフィール"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Ink, modifier = Modifier.align(Alignment.Start))
        Surface(color = BerrySoft, shape = RoundedCornerShape(38.dp), modifier = Modifier.size(104.dp)) {
            Box(contentAlignment = Alignment.Center) {
                val savedAvatar = avatarUri
                if (savedAvatar == null) {
                    Text("◎", style = MaterialTheme.typography.displaySmall, color = Berry, fontWeight = FontWeight.Black)
                } else {
                    LocalPhoto(savedAvatar, Modifier.fillMaxSize())
                }
            }
        }
        Text(nickname.ifBlank { "Explorer" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Ink)
        if (avatarUri != null) androidx.compose.material3.TextButton(onClick = { avatarUri = null }, enabled = !saveInFlight) { Text(ui("Remove photo", "写真を削除")) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        profilePhotoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text(ui("Choose profile photo", "写真を選ぶ"))
        }
        OutlinedButton(
            onClick = {
                runCatching {
                    val folder = File(context.filesDir, "profile_photos").apply { mkdirs() }
                    val file = File.createTempFile("spotk-profile-", ".jpg", folder)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    pendingCameraUri = uri.toString()
                    camera.launch(uri)
                }.onFailure { profilePhotoError = "Could not open camera. Try choosing a photo." }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(ui("Take profile photo", "写真を撮る")) }
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text(ui("Nickname", "ニックネーム")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { onSaveProfile(nickname, avatarUri, profile?.interfaceLocale?.value ?: "en") },
            enabled = nickname.codePointCount(0, nickname.length) <= 20 && !saveInFlight,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (saveInFlight) ui("Saving…", "保存中…") else ui("Save profile", "プロフィールを保存")) }
        androidx.compose.material3.TextButton(onClick = onCancel, enabled = !saveInFlight) { Text(ui("Cancel", "キャンセル")) }
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ui("Your progress", "学習の記録"), fontWeight = FontWeight.Black, color = Ink)
                Text("${stats.learnedCount} learned · ${stats.masteredCount} mastered · ${stats.dueCount} due", color = Color(0xFF68758C))
            }
        }
        if (savedSignIds.isNotEmpty()) {
            Text(ui("Saved pocket", "保存した単語"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Ink, modifier = Modifier.align(Alignment.Start))
            savedSignIds.mapNotNull(catalog::cardFor).forEach { card ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("★", color = Berry, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(12.dp))
                        Column { Text(card.sign.targetTextKo, fontWeight = FontWeight.Black, color = Ink); Text(card.englishMeaning, color = Color(0xFF68758C)) }
                    }
                }
            }
        }
    }
}
