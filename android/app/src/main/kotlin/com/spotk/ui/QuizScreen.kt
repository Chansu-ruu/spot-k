package com.spotk.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barabara.core.application.QuizRules
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.model.*
import com.spotk.platform.SignPhotoCatalog

@Composable
fun QuizScreen(catalog: SignCatalogPort, photos: SignPhotoCatalog, model: QuizViewModel,
    speak: (String) -> Boolean, stopAudio: () -> Unit) {
    DisposableEffect(Unit) { onDispose { stopAudio() } }
    val state by model.state.collectAsState()
    val run = state.run
    val quizScroll = rememberScrollState()
    val answered = run?.questions?.getOrNull(run.cursor)?.signId?.let { it in run.attempts } == true
    LaunchedEffect(run?.id, run?.cursor, answered) {
        withFrameNanos { }
        if (answered && run?.finished == false) quizScroll.animateScrollTo(quizScroll.maxValue)
        else quizScroll.scrollTo(0)
    }
    val japanese = LocalSpotJapanese.current
    var mode by remember { mutableStateOf(QuizMode.MULTIPLE_CHOICE) }
    var choosingMode by remember { mutableStateOf(false) }
    var selected by remember(run?.id, run?.cursor) { mutableStateOf<String?>(null) }
    var dropBounds by remember { mutableStateOf(Rect.Zero) }
    var audioError by remember { mutableStateOf(false) }
    val cards = remember(catalog) { catalog.cards() }
    fun displayAnswer(value: String): String {
        if (run?.mode == QuizMode.MATCH) return value
        val card = cards.firstOrNull { value == it.englishMeaning || value == it.japaneseMeaning }
        return card?.let { if (japanese) it.japaneseMeaning else it.englishMeaning } ?: value
    }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(quizScroll).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(ui("Quiz", "クイズ"), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (run == null || choosingMode) {
            Text(ui("Choose your challenge", "挑戦するクイズを選ぼう"), style = MaterialTheme.typography.titleLarge)
            FilterChip(mode == QuizMode.MULTIPLE_CHOICE, { mode = QuizMode.MULTIPLE_CHOICE }, label = { Text(ui("Photo quiz", "写真クイズ")) })
            FilterChip(mode == QuizMode.MATCH, { mode = QuizMode.MATCH }, label = { Text(ui("Match signs", "説明と看板をマッチ")) })
            if (run != null && !run.finished) {
                Text(ui("Starting a new quiz replaces your current quiz.", "新しいクイズを始めると、途中のクイズはリセットされます。"))
            }
            Button(onClick = {
                model.start(mode, japanese)
                choosingMode = false
            }, enabled = !state.busy) { Text(ui("Start quiz", "クイズを始める")) }
            if (run != null) TextButton(onClick = { choosingMode = false }) {
                Text(ui("Back to current quiz", "今のクイズに戻る"))
            }
        } else if (run.finished) {
            val result = run.result()
            Text(ui("Quiz results", "クイズの結果"), style = MaterialTheme.typography.titleLarge)
            Text("${result.correct} / ${result.total}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
            run.originalResult?.let { Text(ui("Original score: ${it.correct} / ${it.total}", "最初の結果：${it.correct} / ${it.total}")) }
            result.incorrectSignIds.mapNotNull(catalog::cardFor).forEach { card ->
                Text("${card.sign.targetTextKo} · ${if (japanese) card.japaneseMeaning else card.englishMeaning}")
            }
            if (result.incorrectSignIds.isNotEmpty()) Button(onClick = model::retry, enabled = !state.busy) {
                Text(ui("Retry missed questions", "間違えた問題に再挑戦"))
            }
            Button(onClick = { model.start(run.mode, japanese) }, enabled = !state.busy) { Text(ui("Play again", "もう一度")) }
            TextButton(onClick = { choosingMode = true }) { Text(ui("Quiz modes", "クイズを選ぶ")) }
        } else {
            val question = run.questions[run.cursor]
            val card = checkNotNull(catalog.cardFor(question.signId))
            val attempt = run.attempts[question.signId]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("${run.cursor + 1} / ${run.questions.size}", color = Color(0xFF7E8CA4))
                TextButton(onClick = { choosingMode = true }, enabled = !state.busy) {
                    Text(ui("Quiz modes", "クイズを選ぶ"))
                }
            }
            LinearProgressIndicator(progress = { run.cursor.toFloat() / run.questions.size }, modifier = Modifier.fillMaxWidth(), trackColor = Color(0xFFEDF3FF))
            Text(if (run.mode == QuizMode.MATCH) {
                if (japanese) card.japaneseContext else card.englishContext
            } else ui("What does the outlined word mean?", "赤い枠の言葉はどんな意味？"),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (run.mode == QuizMode.MULTIPLE_CHOICE) {
                SignPhoto(photos, question.signId, modifier = Modifier.fillMaxWidth().height(200.dp))
                OutlinedButton(onClick = { audioError = !speak(card.sign.targetTextKo) }, enabled = !state.busy) {
                    Text(ui("Listen", "発音を聞く"))
                }
            } else {
                OutlinedButton(onClick = { selected?.let(model::answer) }, enabled = attempt == null && selected != null && !state.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp).onGloballyPositioned { dropBounds = it.boundsInRoot() }) {
                    Text(selected ?: ui("Drop the Korean sign here", "韓国語のカードをここへ"))
                }
            }
            question.choices.forEach { answer ->
                val removed = answer in QuizRules.eliminated(run)
                var tileOrigin by remember(question.signId, answer) { mutableStateOf(Offset.Zero) }
                var dragPoint by remember(question.signId, answer) { mutableStateOf(Offset.Zero) }
                OutlinedButton(onClick = { if (run.mode == QuizMode.MATCH) selected = answer else model.answer(answer) },
                    enabled = !state.busy && attempt == null && !removed,
                    modifier = Modifier.fillMaxWidth().onGloballyPositioned { tileOrigin = it.boundsInRoot().topLeft }
                        .pointerInput(run.id, run.cursor, run.mode, attempt, state.busy, run.hintLevel) {
                            if (run.mode == QuizMode.MATCH && attempt == null && !removed && !state.busy) {
                                detectDragGestures(onDragStart = { dragPoint = tileOrigin + it }, onDrag = { change, offset ->
                                    change.consume(); dragPoint += offset
                                }, onDragEnd = {
                                    if (dropBounds != Rect.Zero && dropBounds.contains(dragPoint)) model.answer(answer)
                                })
                            }
                        }, shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected == answer) Color(0xFFEDF3FF) else Color.White)) {
                    Text(displayAnswer(answer), fontWeight = FontWeight.Bold, modifier = Modifier.padding(7.dp))
                }
            }
            if (attempt == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = model::hint, enabled = !state.busy && run.hintLevel < 2) { Text(ui("Hint", "ヒント")) }
                    TextButton(onClick = { model.answer(null) }, enabled = !state.busy) { Text(ui("I don’t know", "わからない")) }
                }
                if (run.hintLevel > 0) Text(if (japanese) card.japaneseHint else card.englishHint)
                if (run.hintLevel == 2) Text(ui("Some wrong choices have been removed.", "間違いの選択肢を減らしました。"))
            } else {
                Surface(shape = RoundedCornerShape(16.dp), color = if (attempt.correct) Color(0xFFE7F8EE) else Color(0xFFFFEDF0)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (attempt.correct) ui("Awesome!", "正解！") else ui("Saved for retry", "あとでもう一度"), fontWeight = FontWeight.Bold)
                        Text("${card.sign.targetTextKo} · ${if (japanese) card.japaneseMeaning else card.englishMeaning}")
                    }
                }
                Button(onClick = model::next, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(ui("Continue →", "次へ →")) }
            }
            if (audioError) Text(ui("Could not play audio. Please try again.", "音声を再生できませんでした。もう一度お試しください。"), color = MaterialTheme.colorScheme.error)
        }
    }
}
