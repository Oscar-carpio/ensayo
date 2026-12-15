package dev.oscarsoria.ensayo.ui.cuenta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.model.labels
import dev.oscarsoria.ensayo.ui.components.InstrumentChips
import dev.oscarsoria.ensayo.ui.components.UserAvatar
import java.text.DateFormat
import java.util.Date

@Composable
fun CuentaScreen(modifier: Modifier = Modifier, viewModel: CuentaViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CuentaContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onRegister = viewModel::register,
        onLogout = viewModel::logout,
        onSync = viewModel::syncNow,
        onThemeModeChange = viewModel::onThemeModeChange,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onInstrumentToggle = viewModel::onInstrumentToggle,
        onAvatarSelect = viewModel::onAvatarSelect,
        onBioChange = viewModel::onBioChange,
        onCityChange = viewModel::onCityChange,
        onSaveProfile = viewModel::saveProfile,
        modifier = modifier
    )
}

@Composable
fun CuentaContent(
    state: CuentaUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onLogout: () -> Unit,
    onSync: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onInstrumentToggle: (Instrument) -> Unit,
    onAvatarSelect: (Avatar?) -> Unit,
    onBioChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ¿Está abierta la hoja de elegir avatar?
    var showAvatarPicker by remember { mutableStateOf(false) }
    if (showAvatarPicker) {
        AvatarPickerSheet(
            selected = state.avatar,
            displayName = state.displayName,
            onSelect = { avatar ->
                onAvatarSelect(avatar)
                showAvatarPicker = false
            },
            onDismiss = { showAvatarPicker = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            // Ahora hay más cosas: si no caben, se puede deslizar
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Cuenta", style = MaterialTheme.typography.headlineMedium)

        val session = state.session
        if (session != null) {
            Text("Conectado como ${session.email}")
            Text(lastSyncText(state.lastSync), style = MaterialTheme.typography.bodyMedium)
            Text(
                "Se sincroniza sola al guardar cambios y cada 6 horas, " +
                    "en cuanto haya internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.isSyncing) {
                CircularProgressIndicator()
            } else {
                Button(onClick = onSync) { Text("Sincronizar ahora") }
            }
            state.syncMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            HorizontalDivider()
            Text("Tu perfil", style = MaterialTheme.typography.titleMedium)
            Text(
                "Así te verán los músicos con los que compartas setlists.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ProfileHeader(
                state = state,
                onChangeAvatar = { showAvatarPicker = true }
            )
            ProfileFields(
                displayName = state.displayName,
                instruments = state.instruments,
                onDisplayNameChange = onDisplayNameChange,
                onInstrumentToggle = onInstrumentToggle
            )
            ProfileDetailsFields(
                bio = state.bio,
                bioRemaining = state.bioRemaining,
                city = state.city,
                onBioChange = onBioChange,
                onCityChange = onCityChange
            )
            if (state.isSavingProfile) {
                CircularProgressIndicator()
            } else {
                Button(onClick = onSaveProfile, enabled = state.canSaveProfile) {
                    Text("Guardar perfil")
                }
            }
            state.profileMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            HorizontalDivider()
            if (state.pendingChanges > 0) {
                // Guía 30: si luego entras con OTRA cuenta, esto se borraría del móvil
                Text(
                    "Tienes ${state.pendingChanges} cambios sin subir. Pulsa " +
                        "\"Sincronizar ahora\" antes de cerrar sesión para no perderlos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            OutlinedButton(onClick = onLogout, enabled = !state.isSyncing) {
                Text("Cerrar sesión")
            }
        } else {
            Text(
                "La app funciona sin cuenta. Entra solo si quieres " +
                    "guardar tus datos en el servidor.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = { Text("Contraseña (mínimo ${CuentaUiState.MIN_PASSWORD})") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Para crear cuenta, dinos también cómo te llamas y qué tocas:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ProfileFields(
                displayName = state.displayName,
                instruments = state.instruments,
                onDisplayNameChange = onDisplayNameChange,
                onInstrumentToggle = onInstrumentToggle
            )
            state.error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
            }
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onLogin, enabled = state.canSubmit) { Text("Entrar") }
                    OutlinedButton(onClick = onRegister, enabled = state.canSubmit) {
                        Text("Crear cuenta")
                    }
                }
            }
        }

        HorizontalDivider()
        Text("Apariencia", style = MaterialTheme.typography.titleMedium)
        ThemeModeSelector(selected = state.themeMode, onSelect = onThemeModeChange)
    }
}

// Arriba del perfil: tu avatar en grande y cómo te verán los demás.
// Lo que sale aquí es lo que estás editando (aunque no lo hayas guardado todavía)
@Composable
private fun ProfileHeader(state: CuentaUiState, onChangeAvatar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        UserAvatar(avatar = state.avatar, name = state.displayName, size = 72.dp)
        Column(Modifier.padding(start = 16.dp)) {
            Text(
                state.displayName.ifBlank { "Sin nombre" },
                style = MaterialTheme.typography.titleLarge
            )
            val instruments = state.instruments.labels()
            if (instruments.isNotEmpty()) {
                Text(
                    instruments,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onChangeAvatar) {
                Text(if (state.avatar == null) "Elegir avatar" else "Cambiar avatar")
            }
        }
    }
}

// Bio y ciudad: solo en el perfil (al crear cuenta no hace falta rellenarlas)
@Composable
private fun ProfileDetailsFields(
    bio: String,
    bioRemaining: Int,
    city: String,
    onBioChange: (String) -> Unit,
    onCityChange: (String) -> Unit
) {
    OutlinedTextField(
        value = city,
        onValueChange = onCityChange,
        label = { Text("Ciudad (opcional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = bio,
        onValueChange = onBioChange,
        label = { Text("Sobre ti (opcional)") },
        placeholder = { Text("Ej.: Toco el bajo desde los 15. Me encanta el funk.") },
        minLines = 2,
        maxLines = 4,
        supportingText = { Text("Quedan $bioRemaining de ${Profile.MAX_BIO}") },
        modifier = Modifier.fillMaxWidth()
    )
}

// Nombre + instrumentos: se usan igual al crear cuenta y al editar el perfil
@Composable
private fun ProfileFields(
    displayName: String,
    instruments: Set<Instrument>,
    onDisplayNameChange: (String) -> Unit,
    onInstrumentToggle: (Instrument) -> Unit
) {
    OutlinedTextField(
        value = displayName,
        onValueChange = onDisplayNameChange,
        label = { Text("Nombre (ej. Ana López)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Text("¿Qué tocas?", style = MaterialTheme.typography.labelLarge)
    InstrumentChips(selected = instruments, onToggle = onInstrumentToggle)
}

// Tres botones pegados; solo uno puede estar marcado (como los de una radio antigua)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeSelector(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val modes = ThemeMode.entries
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
            ) {
                Text(mode.label)
            }
        }
    }
}

private fun lastSyncText(lastSync: Long?): String = if (lastSync == null) {
    "Todavía no has sincronizado"
} else {
    val formatted = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(lastSync))
    "Última sincronización: $formatted"
}
