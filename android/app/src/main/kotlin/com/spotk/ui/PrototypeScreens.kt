package com.spotk.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.application.LearningStats
import com.barabara.core.model.*
import com.spotk.R
import com.spotk.platform.SignPhotoCatalog

val LocalSpotJapanese = staticCompositionLocalOf { false }
private val Blue = Color(0xFF0856FF)
private val Navy = Color(0xFF0C1931)
private val Muted = Color(0xFF8590A4)
private val Soft = Color(0xFFEDF3FF)

@Composable fun ui(en: String, ja: String) = if (LocalSpotJapanese.current) ja else en

@Composable
fun SpotBrand(onHistory: () -> Unit, onProfile: (() -> Unit)? = null, streak: Int? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.spotk_brand), contentDescription = null,
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)))
        Spacer(Modifier.width(9.dp))
        Text("K-Spot", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Navy, letterSpacing = (-1).sp)
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onHistory, colors = ButtonDefaults.textButtonColors(containerColor = Soft)) {
            Text(if (streak == null) "▥" else "🔥 $streak", color = Navy)
        }
        if (onProfile != null) { Spacer(Modifier.width(7.dp)); IconButton(onClick = onProfile) { Text("◎", fontSize = 26.sp, color = Navy) } }
    }
}

@Composable
private fun Metric(value: String, caption: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(value, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(caption, fontSize = 11.sp, color = Muted)
    }
}

