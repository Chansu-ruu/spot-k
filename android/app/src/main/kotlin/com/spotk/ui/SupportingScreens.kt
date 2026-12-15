package com.spotk.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barabara.core.application.LearningStats
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.model.*
import com.spotk.platform.SignPhotoCatalog

@Composable
fun WordDetailScreen(card: SignCardContent, photos: SignPhotoCatalog, speak: (String) -> Boolean, back: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = back) { Text(ui("← Back", "← 戻る")) }
        SignPhoto(photos, card.sign.id)
        Text(card.sign.targetTextKo, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Text(card.pronunciation, color = MaterialTheme.colorScheme.secondary)
        Text(if (LocalSpotJapanese.current) card.japaneseMeaning else card.englishMeaning, style = MaterialTheme.typography.titleLarge)
        Button(onClick = { speak(card.sign.targetTextKo) }) { Text(ui("Listen", "発音を聞く")) }
    }
}

@Composable
fun SavedWordsScreen(catalog: SignCatalogPort, ids: Set<SignId>, photos: SignPhotoCatalog,
    speak: (String) -> Boolean, title: String, onPractice: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (title == "Favorites") ui("Favorites", "お気に入り") else ui("Saved words", "保存した単語"),
            style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        if (ids.isNotEmpty() && onPractice != null) Button(onClick = onPractice, modifier = Modifier.fillMaxWidth()) { Text(ui("Practice saved signs →", "保存した単語を復習 →")) }
        if (ids.isEmpty()) Text(ui("No saved words yet", "保存した単語はまだありません"))
        ids.mapNotNull(catalog::cardFor).forEach { card ->
            OutlinedCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(card.sign.targetTextKo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (LocalSpotJapanese.current) card.japaneseMeaning else card.englishMeaning)
                    Button(onClick = { speak(card.sign.targetTextKo) }) { Text(ui("Listen", "発音を聞く")) }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(stats: LearningStats, streak: Int, entries: List<com.barabara.core.application.StudyHistoryEntry>, quizzes: List<QuizRun>, catalog: SignCatalogPort) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(ui("Learning history", "学習履歴"), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Text(ui("${stats.learnedCount} signs explored", "${stats.learnedCount}個の看板を学習"), style = MaterialTheme.typography.headlineMedium)
        Text(ui("${stats.dueCount} ready to review", "復習する看板が${stats.dueCount}個"))
        Text(ui("$streak day streak", "${streak}日連続学習"))
        Text(ui("By category", "カテゴリー別"), style = MaterialTheme.typography.titleLarge)
        entries.groupBy { catalog.cardFor(it.signId)?.sign?.category }.filterKeys { it != null }.forEach { (category, items) ->
            category?.let { Text("${categoryName(it, LocalSpotJapanese.current)} · ${items.size}") }
        }
        Text(ui("Recent words", "最近学習した単語"), style = MaterialTheme.typography.titleLarge)
        entries.take(30).forEach { entry ->
            catalog.cardFor(entry.signId)?.let { card ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(card.sign.targetTextKo, fontWeight = FontWeight.Bold)
                        Text(if (LocalSpotJapanese.current) card.japaneseMeaning else card.englishMeaning)
                        Text(java.time.format.DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.SHORT)
                            .withLocale(if (LocalSpotJapanese.current) java.util.Locale.JAPAN else java.util.Locale.US)
                            .withZone(java.time.ZoneId.systemDefault()).format(entry.lastReviewedAt), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Text(ui("Quiz results", "クイズの結果"), style = MaterialTheme.typography.titleLarge)
        if (quizzes.isEmpty()) Text(ui("No quiz results yet", "クイズの結果はまだありません"))
        quizzes.forEach { quiz ->
            val score = quiz.result()
            Text("${if (quiz.originalRunId != null) ui("Retry", "再挑戦") else ui("Quiz", "クイズ")} · ${score.correct} / ${score.total}")
        }
    }
}

@Composable
fun SettingsScreen(profile: LearnerProfile?, slowAudio: Boolean, onAudioSpeedChange: (Boolean) -> Unit, resetting: Boolean, resetError: String?, onReset: () -> Unit, onLocale: (String) -> Unit) {
    var confirmingReset by remember { mutableStateOf(false) }
    if (confirmingReset) AlertDialog(onDismissRequest = { confirmingReset = false },
        title = { Text(ui("Reset learning?", "学習記録をリセットしますか？")) },
        text = { Text(ui("Learning and quiz records will be erased. Your collected photos, profile, language and favorites will stay.", "学習とクイズの記録を削除します。集めた看板・プロフィール・言語設定・お気に入りは残ります。")) },
        confirmButton = { TextButton(onClick = { confirmingReset = false; onReset() }) { Text(ui("Reset learning", "リセットする")) } },
        dismissButton = { TextButton(onClick = { confirmingReset = false }) { Text(ui("Cancel", "キャンセル")) } })
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(ui("Settings", "設定"), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Text(ui("Language", "表示言語"), style = MaterialTheme.typography.titleLarge)
        Text(ui("Pronunciation speed", "発音の速さ"), style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(slowAudio, { onAudioSpeedChange(true) }, label = { Text(ui("Slow", "ゆっくり")) })
            FilterChip(!slowAudio, { onAudioSpeedChange(false) }, label = { Text(ui("Normal", "ふつう")) })
        }
        resetError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { confirmingReset = true }, enabled = !resetting) { Text(ui("Reset learning", "学習記録をリセット")) }
        listOf("en" to "English", "ja" to "日本語").forEach { (id, name) ->
            FilterChip(profile?.interfaceLocale?.language == id, { onLocale(id) }, label = { Text(name) })
        }
    }
}
