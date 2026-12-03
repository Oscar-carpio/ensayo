package dev.oscarsoria.ensayo.data.local

import androidx.room.Embedded

// @Embedded: mete todas las columnas del setlist aquí dentro, y además el recuento
data class SetlistWithCount(@Embedded val setlist: SetlistEntity, val songCount: Int)