@Composable
private fun LessonHero(card: SignCardContent, photos: SignPhotoCatalog, height: androidx.compose.ui.unit.Dp,
    onStart: () -> Unit, home: Boolean = false) {
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(22.dp)).background(Navy).clickable(onClick = onStart)) {
        // An inert photograph leaves the card's single start action unambiguous.
        SignPhoto(photos, card.sign.id, showTargetOutline = false, expandable = false,
            modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE60A172C)))))
        if (!home) Surface(Modifier.padding(14.dp), shape = CircleShape, color = Color(0x99233243)) {
            Text("◷ 3 min", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(9.dp))
        }
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp).fillMaxWidth(.72f)) {
            Text(ui("DAILY SIGN", "今日の看板"), color = Color(0xFFD5DBE6), fontSize = 10.sp)
            if (!home) Text(card.sign.targetTextKo, fontSize = 37.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Text(if (LocalSpotJapanese.current) card.japaneseMeaning else card.englishMeaning,
                fontSize = if (home) 30.sp else 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Surface(Modifier.align(Alignment.BottomEnd).padding(17.dp).size(52.dp), shape = CircleShape,
            color = if (home) Color.White else Blue) {
            Box(contentAlignment = Alignment.Center) { Text("→", fontSize = 30.sp, color = if (home) Navy else Color.White) }
        }
    }
}

@Composable
fun PrototypeHome(catalog: SignCatalogPort, photos: SignPhotoCatalog, profile: LearnerProfile?,
    stats: LearningStats, streak: Int, count: Int, onLesson: () -> Unit, onScan: () -> Unit,
    onCollection: () -> Unit, onProfile: () -> Unit, onHistory: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        SpotBrand(onHistory, onProfile, streak)
        Column {
            Text(ui("HELLO, ", "こんにちは、") + (profile?.nickname ?: "Explorer"), color = Muted, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Text(ui("Ready to learn", "韓国の看板、"), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Navy, letterSpacing = (-1.5).sp)
            Text(ui("a new sign?", "ひとつ覚えてみよう。"), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Blue, letterSpacing = (-1.5).sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Metric("${stats.learnedCount} / ${catalog.cards().size}", ui("Learned", "学んだ看板"))
            Metric(streak.toString(), ui("Day streak", "連続学習"))
            Metric(count.toString(), ui("In collection", "集めた看板"))
        }
        catalog.cardFor(SignId("gimbap"))?.let { LessonHero(it, photos, 270.dp, onLesson, home = true) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile(ui("Scan", "スキャン"), "▣", onScan, Modifier.weight(1f))
            ActionTile(ui("Collection", "コレクション"), "▦", onCollection, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun ActionTile(label: String, mark: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp).heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Soft) { Text(mark, fontSize = 22.sp, color = Blue, modifier = Modifier.padding(10.dp)) }
            Spacer(Modifier.width(10.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f), color = Navy)
            Text("›", color = Muted)
        }
    }
}

@Composable
fun PrototypeLearn(catalog: SignCatalogPort, photos: SignPhotoCatalog, active: Boolean, onStart: (SignCategory?) -> Unit,
    onResume: () -> Unit, onSaved: () -> Unit, onQuiz: () -> Unit, onHistory: () -> Unit,
    onWord: (SignId) -> Unit) {
    var category by rememberSaveable { mutableStateOf<SignCategory?>(null) }
    var search by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val japanese = LocalSpotJapanese.current
    val cards = remember(category, catalog) { catalog.cards().filter { category == null || it.sign.category == category } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SpotBrand(onHistory) }
            IconButton(onClick = { search = !search }) { Text("⌕", fontSize = 30.sp, color = Navy) }
        }
        Text(ui("Learn", "学ぶ"), fontSize = 43.sp, fontWeight = FontWeight.ExtraBold, color = Navy, letterSpacing = (-2).sp)
        if (search) {
            OutlinedTextField(query, onValueChange = { query = it }, singleLine = true,
                label = { Text(ui("Search signs", "看板を探す")) }, modifier = Modifier.fillMaxWidth())
            val found = if (query.isBlank()) emptyList() else catalog.cards().filter {
                listOf(it.sign.targetTextKo, if (japanese) it.japaneseMeaning else it.englishMeaning)
                    .any { value -> value.contains(query.trim(), ignoreCase = true) }
            }.take(12)
            found.forEach { card -> TextButton(onClick = { onWord(card.sign.id) }) {
                Text("${card.sign.targetTextKo}  ${if (japanese) card.japaneseMeaning else card.englishMeaning}")
            } }
            if (query.isNotBlank() && found.isEmpty()) Text(ui("No matching signs", "当てはまる看板がありません"), color = Muted)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(category == null, { category = null }, label = { Text(ui("All", "すべて")) })
            SignCategory.entries.forEach { item -> FilterChip(category == item, { category = item },
                label = { Text(categoryName(item, japanese)) }) }
        }
        cards.firstOrNull()?.let { LessonHero(it, photos, 280.dp, { if (active) onResume() else onStart(category) }) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { onStart(category) }, modifier = Modifier.weight(1.2f), shape = RoundedCornerShape(13.dp)) {
                Text(ui("Start lesson →", "学習を始める →"), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
            }
            OutlinedButton(onClick = onResume, enabled = active, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) {
                Text(ui("Continue →", "続きから →"), modifier = Modifier.padding(vertical = 6.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile(ui("Saved", "保存した単語"), "▱", onSaved, Modifier.weight(1f))
            ActionTile(ui("Quiz", "クイズ"), "♜", onQuiz, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

fun categoryName(category: SignCategory, japanese: Boolean) = when (category) {
    SignCategory.FOOD_AND_CAFES -> if (japanese) "食事・カフェ" else "Food & cafés"
    SignCategory.SHOPPING -> if (japanese) "買い物" else "Shopping"
    SignCategory.GETTING_AROUND -> if (japanese) "交通・移動" else "Getting around"
    SignCategory.SERVICES -> if (japanese) "生活サービス" else "Services"
    SignCategory.FACILITIES -> if (japanese) "施設" else "Facilities"
    SignCategory.OPENING_AND_NOTICES -> if (japanese) "営業・お知らせ" else "Opening & notices"
}

@Composable
fun PrototypeProfile(profile: LearnerProfile?, stats: LearningStats, streak: Int, count: Int, total: Int,
    onEdit: () -> Unit, onSaved: () -> Unit, onFavorites: () -> Unit, onHistory: () -> Unit,
    onSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SpotBrand(onHistory, onSettings)
        Text(ui("Profile", "マイページ"), fontSize = 43.sp, fontWeight = FontWeight.ExtraBold, color = Navy, letterSpacing = (-2).sp)
        OutlinedCard(onClick = onEdit, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(60.dp), shape = CircleShape, color = Soft) {
                    profile?.avatarUri?.let { LocalPhoto(it, Modifier.fillMaxSize()) }
                        ?: Box(contentAlignment = Alignment.Center) { Text("◎", color = Blue, fontSize = 32.sp) }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile?.nickname ?: "Explorer", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(ui("Edit profile", "プロフィール編集"), color = Blue, fontSize = 12.sp)
                }
                Text("›", color = Muted, fontSize = 25.sp)
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF5F8FF)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Metric("${stats.learnedCount}/$total", ui("Learned", "学んだ看板"))
                Metric(streak.toString(), ui("Day streak", "連続学習"))
                Metric(count.toString(), ui("In collection", "集めた看板"))
            }
        }
        ActionTile(ui("Saved words", "保存した単語"), "▱", onSaved, Modifier.fillMaxWidth())
        Button(onClick = onSaved, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
            Text(ui("Review saved words →", "保存した単語を復習 →"), fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile(ui("Favorites", "お気に入り"), "☆", onFavorites, Modifier.weight(1f))
            ActionTile(ui("History", "学習履歴"), "▥", onHistory, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }
}
