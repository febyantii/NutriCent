package com.nutricent.app

import android.content.Intent
import android.os.Bundle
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
        handleAuthDeeplink(intent)

        setContent {
            NutriCentTheme {
                AppNavHost()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeeplink(intent)
    }

    private fun handleAuthDeeplink(targetIntent: Intent?) {
        val validIntent = targetIntent ?: return
        lifecycleScope.launch {
            runCatching {
                SupabaseClientProvider.client.handleDeeplinks(validIntent)
            }
        }
    }
}