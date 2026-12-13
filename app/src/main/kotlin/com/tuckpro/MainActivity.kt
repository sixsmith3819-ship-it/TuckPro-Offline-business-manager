package com.tuckpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkMode
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.tuckpro.ui.navigation.NavigationGraph
import com.tuckpro.ui.theme.TuckProTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * MainActivity
 * Entry point of the application
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TuckProTheme {
                // Remember if device is in tablet mode
                val isTablet by remember { mutableStateOf(isDeviceTablet()) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavigationGraph(
                        navController = rememberNavController(),
                        isTablet = isTablet
                    )
                }
            }
        }
    }

    /**
     * Detect if device is in tablet mode
     * Based on screen size and orientation
     */
    private fun isDeviceTablet(): Boolean {
        val displayMetrics = resources.displayMetrics
        val widthDp = displayMetrics.widthPixels / displayMetrics.density
        val heightDp = displayMetrics.heightPixels / displayMetrics.density
        val minScreenWidthDp = kotlin.math.min(widthDp, heightDp)
        return minScreenWidthDp >= 600
    }
}
