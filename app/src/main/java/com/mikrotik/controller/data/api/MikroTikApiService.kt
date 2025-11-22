package com.mikrotik.controller.data.api

import com.mikrotik.controller.data.model.FirewallRule
import com.mikrotik.controller.data.model.ScriptRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * REST API сервис для взаимодействия с MikroTik
 */
interface MikroTikApiService {

    /**
     * Получить состояние правила TV (*381)
     */
    @GET("rest/ip/firewall/filter/*381")
    suspend fun getTvRule(): FirewallRule

    /**
     * Получить состояние правила block_everything (*378)
     */
    @GET("rest/ip/firewall/filter/*378")
    suspend fun getBlockEverythingRule(): FirewallRule

    /**
     * Выполнить скрипт на MikroTik
     */
    @POST("rest/system/script/run")
    suspend fun runScript(@Body request: ScriptRequest): Map<String, Any>
}
