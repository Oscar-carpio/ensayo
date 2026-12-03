package dev.oscarsoria.ensayo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.oscarsoria.ensayo.ui.navigation.EnsayoNavHost
import dev.oscarsoria.ensayo.ui.theme.EnsayoTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // En una Activity el ViewModel se pide con "by viewModels()" (en pantallas, hiltViewModel())
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = themeMode.isDark(systemDark = isSystemInDarkTheme())

            // Los iconos de la barra de estado (hora, batería) también cambian de color
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { darkTheme }
                )
                onDispose {}
            }

            EnsayoTheme(darkTheme = darkTheme) {
                EnsayoNavHost()
            }
        }
    }
}
