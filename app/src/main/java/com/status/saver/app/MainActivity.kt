package com.status.saver.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.status.saver.app.navigation.StatusVaultNavHost
import com.status.saver.core.designsystem.StatusVaultTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition {
            !mainViewModel.appState.value.isReady
        }

        setContent {
            val appState by mainViewModel.appState.collectAsStateWithLifecycle()
            StatusVaultTheme(themeMode = appState.themeMode) {
                if (appState.isReady) {
                    StatusVaultNavHost(
                        startAtOnboarding = !appState.hasCompletedOnboarding
                    )
                }
            }
        }
    }
}
