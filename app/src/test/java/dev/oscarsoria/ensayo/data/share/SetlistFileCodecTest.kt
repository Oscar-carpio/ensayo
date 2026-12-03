package dev.oscarsoria.ensayo.data.share

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetlistFileCodecTest {

    private val amazing = Song(
        id = "s1",
        title = "Amazing Grace",
        artist = "John Newton",
        musicalKey = "G",
        bpm = 72,
        content = "[G]Amazing [C]grace"
    )
    private val holy = Song(id = "s2", title = "Holy", musicalKey = "D", content = "[D]Holy")
    private val setlist = Setlist(id = "L1", name = "Concierto en la Plaza", date = 1_000L)

    private val items = listOf(
        // A propósito desordenados: create() debe ordenarlos por posición
        SetlistItem(song = holy, position = 1, semitones = 0),
        SetlistItem(song = amazing, position = 0, semitones = 2)
    )

    private fun sampleFile() = SetlistFileCodec.create(setlist, items, now = 5_000L)

    @Test
    fun `create guarda las canciones en el orden del setlist`() {
        val file = sampleFile()
        assertEquals(listOf("s1", "s2"), file.items.map { it.songId })
        assertEquals(2, file.items.first().semitones)
        assertEquals(listOf("s1", "s2"), file.songs.map { it.id })
    }

    @Test
    fun `ida y vuelta devuelve lo mismo`() {
        val file = sampleFile()
        val text = SetlistFileCodec.encode(file)
        assertEquals(file, SetlistFileCodec.decode(text))
        assertTrue(text.contains("\"format\": \"ensayo-setlist\""))
        assertTrue(text.contains("\"version\": 1"))
    }

    @Test
    fun `ignora campos desconocidos de versiones futuras`() {
        val text = SetlistFileCodec.encode(sampleFile())
            .replaceFirst("{", "{\n    \"campoNuevo\": true,")
        assertEquals("Concierto en la Plaza", SetlistFileCodec.decode(text).setlist.name)
    }

    @Test(expected = InvalidSetlistFileException::class)
    fun `texto que no es JSON da error claro`() {
        SetlistFileCodec.decode("hola, esto no es un setlist")
    }

    @Test(expected = InvalidSetlistFileException::class)
    fun `JSON de otra cosa da error claro`() {
        SetlistFileCodec.decode("""{"nombre": "lista de la compra"}""")
    }

    @Test(expected = InvalidSetlistFileException::class)
    fun `formato distinto da error`() {
        val text = SetlistFileCodec.encode(sampleFile().copy(format = "otra-app"))
        SetlistFileCodec.decode(text)
    }

    @Test
    fun `version mas nueva pide actualizar la app`() {
        val text = SetlistFileCodec.encode(sampleFile().copy(version = 99))
        try {
            SetlistFileCodec.decode(text)
            throw AssertionError("Debería fallar")
        } catch (e: InvalidSetlistFileException) {
            assertTrue(e.message!!.contains("Actualiza la app"))
        }
    }

    @Test
    fun `nombre de archivo sin tildes ni espacios`() {
        assertEquals(
            "setlist-concierto-en-la-plaza.json",
            SetlistFileCodec.fileName("Concierto en la Plaza")
        )
        assertEquals(
            "setlist-ensayo-del-sabado.json",
            SetlistFileCodec.fileName("¡Ensayo del sábado!")
        )
        assertEquals("setlist-sin-nombre.json", SetlistFileCodec.fileName("???"))
    }

    @Test
    fun `importar en un movil vacio crea todo con los mismos ids`() {
        val plan = SetlistFileCodec.planImport(
            sampleFile(),
            existingSongIds = emptySet(),
            setlistExists = false,
            now = 9_000L
        )
        assertEquals("L1", plan.setlist.id)
        assertEquals("Concierto en la Plaza", plan.setlist.name)
        assertEquals(1_000L, plan.setlist.date)
        assertEquals(listOf("s1", "s2"), plan.newSongs.map { it.id })
        assertEquals(0, plan.existingSongCount)
        assertEquals(listOf("s1", "s2"), plan.items.map { it.songId })
    }

    @Test
    fun `no duplica canciones que ya tienes`() {
        val plan = SetlistFileCodec.planImport(
            sampleFile(),
            existingSongIds = setOf("s1"),
            setlistExists = false,
            now = 9_000L
        )
        assertEquals(listOf("s2"), plan.newSongs.map { it.id })
        assertEquals(1, plan.existingSongCount)
        // Pero el setlist sigue teniendo las dos
        assertEquals(listOf("s1", "s2"), plan.items.map { it.songId })
    }

    @Test
    fun `si el setlist ya existe se crea una copia`() {
        val plan = SetlistFileCodec.planImport(
            sampleFile(),
            existingSongIds = setOf("s1", "s2"),
            setlistExists = true,
            now = 9_000L,
            newId = { "NUEVO" }
        )
        assertEquals("NUEVO", plan.setlist.id)
        assertEquals("Concierto en la Plaza (copia)", plan.setlist.name)
        assertTrue(plan.newSongs.isEmpty())
    }

    @Test
    fun `ignora items de canciones que no vienen en el archivo`() {
        val file = sampleFile().let { it.copy(items = it.items + ItemDto("fantasma")) }
        val plan = SetlistFileCodec.planImport(file, emptySet(), false, now = 9_000L)
        assertEquals(listOf("s1", "s2"), plan.items.map { it.songId })
    }

    @Test
    fun `resumen para el usuario`() {
        assertEquals(
            "«Domingo» importado con 3 canciones.",
            SetlistFileCodec.summary(ImportResult("Domingo", 3, 0))
        )
        assertEquals(
            "«Domingo» importado con 1 canción. 1 ya estaba en tu repertorio " +
                "y no se ha duplicado.",
            SetlistFileCodec.summary(ImportResult("Domingo", 0, 1))
        )
        assertEquals(
            "«Domingo» importado con 5 canciones. 2 ya estaban en tu repertorio " +
                "y no se han duplicado.",
            SetlistFileCodec.summary(ImportResult("Domingo", 3, 2))
        )
    }
}
