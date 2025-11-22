package com.mikrotik.controller.data.model

import com.google.gson.annotations.SerializedName

/**
 * Тело запроса для выполнения скрипта на MikroTik
 */
data class ScriptRequest(
    @SerializedName(".id")
    val id: String
)
