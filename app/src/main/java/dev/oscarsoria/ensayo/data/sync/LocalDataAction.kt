package dev.oscarsoria.ensayo.data.sync

// Qué hacer con las canciones y setlists del móvil al entrar en una cuenta
enum class LocalDataAction {
    // Es la misma cuenta de siempre: no se toca nada
    KEEP,

    // Primera vez que se entra en este móvil: lo que hay se sube a esta cuenta
    UPLOAD_ALL,

    // Los datos son de otra cuenta (y ya están en el servidor): se borran del móvil
    // y se descargan los de la cuenta nueva
    WIPE
}

// previousOwner = email de la cuenta dueña de los datos locales (null = nunca hubo)
fun decideLocalData(previousOwner: String?, newEmail: String): LocalDataAction = when {
    previousOwner == null -> LocalDataAction.UPLOAD_ALL
    previousOwner.equals(newEmail, ignoreCase = true) -> LocalDataAction.KEEP
    else -> LocalDataAction.WIPE
}
