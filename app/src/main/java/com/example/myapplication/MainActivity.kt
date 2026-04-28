package com.example.myapplication

import android.app.ActivityManager
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.myapplication.settings.ThemeMode
import com.example.myapplication.settings.ThemeModeManager
import com.example.myapplication.settings.TouchModeManager
import com.example.myapplication.ui.screens.CarLauncher
import com.example.myapplication.ui.theme.BackgroundDeep
import com.example.myapplication.ui.theme.TextMuted
import com.example.myapplication.ui.theme.TextPrimary
import com.example.myapplication.ui.theme.CarTheme
import com.example.myapplication.media.MediaSessionReader
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extend content behind system bars then hide them entirely
        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyImmersiveMode()
        enforceKioskMode()
        ensureRuntimePermissions()
        TouchModeManager.load(this)
        ThemeModeManager.load(this)

        // Back is disabled in locked launcher mode.
        onBackPressedDispatcher.addCallback(this) { }

        setContent {
            val followSystemDarkMode = isSystemInDarkTheme()
            val useDarkTheme = when (ThemeModeManager.themeMode) {
                ThemeMode.SYSTEM -> followSystemDarkMode
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CarTheme(darkTheme = useDarkTheme) {
                BrandedBootFlow()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveMode()
        }
    }

    override fun onResume() {
        super.onResume()
        enforceKioskMode()
    }

    private fun applyImmersiveMode() {
        val ctrl = WindowCompat.getInsetsController(window, window.decorView)
        ctrl.hide(WindowInsetsCompat.Type.systemBars())
        ctrl.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun enforceKioskMode() {
        val activityManager = getSystemService(ActivityManager::class.java)
        val isLocked = activityManager?.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        if (!isLocked) {
            runCatching { startLockTask() }
        }
    }

    private fun ensureRuntimePermissions() {
        val permissionList = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ANSWER_PHONE_CALLS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionList += Manifest.permission.BLUETOOTH_CONNECT
            permissionList += Manifest.permission.BLUETOOTH_SCAN
        }

        val missing = permissionList.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 1201)
        }
    }
}


@Composable
private fun BrandedBootFlow() {
    var showIntro by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1700)
        showIntro = false
    }

    Crossfade(
        targetState = showIntro,
        animationSpec = tween(420),
        label = "bootIntroTransition"
    ) { intro ->
        if (intro) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDeep),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "USAYEED AUTOMOTIVES",
                    color = TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "Intelligent Drive Interface",
                    color = TextMuted,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }
        } else {
            CarLauncher()
        }
    }
}

