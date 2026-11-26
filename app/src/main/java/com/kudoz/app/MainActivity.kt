package com.kudoz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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
            KudozTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: KudozViewModel = viewModel(
                        factory = KudozViewModel.Factory(
                            repository = app.repository,
                            pinPreferences = app.pinPreferences,
                            cloudSyncManager = app.cloudSyncManager
                        )
                    )
                    KudozApp(viewModel = viewModel)
                }
            }
        }
    }
}
