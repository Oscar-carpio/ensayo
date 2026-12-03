package dev.oscarsoria.ensayo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// ViewModel de toda la app: de momento solo sabe qué tema toca
@HiltViewModel
class MainViewModel @Inject constructor(preferences: PreferencesRepository) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = preferences.themeMode.stateIn(
        scope = viewModelScope,
        // Eagerly: empieza a leer DataStore ya, sin esperar a que alguien lo pida
        started = SharingStarted.Eagerly,
        initialValue = ThemeMode.SYSTEM
    )
}
