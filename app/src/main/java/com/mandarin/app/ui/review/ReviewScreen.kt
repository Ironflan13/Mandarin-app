package com.mandarin.app.ui.review

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mandarin.app.data.entity.PartOfSpeech
import com.mandarin.app.data.repository.ReviewableItem
import com.mandarin.app.ui.theme.NotoSerifSC
import com.mandarin.fsrs.Rating

@Composable
fun ReviewScreen(onComplete: () -> Unit = {}, vm: ReviewViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when {
            state.isLoading -> LoadingScreen()
            state.isSessionComplete -> CompleteScreen(onDone = onComplete)
            else -> state.currentItem?.let { item ->
                CardScreen(
                    item = item,
                    remaining = state.queueSize,
                    isAnswerShown = state.isAnswerShown,
                    onReveal = vm::revealAnswer,
                    onRate = vm::rate,
                    onReplay = vm::replay,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Card screen
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CardScreen(
    item: ReviewableItem,
    remaining: Int,
    isAnswerShown: Boolean,
    onReveal: () -> Unit,
    onRate: (Rating) -> Unit,
    onReplay: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        // Top bar: type chip + remaining count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TypeChip(item)
            Text(
                text = "$remaining left",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Question content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(enabled = !isAnswerShown, onClick = onReveal),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HanziDisplay(item)

                TextButton(
                    onClick = onReplay,
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    Text(
                        text = "▶  Play",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    )
                }

                AnimatedVisibility(
                    visible = isAnswerShown,
                    enter = fadeIn() + slideInVertically { it / 2 },
                ) {
                    AnswerContent(item)
                }

                if (!isAnswerShown) {
                    Spacer(Modifier.height(32.dp))
                    Text(
                        text = "Tap to reveal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    )
                }
            }
        }

        // Rating buttons — only visible after reveal
        AnimatedVisibility(visible = isAnswerShown) {
            RatingRow(onRate = onRate, modifier = Modifier.padding(bottom = 32.dp))
        }
    }
}

@Composable
private fun HanziDisplay(item: ReviewableItem) {
    val glyph = when (item) {
        is ReviewableItem.Component -> item.content.glyph
        is ReviewableItem.Character -> item.content.glyph
        is ReviewableItem.Word      -> item.content.hanzi
        is ReviewableItem.Sentence  -> item.content.hanzi
        is ReviewableItem.Grammar   -> item.content.pattern
    }
    Text(
        text = glyph,
        fontFamily = NotoSerifSC,
        fontSize = if (item is ReviewableItem.Sentence || item is ReviewableItem.Grammar) 28.sp else 96.sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Center,
        lineHeight = if (item is ReviewableItem.Sentence || item is ReviewableItem.Grammar) 38.sp else 100.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
    )
}

@Composable
private fun AnswerContent(item: ReviewableItem) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 8.dp),
    ) {
        when (item) {
            is ReviewableItem.Component -> {
                item.content.pinyin?.let { PinyinText(it) }
                MeaningText(item.content.meaning)
                item.content.mnemonic?.let { MnemonicText(it) }
            }
            is ReviewableItem.Character -> {
                PinyinText(item.content.pinyin)
                MeaningText(item.content.meaning)
                item.content.mnemonic?.let { MnemonicText(it) }
            }
            is ReviewableItem.Word -> {
                // Show spoken pinyin if it differs from citation (tone sandhi)
                val pinyin = item.content.spokenPinyin ?: item.content.pinyin
                val hasSandhi = item.content.spokenPinyin != null
                PinyinText(pinyin)
                if (hasSandhi) {
                    Text(
                        text = "citation: ${item.content.pinyin}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Text(
                    text = item.content.partOfSpeech.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp),
                )
                MeaningText(item.content.meaning)
            }
            is ReviewableItem.Sentence -> {
                val pinyin = item.content.spokenPinyin ?: item.content.pinyin
                PinyinText(pinyin, fontSize = 16.sp)
                if (item.content.spokenPinyin != null) {
                    Text(
                        text = "citation: ${item.content.pinyin}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                MeaningText(item.content.translation)
            }
            is ReviewableItem.Grammar -> {
                MeaningText(item.content.explanation, textAlign = TextAlign.Start)
            }
        }
    }
}

@Composable
private fun RatingRow(onRate: (Rating) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RatingButton("Again", Color(0xFFD32F2F), Modifier.weight(1f)) { onRate(Rating.AGAIN) }
        RatingButton("Hard",  Color(0xFFF57C00), Modifier.weight(1f)) { onRate(Rating.HARD) }
        RatingButton("Good",  Color(0xFF2E7D32), Modifier.weight(1f)) { onRate(Rating.GOOD) }
        RatingButton("Easy",  Color(0xFF1565C0), Modifier.weight(1f)) { onRate(Rating.EASY) }
    }
}

@Composable
private fun RatingButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Supporting composables
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TypeChip(item: ReviewableItem) {
    val (label, color) = when (item) {
        is ReviewableItem.Component -> "radical"   to Color(0xFF6D4C41)
        is ReviewableItem.Character -> "character" to Color(0xFF00695C)
        is ReviewableItem.Word      -> "word"      to Color(0xFF1565C0)
        is ReviewableItem.Sentence  -> "sentence"  to Color(0xFF6A1B9A)
        is ReviewableItem.Grammar   -> "grammar"   to Color(0xFFC62828)
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun PinyinText(pinyin: String, fontSize: androidx.compose.ui.unit.TextUnit = 22.sp) {
    Text(
        text = pinyin,
        fontSize = fontSize,
        color = toneColor(pinyin),
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun MeaningText(
    meaning: String,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = meaning,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = textAlign,
        modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp),
    )
}

@Composable
private fun MnemonicText(mnemonic: String) {
    Text(
        text = mnemonic,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading / complete screens
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun CompleteScreen(onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("学完了！", fontFamily = NotoSerifSC, fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Session complete. Come back when your reviews are due.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onDone) { Text("Done") }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tone colour helper
// ─────────────────────────────────────────────────────────────────────────────

private fun toneColor(pinyin: String): Color {
    for (c in pinyin) {
        return when (c) {
            'ā', 'ē', 'ī', 'ō', 'ū', 'ǖ' -> Color(0xFFD32F2F) // tone 1 — red
            'á', 'é', 'í', 'ó', 'ú', 'ǘ' -> Color(0xFFF57C00) // tone 2 — orange
            'ǎ', 'ě', 'ǐ', 'ǒ', 'ǔ', 'ǚ' -> Color(0xFF2E7D32) // tone 3 — green
            'à', 'è', 'ì', 'ò', 'ù', 'ǜ' -> Color(0xFF1565C0) // tone 4 — blue
            else -> continue
        }
    }
    return Color(0xFF757575) // neutral — grey
}

private val PartOfSpeech.label: String get() = when (this) {
    PartOfSpeech.NOUN        -> "noun"
    PartOfSpeech.VERB        -> "verb"
    PartOfSpeech.ADJECTIVE   -> "adjective"
    PartOfSpeech.ADVERB      -> "adverb"
    PartOfSpeech.CLASSIFIER  -> "classifier"
    PartOfSpeech.CONJUNCTION -> "conjunction"
    PartOfSpeech.PARTICLE    -> "particle"
    PartOfSpeech.PRONOUN     -> "pronoun"
    PartOfSpeech.PREPOSITION -> "preposition"
    PartOfSpeech.INTERJECTION -> "interjection"
    PartOfSpeech.OTHER       -> ""
}
