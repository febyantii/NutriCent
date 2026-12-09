
package com.nutricent.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.sync.ConnectivityObserver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class SyncStatusUiState(
    val isOnline: Boolean = true,
    val pendingCount: Int = 0,
    val isSyncing: Boolean = false,
    val hasFailed: Boolean = false
)

class SyncStatusViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()

    private val database =
        DatabaseModule.provideDatabaseForSyncStatus(application)

    private val connectivityObserver =
        ConnectivityObserver(application)

    private val userId = MutableStateFlow(
        authRepository.currentUserId()
    )

    val uiState: StateFlow<SyncStatusUiState> =
        userId.flatMapLatest { id ->

            if (id.isNullOrBlank()) {

                connectivityObserver.isOnline.combine(
                    flowOf(0)
                ) { online, _ ->
                    SyncStatusUiState(
                        isOnline = online
                    )
                }

            } else {

                val pendingFlow = combine(
                    database.foodLogDao()
                        .observePendingSyncCount(id),

                    database.weightLogDao()
                        .observePendingSyncCount(id),

                    database.userDao()
                        .observePendingSyncCount(id)

                ) { food, weight, profile ->

                    food + weight + profile
                }

                combine(
                    connectivityObserver.isOnline,
                    pendingFlow
                ) { online, pending ->

                    SyncStatusUiState(
                        isOnline = online,
                        pendingCount = pending,
                        isSyncing = false,
                        hasFailed = false
                    )
                }
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SyncStatusUiState()
        )
}
