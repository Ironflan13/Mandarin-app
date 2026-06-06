package com.mandarin.app.ui.review

import com.mandarin.app.data.repository.ReviewableItem

data class ReviewUiState(
    val currentItem: ReviewableItem? = null,
    val queueSize: Int = 0,
    val isAnswerShown: Boolean = false,
    val isSessionComplete: Boolean = false,
    val isLoading: Boolean = true,
)
