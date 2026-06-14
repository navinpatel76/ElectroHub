package com.navin.electrohub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.electrohub.navigation.AppNavGraph
import com.navin.electrohub.presentation.splash.SplashScreen
import com.navin.electrohub.presentation.splash.SplashViewModel
import com.navin.electrohub.ui.theme.ElectroHubTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val deepLinkProductId = extractProductDeepLink(intent)

        setContent {
            ElectroHubTheme {
                val splashViewModel: SplashViewModel = hiltViewModel()
                val navigateToMain by splashViewModel.navigateToMain.collectAsStateWithLifecycle()

                if (navigateToMain) {
                    AppNavGraph(
                        deepLinkProductId = deepLinkProductId,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    SplashScreen(
                        viewModel = splashViewModel,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun extractProductDeepLink(intent: Intent?): String? {
        val uri: Uri = intent?.data ?: return null
        if (uri.scheme != "electrohub" || uri.host != "product") return null
        return uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
    }
}
