package com.mandarin.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun HomeScreen(onStart: () -> Unit, vm: HomeViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh counts every time this screen becomes RESUMED (including on back-nav from Review).
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            vm.refresh()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // ── App title ──────────────────────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 72.dp),
            ) {
                Text(
                    text = "普通话",
                    fontFamily = com.mandarin.app.ui.theme.NotoSerifSC,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Mandarin",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                    letterSpacing = 3.sp,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 0.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
            )

            // ── Main stat display ──────────────────────────────────────────────
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                } else {
                    StatContent(state)
                }
            }

            // ── Start button ───────────────────────────────────────────────────
            Button(
                onClick = onStart,
                enabled = state.hasWork && !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                ),
            ) {
                Text(
                    text = state.buttonLabel,
                    style = MaterialTheme.typography.titleSmall,
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun StatContent(state: HomeUiState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when {
            state.dueCount > 0 -> {
                // Reviews due — highest priority
                Text(
                    text = state.dueCount.toString(),
                    fontSize = 80.sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFFD32F2F),
                    lineHeight = 84.sp,
                )
                Text(
                    text = if (state.dueCount == 1) "review due" else "reviews due",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
                if (state.newCount > 0) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "+ ${state.newCount} new to learn",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF00695C),
                    )
                }
            }

            state.newCount > 0 -> {
                // Nothing overdue, but new items available
                Text(
                    text = state.newCount.toString(),
                    fontSize = 80.sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFF00695C),
                    lineHeight = 84.sp,
                )
                Text(
                    text = if (state.newCount == 1) "new item to learn" else "new items to learn",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }

            else -> {
                // All caught up
                Text(
                    text = "✓",
                    fontSize = 72.sp,
                    color = Color(0xFF2E7D32),
                    lineHeight = 80.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "All caught up!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                state.nextDueMs?.let { nextMs ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Next review ${formatRelativeTime(nextMs)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center,
                    )
                } ?: Text(
                    text = "No reviews scheduled yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                )
            }
        }
    }
}

private fun formatRelativeTime(futureMs: Long): String {
    val diffMs = futureMs - System.currentTimeMillis()
    val minutes = (diffMs / 60_000).coerceAtLeast(0)
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 1   -> "in a moment"
        hours < 1     -> "in ${minutes}m"
        days < 1      -> "in ${hours}h ${minutes % 60}m"
        else          -> "in ${days}d"
    }
}
