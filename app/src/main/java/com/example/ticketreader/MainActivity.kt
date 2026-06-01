package com.example.ticketreader

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TicketScreen()
                }
            }
        }
    }
}

private const val PREFS_NAME = "ticket_prefs"
private const val KEY_IMAGE_PATH = "ticket_image_path"

@Composable
fun TicketScreen() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Ścieżkę do ostatnio zapisanego zdjęcia odczytujemy już przy pierwszej
    // kompozycji — dzięki temu po ponownym uruchomieniu (nawet po ubiciu
    // procesu) zdjęcie pojawia się od razu, bez "mignięcia" tekstu.
    var imagePath by remember {
        mutableStateOf(prefs.getString(KEY_IMAGE_PATH, null))
    }

    // Systemowy Photo Picker — zwraca URI z tymczasowym dostępem do pliku.
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyImageToInternalStorage(context, uri)
            if (savedPath != null) {
                // Kasujemy poprzedni plik, by nie zaśmiecać pamięci i by Coil
                // nie pokazał starego obrazka (zmiana ścieżki = zmiana klucza cache).
                imagePath?.let { old -> runCatching { File(old).delete() } }
                prefs.edit().putString(KEY_IMAGE_PATH, savedPath).apply()
                imagePath = savedPath
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val path = imagePath
        if (path != null && File(path).exists()) {
            AsyncImage(
                model = File(path),
                contentDescription = stringResource(R.string.image_content_description),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.placeholder),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                pickMedia.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        ) {
            Text(text = stringResource(R.string.change_photo))
        }
    }
}

/**
 * Kopiuje zawartość wskazanego URI do prywatnej pamięci aplikacji (filesDir)
 * pod unikalną nazwą i zwraca bezwzględną ścieżkę zapisanego pliku
 * (lub null, jeśli kopiowanie się nie powiodło). Dzięki własnej kopii zdjęcie
 * przetrwa restart, ubicie procesu, a nawet usunięcie oryginału z galerii.
 */
private fun copyImageToInternalStorage(context: Context, uri: Uri): String? = runCatching {
    val dir = File(context.filesDir, "tickets").apply { mkdirs() }
    val outFile = File(dir, "ticket_${System.currentTimeMillis()}.jpg")
    val input = context.contentResolver.openInputStream(uri)
        ?: error("Nie udało się otworzyć strumienia dla URI: $uri")
    input.use { inStream ->
        FileOutputStream(outFile).use { outStream -> inStream.copyTo(outStream) }
    }
    outFile.absolutePath
}.getOrNull()
