package com.mikrotik.controller.data.repository

import android.util.Log
import com.mikrotik.controller.BuildConfig
import com.mikrotik.controller.data.api.MikroTikApiService
import com.mikrotik.controller.data.api.RetrofitClient
import com.mikrotik.controller.data.model.ScriptRequest
import org.apache.commons.lang3.StringUtils

/**
 * Репозиторий для работы с MikroTik API
 */
class MikroTikRepository(
    private val apiService: MikroTikApiService
) {
    private var lastSuccessfulUrl: String = ""

    /**
     * Получить состояние правила TV
     * @return true если TV включен, false если отключен
     */
    suspend fun getTvState(): Boolean {
        val rule = apiService.getTvRule()
        return !isDisabled(rule.disabled)
    }

    /**
     * Получить состояние правила block_everything
     * @return true если block_everything включен, false если отключен
     */
    suspend fun getBlockEverythingState(): Boolean {
        val rule = apiService.getBlockEverythingRule()
        return !isDisabled(rule.disabled)
    }

    /**
     * Включить TV
     */
    suspend fun enableTv() {
        runScript("on_tv")
    }

    /**
     * Отключить TV
     */
    suspend fun disableTv() {
        runScript("off_tv")
    }

    /**
     * Отключить block_everything на указанное время
     * @param duration время отключения (on_for_min_15, on_for_min_30, on_for_min_60, on_for_min_90, on_till_tomorrow)
     */
    suspend fun disableBlockEverything(duration: String) {
        runScript(duration)
    }

    /**
     * Включить block_everything
     */
    suspend fun blockEverything() {
        runScript("block_back")
    }

    /**
     * Получить статус подключения
     */
    suspend fun getConnectionStatus(): ConnectionStatus {
        return try {
            tryConnect(BuildConfig.MIKROTIK_BASE_URL_LOCAL)
        } catch (e: Exception) {
            Log.d(TAG, "Local connection failed, trying remote")
            try {
                tryConnect(BuildConfig.MIKROTIK_BASE_URL_REMOTE)
            } catch (e: Exception) {
                Log.e(TAG, "Both connections failed", e)
                ConnectionStatus(
                    status = "Ошибка подключения",
                    isConnected = false
                )
            }
        }
    }

    /**
     * Попытка подключиться к URL
     */
    private suspend fun tryConnect(baseUrl: String): ConnectionStatus {
        val testService = RetrofitClient.create(
            baseUrl,
            BuildConfig.MIKROTIK_USERNAME,
            BuildConfig.MIKROTIK_PASSWORD
        )
        testService.getTvRule()
        lastSuccessfulUrl = baseUrl
        return ConnectionStatus(
            status = "Подключено: $baseUrl",
            isConnected = true
        )
    }

    /**
     * Выполнить скрипт
     */
    private suspend fun runScript(scriptId: String) {
        apiService.runScript(ScriptRequest(id = scriptId))
    }

    /**
     * Проверить, отключено ли правило
     */
    private fun isDisabled(disabled: String?): Boolean {
        return StringUtils.isNotBlank(disabled) && disabled!!.equals("true", ignoreCase = true)
    }

    data class ConnectionStatus(
        val status: String,
        val isConnected: Boolean
    )

    companion object {
        private const val TAG = "MikroTikRepository"
    }
}
