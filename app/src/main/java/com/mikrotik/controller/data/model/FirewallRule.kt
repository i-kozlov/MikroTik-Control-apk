package com.mikrotik.controller.data.model

import com.google.gson.annotations.SerializedName

/**
 * Представляет правило файервола MikroTik
 */
data class FirewallRule(
    @SerializedName(".id")
    val id: String,
    @SerializedName(".name")
    val name: String? = null,
    val disabled: String? = null,
    val comment: String? = null
)
