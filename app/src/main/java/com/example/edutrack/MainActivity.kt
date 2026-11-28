package com.example.edutrack

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.edutrack.ui.EduTrackRoot
import com.example.edutrack.ui.theme.EduTrackTheme
import com.example.edutrack.util.ThemePrefs
import com.example.edutrack.viewmodel.EduViewModelFactory
import com.example.edutrack.viewmodel.TimerViewModel

class MainActivity : ComponentActivity() {

    private val timerViewModel: TimerViewModel by viewModels {
        EduViewModelFactory((application as EduTrackApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = ThemePrefs(this)
        setContent {
            var dark by remember { mutableStateOf(prefs.darkTheme) }

            // Keep status/navigation bar icon colours in sync with the in-app theme.
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            EduTrackTheme(darkTheme = dark) {
                EduTrackRoot(
                    timerVm = timerViewModel,
                    darkTheme = dark,
                    onToggleTheme = { dark = !dark; prefs.darkTheme = dark }
                )
            }
        }
    }
}
