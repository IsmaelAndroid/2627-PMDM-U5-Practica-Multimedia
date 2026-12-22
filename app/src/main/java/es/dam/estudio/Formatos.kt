package es.dam.estudio

import android.graphics.Bitmap
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Este fichero ya está terminado. Usa la función guardarComo del TODO 3.
@Composable
fun Formatos(foto: File?) {
    val contexto = LocalContext.current
    val tareas = rememberCoroutineScope()
    var resultado by remember { mutableStateOf("Convierte la foto a tres formatos y compara cuánto ocupa cada uno.") }

    Text(resultado)
    Button(enabled = foto != null, onClick = {
        tareas.launch {
            resultado = "Convirtiendo…"
            resultado = withContext(Dispatchers.IO) {
                val imagen = leerFoto(foto!!) ?: return@withContext "No se ha podido leer la foto"
                val formatos = listOf(
                    "png" to Bitmap.CompressFormat.PNG,
                    "jpg" to Bitmap.CompressFormat.JPEG,
                    "webp" to Bitmap.CompressFormat.WEBP_LOSSY
                )
                formatos.joinToString("\n") { (extension, formato) ->
                    val fichero = File(contexto.filesDir, "copia.$extension")
                    guardarComo(imagen, formato, fichero)
                    "copia.$extension: ${fichero.length() / 1024} KB"
                }
            }
        }
    }) { Text("Comparar formatos") }
}
