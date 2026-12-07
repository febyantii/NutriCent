package com.nutricent.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.nutricent.app.data.remote.SupabaseClientProvider
import com.nutricent.app.navigation.AppNavHost
import com.nutricent.app.ui.theme.NutriCentTheme
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NutriCentTheme {
                AppNavHost()
            }
        }

        // Handle callback when Android creates the Activity from the OAuth redirect.
        handleAuthDeeplink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        // launchMode=singleTop delivers the OAuth redirect to this existing Activity.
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

        // Never log the full URI: OAuth callback URLs may contain tokens.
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
