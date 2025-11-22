package com.mikrotik.controller.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikrotik.controller.data.repository.MikroTikRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel для главного экрана приложения
 */
class MainViewModel(
    private val repository: MikroTikRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        refreshStates()
        startAutoRefresh()
    }

    fun refreshStates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val tvEnabled = repository.getTvState()
                val blockEverythingEnabled = repository.getBlockEverythingState()
                val connStatus = repository.getConnectionStatus()
                _uiState.update {
                    it.copy(
                        tvEnabled = tvEnabled,
                        blockEverythingEnabled = blockEverythingEnabled,
                        isLoading = false,
                        error = null,
                        connectionStatus = connStatus.status,
                        isConnected = connStatus.isConnected
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error refreshing states", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error",
                        connectionStatus = "Ошибка подключения",
                        isConnected = false
                    )
                }
            }
        }
    }

    fun enableTv() {
        viewModelScope.launch {
            try {
                repository.enableTv()
                delay(500)
                refreshStates()
            } catch (e: Exception) {
                Log.e(TAG, "Error enabling TV", e)
                _uiState.update {
                    it.copy(error = "Failed to enable TV: ${e.message}")
                }
            }
        }
    }

    fun disableTv() {
        viewModelScope.launch {
            try {
                repository.disableTv()
                delay(500)
                refreshStates()
            } catch (e: Exception) {
                Log.e(TAG, "Error disabling TV", e)
                _uiState.update {
                    it.copy(error = "Failed to disable TV: ${e.message}")
                }
            }
        }
    }

    fun disableBlockEverything(duration: String) {
        viewModelScope.launch {
            try {
                repository.disableBlockEverything(duration)
                delay(500)
                refreshStates()
            } catch (e: Exception) {
                Log.e(TAG, "Error disabling block_everything", e)
                _uiState.update {
                    it.copy(error = "Failed to disable block_everything: ${e.message}")
                }
            }
        }
    }

    fun blockEverything() {
        viewModelScope.launch {
            try {
                repository.blockEverything()
                delay(500)
                refreshStates()
            } catch (e: Exception) {
                Log.e(TAG, "Error blocking everything", e)
                _uiState.update {
                    it.copy(error = "Failed to block everything: ${e.message}")
                }
            }
        }
    }

    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(REFRESH_INTERVAL_MS)
                try {
                    val tvEnabled = repository.getTvState()
                    val blockEverythingEnabled = repository.getBlockEverythingState()
                    val connStatus = repository.getConnectionStatus()
                    _uiState.update {
                        it.copy(
                            tvEnabled = tvEnabled,
                            blockEverythingEnabled = blockEverythingEnabled,
                            error = null,
                            connectionStatus = connStatus.status,
                            isConnected = connStatus.isConnected
                        )
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in auto-refresh", e)
                    _uiState.update {
                        it.copy(
                            connectionStatus = "Ошибка подключения",
                            isConnected = false
                        )
                    }
                }
            }
        }
    }

    data class UiState(
        val tvEnabled: Boolean = false,
        val blockEverythingEnabled: Boolean = false,
        val isLoading: Boolean = true,
        val error: String? = null,
        val connectionStatus: String? = null,
        val isConnected: Boolean = false
    )

    companion object {
        private const val TAG = "MainViewModel"
        private const val REFRESH_INTERVAL_MS = 15_000L
    }
}
