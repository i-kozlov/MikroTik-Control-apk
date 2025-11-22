package com.mikrotik.controller.data.api

import android.util.Base64
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Интерцептор для добавления Basic Auth в заголовки запроса
 */
class BasicAuthInterceptor(
    private val username: String,
    private val password: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val credentials = "$username:$password"
        val encodedCredentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

        val originalRequest = chain.request()
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Basic $encodedCredentials")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
