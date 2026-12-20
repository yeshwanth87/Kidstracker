package com.kudoz.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudoz.app.data.local.ThemeMode
import com.kudoz.app.ui.KudozApp
import com.kudoz.app.ui.theme.KudozTheme
import com.kudoz.app.ui.viewmodel.KudozViewModel
import com.kudoz.app.widget.KudozWidgetProvider

class MainActivity : ComponentActivity() {
    private var quickAddStarsRequest by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        quickAddStarsRequest = intent?.getBooleanExtra(KudozWidgetProvider.EXTRA_QUICK_ADD_STARS, false) == true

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
            val darkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { darkTheme }
                )
                onDispose {}
            }

            KudozTheme(themeMode = uiState.themeMode, darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KudozApp(
                        viewModel = viewModel,
                        initialQuickAddStars = quickAddStarsRequest,
                        onQuickAddHandled = { quickAddStarsRequest = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(KudozWidgetProvider.EXTRA_QUICK_ADD_STARS, false)) {
            quickAddStarsRequest = true
        }
    }
}
