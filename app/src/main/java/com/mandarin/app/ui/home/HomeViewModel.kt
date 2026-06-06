package com.mandarin.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mandarin.app.data.db.AppDatabase
import com.mandarin.app.data.seed.DatabaseSeeder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(db)
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val nowMs = System.currentTimeMillis()
            val userId = DatabaseSeeder.DEFAULT_USER_ID
            val dao = db.reviewStateDao()
            _uiState.value = HomeUiState(
                dueCount  = dao.getDueCount(userId, nowMs),
                newCount  = dao.getNewCount(userId),
                nextDueMs = dao.getNextDueMs(userId, nowMs),
                isLoading = false,
            )
        }
    }
}
