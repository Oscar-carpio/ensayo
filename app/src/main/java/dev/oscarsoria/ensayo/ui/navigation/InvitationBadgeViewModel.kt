package dev.oscarsoria.ensayo.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// El numerito rojo de la pestaña Setlists: cuántas invitaciones tienes sin contestar
@HiltViewModel
class InvitationBadgeViewModel @Inject constructor(sharing: SharingRepository) : ViewModel() {
    val count: StateFlow<Int> = sharing.observeInvitations()
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )
}
