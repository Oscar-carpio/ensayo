package dev.oscarsoria.ensayo.data.sharing

import dev.oscarsoria.ensayo.domain.model.Invitation
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Las invitaciones pendientes, guardadas en MEMORIA (no en Room).
 * Son pocas y cambian en el servidor, así que no merece la pena una tabla y una migración:
 * se piden al abrir la app, al entrar en Setlists y en cada sincronización.
 *
 * @Singleton: la sync (también la de WorkManager), el repositorio de compartir y el logout
 * tienen que ver EL MISMO objeto. Si no, cada uno tendría su propia lista.
 */
@Singleton
class InvitationStore @Inject constructor() {
    private val _invitations = MutableStateFlow<List<Invitation>>(emptyList())
    val invitations: StateFlow<List<Invitation>> = _invitations.asStateFlow()

    fun replace(list: List<Invitation>) {
        _invitations.value = list.sortedByDescending { it.createdAt }
    }

    // Al aceptar o rechazar, la quitamos ya sin esperar a la siguiente sync
    fun remove(setlistId: String) {
        _invitations.update { list -> list.filterNot { it.setlistId == setlistId } }
    }

    fun clear() {
        _invitations.value = emptyList()
    }
}
