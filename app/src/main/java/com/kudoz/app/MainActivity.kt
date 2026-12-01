package com.kudoz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudoz.app.ui.KudozApp
import com.kudoz.app.ui.theme.KudozTheme
import com.kudoz.app.ui.viewmodel.KudozViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as KudozApplication

        setContent {
            val viewModel: KudozViewModel = viewModel(
                factory = KudozViewModel.Factory(
                    repository = app.repository,
                    pinPreferences = app.pinPreferences,
                    appPreferences = app.appPreferences,
                    cloudSyncManager = app.cloudSyncManager
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            KudozTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KudozApp(viewModel = viewModel)
                }
            }
        }
    }
}
