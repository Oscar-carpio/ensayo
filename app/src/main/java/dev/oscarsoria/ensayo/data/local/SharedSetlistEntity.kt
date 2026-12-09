package dev.oscarsoria.ensayo.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// Copia local de un setlist que me han compartido. No se edita ni se sube nunca:
// se reemplaza entera cada vez que el servidor manda la lista nueva.
@Entity(tableName = "shared_setlists")
data class SharedSetlistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: Long?,
    val updatedAt: Long,
    val ownerName: String,
    val songCount: Int,
    val canEdit: Boolean
)

// Las canciones van COPIADAS aquí, no en la tabla songs: no son mías,
// no deben salir en mi repertorio ni subirse con la sync
@Entity(
    tableName = "shared_songs",
    primaryKeys = ["setlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = SharedSetlistEntity::class,
            parentColumns = ["id"],
            childColumns = ["setlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SharedSongEntity(
    val setlistId: String,
    val songId: String,
    val position: Int,
    val semitones: Int,
    val title: String,
    val artist: String,
    val musicalKey: String,
    val bpm: Int?,
    val content: String
)
