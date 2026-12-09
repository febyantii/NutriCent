package com.nutricent.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.local.entities.NotificationEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DatabaseModule.provideNotificationRepository(application)
    private val authRepository = AuthRepository()
    private val _notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    val notifications: StateFlow<List<NotificationEntity>> = _notifications.asStateFlow()
    private var observeJob: Job? = null
    private var activeUserId: String? = null

    fun startObserving() {
        val userId = authRepository.currentUserId() ?: return
        if (activeUserId == userId && observeJob?.isActive == true) return
        activeUserId = userId
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observe(userId).collect { _notifications.value = it }
        }
    }

    fun markRead(id: String) {
        val userId = activeUserId ?: authRepository.currentUserId() ?: return
        viewModelScope.launch { repository.markRead(id, userId) }
    }

    fun markAllRead() {
        val userId = activeUserId ?: authRepository.currentUserId() ?: return
        viewModelScope.launch { repository.markAllRead(userId) }
    }

    fun delete(id: String) {
        val userId = activeUserId ?: authRepository.currentUserId() ?: return
        viewModelScope.launch { repository.delete(id, userId) }
    }
}
