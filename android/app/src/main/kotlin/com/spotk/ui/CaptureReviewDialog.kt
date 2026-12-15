package com.spotk.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.barabara.core.model.CapturedSignCategory

@Composable
fun CaptureReviewDialog(
    state: CaptureUiState,
    onText: (String) -> Unit,
    onCategory: (CapturedSignCategory) -> Unit,
    onSegment: (Int) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val draft = state.draft ?: return
    Dialog(onDismissRequest = { if (!state.saving) onCancel() }) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(ui("Check your sign", "看板の内容を確認"), style = MaterialTheme.typography.titleLarge)
                LocalPhoto(draft.imageUri, Modifier.fillMaxWidth().height(180.dp), draft.targetRegion)
                if (draft.segments.isNotEmpty()) {
                    Text(ui("Choose the text on your sign", "読み取りたい言葉を選んでください"), style = MaterialTheme.typography.labelLarge)
                    Column(Modifier.heightIn(max = 110.dp).verticalScroll(rememberScrollState())) {
                        draft.segments.forEachIndexed { index, segment ->
                            TextButton(onClick = { onSegment(index) }, enabled = !state.saving,
                                modifier = Modifier.fillMaxWidth()) { Text(segment.text) }
                        }
                    }
                }
                OutlinedTextField(draft.koreanText, onValueChange = onText, enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(), label = { Text(ui("Korean text", "韓国語の表記")) },
                    supportingText = { Text("${draft.koreanText.codePointCount(0, draft.koreanText.length)} / 100") },
                    isError = draft.koreanText.codePointCount(0, draft.koreanText.length) > 100)
                Text(ui("Category", "カテゴリー"), style = MaterialTheme.typography.labelLarge)
                CapturedSignCategory.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { category ->
                            FilterChip(selected = category == draft.category, enabled = !state.saving,
                                onClick = { onCategory(category) }, label = {
                                    Text(captureCategoryName(category, LocalSpotJapanese.current))
                                })
                        }
                    }
                }
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), enabled = !state.saving &&
                    draft.koreanText.isNotBlank() && draft.koreanText.codePointCount(0, draft.koreanText.length) <= 100) {
                    Text(if (state.saving) ui("Saving…", "保存中…") else ui("Add to collection", "コレクションに追加"))
                }
                TextButton(onClick = onCancel, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
                    Text(ui("Cancel", "キャンセル"))
                }
            }
        }
    }
}

fun captureCategoryName(category: CapturedSignCategory, japanese: Boolean): String = when(category) {
    CapturedSignCategory.CAFE -> if(japanese) "カフェ・パン" else "Cafés & bakeries"
    CapturedSignCategory.RESTAURANT -> if(japanese) "飲食店" else "Restaurant"
    CapturedSignCategory.PHARMACY -> if(japanese) "薬局・医療" else "Health"
    CapturedSignCategory.MART -> if(japanese) "コンビニ・店" else "Shops & marts"
    CapturedSignCategory.BEAUTY -> if(japanese) "美容" else "Beauty"
    CapturedSignCategory.ENTERTAINMENT -> if(japanese) "遊び" else "Play & fun"
    CapturedSignCategory.TRANSPORT -> if(japanese) "交通" else "Getting around"
    CapturedSignCategory.OTHER -> if(japanese) "その他" else "More signs"
}
