package com.mandarin.app.ui.home

data class HomeUiState(
    val dueCount: Int = 0,
    val newCount: Int = 0,
    val nextDueMs: Long? = null,
    val isLoading: Boolean = true,
) {
    val hasWork: Boolean get() = dueCount > 0 || newCount > 0

    val buttonLabel: String get() = when {
        dueCount > 0 && newCount > 0 -> "Review & Learn"
        dueCount > 0                 -> "Start Review"
        newCount > 0                 -> "Start Learning"
        else                         -> "Nothing due"
    }
}
