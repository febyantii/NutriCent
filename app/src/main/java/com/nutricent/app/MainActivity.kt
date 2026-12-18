package com.nutricent.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.nutricent.app.data.remote.SupabaseClientProvider
import com.nutricent.app.navigation.AppNavHost
import com.nutricent.app.ui.screens.SplashScreen
import com.nutricent.app.ui.theme.NutriCentTheme
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NutriCentTheme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(
                        onFinished = { showSplash = false }
                    )
                } else {
                    AppNavHost()
                }
            }
        }

        handleAuthDeeplink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        handleAuthDeeplink(intent)
    }

    private fun handleAuthDeeplink(targetIntent: Intent?) {
        val callbackUri: Uri = targetIntent?.data ?: return

        if (
            callbackUri.scheme != "com.nutricent.app" ||
            callbackUri.host != "login-callback"
        ) {
            return
        }

        Log.d(TAG, "OAuth callback received; redirect scheme and host matched")

        lifecycleScope.launch {
            try {
                SupabaseClientProvider.client.handleDeeplinks(targetIntent)
                Log.d(TAG, "Supabase OAuth callback handled successfully")
            } catch (error: Exception) {
                Log.e(TAG, "Failed to handle Supabase OAuth callback", error)
            }
        }
    }

    private companion object {
        const val TAG = "NutriCentAuth"
    }
}