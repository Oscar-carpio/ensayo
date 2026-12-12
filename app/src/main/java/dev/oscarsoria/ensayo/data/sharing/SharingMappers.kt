package dev.oscarsoria.ensayo.data.sharing

import dev.oscarsoria.ensayo.data.local.SharedSetlistDao
import dev.oscarsoria.ensayo.data.local.SharedSetlistEntity
import dev.oscarsoria.ensayo.data.local.SharedSongEntity
import dev.oscarsoria.ensayo.data.remote.dto.InvitationDto
import dev.oscarsoria.ensayo.data.remote.dto.MemberDto
import dev.oscarsoria.ensayo.data.remote.dto.ProfileDto
import dev.oscarsoria.ensayo.data.remote.dto.SharedSetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.UserSummaryDto
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song

// Si el servidor algún día manda un instrumento que esta versión no conoce, se ignora
// (en vez de romper la app entera por un valueOf que falla)
internal fun parseInstruments(names: List<String>): Set<Instrument> =
    names.mapNotNull { name -> Instrument.entries.firstOrNull { it.name == name } }.toSet()

internal fun Set<Instrument>.toNames(): List<String> =
    Instrument.entries.filter { it in this }.map { it.name }

internal fun ProfileDto.toProfile() = Profile(
    displayName = displayName,
    instruments = parseInstruments(instruments),
    avatar = Avatar.fromKey(avatar),
    bio = bio.orEmpty(),
    city = city.orEmpty()
)

internal fun UserSummaryDto.toMusician() = Musician(
    id = id,
    displayName = displayName,
    maskedEmail = maskedEmail,
    instruments = parseInstruments(instruments),
    avatar = Avatar.fromKey(avatar),
    city = city.orEmpty(),
    bio = bio.orEmpty()
)

// Un rol desconocido cuenta como VIEWER: ante la duda, sin permisos de más
internal fun parseRole(name: String?): MemberRole =
    if (name == MemberRole.EDITOR.name) MemberRole.EDITOR else MemberRole.VIEWER

internal fun MemberDto.toMember() = Member(
    musician = Musician(
        id = id,
        displayName = displayName,
        maskedEmail = maskedEmail,
        instruments = parseInstruments(instruments),
        avatar = Avatar.fromKey(avatar),
        city = city.orEmpty(),
        bio = bio.orEmpty()
    ),
    role = parseRole(role),
    pending = pending
)

internal fun InvitationDto.toInvitation() = Invitation(
    setlistId = setlistId,
    setlistName = setlistName,
    date = date,
    songCount = songCount,
    ownerName = owner.displayName,
    role = parseRole(role),
    createdAt = createdAt
)

internal fun SharedSetlistDto.toEntity() = SharedSetlistEntity(
    id = id,
    name = name,
    date = date,
    updatedAt = updatedAt,
    ownerName = owner.displayName,
    songCount = songs.size,
    canEdit = parseRole(myRole) == MemberRole.EDITOR
)

internal fun SharedSetlistDto.toSongEntities(): List<SharedSongEntity> = songs.map { item ->
    SharedSongEntity(
        setlistId = id,
        songId = item.song.id,
        position = item.position,
        semitones = item.semitones,
        title = item.song.title,
        artist = item.song.artist.orEmpty(),
        musicalKey = item.song.musicalKey,
        bpm = item.song.bpm,
        content = item.song.content
    )
}

internal fun SharedSetlistEntity.toDomain() = SharedSetlist(
    id = id,
    name = name,
    date = date,
    ownerName = ownerName,
    songCount = songCount,
    canEdit = canEdit
)

internal fun SharedSongEntity.toSong() = Song(
    id = songId,
    title = title,
    artist = artist,
    musicalKey = musicalKey,
    bpm = bpm,
    content = content,
    createdAt = 0L
)

internal fun SharedSongEntity.toItem() =
    SetlistItem(song = toSong(), position = position, semitones = semitones)

// Lo usan la sync y la pantalla de setlists: guarda en Room la lista que manda el servidor
internal suspend fun SharedSetlistDao.replaceAllFrom(remote: List<SharedSetlistDto>) {
    replaceAll(
        setlists = remote.map { it.toEntity() },
        songs = remote.flatMap { it.toSongEntities() }
    )
}
