package com.aura.stylist

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash screen activity that displays the app logo and branding
 * before transitioning to the main WebView activity.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val splashDuration = 2000L // 2 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen (Android 12+)
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Keep the splash screen visible for the specified duration
        splashScreen.setKeepOnScreenCondition { true }

        // Launch main activity after delay
        CoroutineScope(Dispatchers.Main).launch {
            delay(splashDuration)
            navigateToMainActivity()
        }
    }

    /**
     * Navigate to the main activity and finish this one
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        // Disable back button on splash screen
        // Do nothing
    }
}
