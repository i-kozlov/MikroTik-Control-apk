package com.mikrotik.controller.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mikrotik.controller.BuildConfig
import com.mikrotik.controller.data.api.RetrofitClient
import com.mikrotik.controller.data.repository.MikroTikRepository
import com.mikrotik.controller.ui.screen.MainScreen
import com.mikrotik.controller.ui.theme.MikroTikControllerTheme
import com.mikrotik.controller.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val apiService = RetrofitClient.create(
            baseUrl = BuildConfig.MIKROTIK_BASE_URL_LOCAL,
            username = BuildConfig.MIKROTIK_USERNAME,
            password = BuildConfig.MIKROTIK_PASSWORD
        )
        val repository = MikroTikRepository(apiService)
        viewModel = MainViewModel(repository)

        setContent {
            MikroTikControllerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}
