package dev.oscarsoria.ensayo.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val artist: String = "",
    val musicalKey: String,
    val bpm: Int? = null,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deleted: Boolean = false,
    // true = hay cambios en el móvil que el servidor todavía no tiene
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false
)
