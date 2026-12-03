package dev.oscarsoria.ensayo.data.share

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// La única parte que toca archivos de Android. Todo en Dispatchers.IO
// para no congelar la pantalla mientras se lee o escribe.
class SetlistFileStore @Inject constructor(@param:ApplicationContext private val context: Context) {
    // Escribe el .json en la caché de la app y devuelve una Uri que otras
    // apps (WhatsApp, Gmail...) pueden leer gracias al FileProvider
    suspend fun writeToCache(fileName: String, text: String): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(text)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    // Lee el archivo que el usuario eligió con el selector de archivos
    suspend fun readText(uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)
            ?.bufferedReader()
            ?.use { it.readText() }
            ?: throw InvalidSetlistFileException("No se pudo abrir el archivo.")
    }
}
