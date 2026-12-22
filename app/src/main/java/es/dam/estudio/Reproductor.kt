package es.dam.estudio

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

@Composable
fun Reproductor() {
    val contexto = LocalContext.current
    val reproductor = remember { ExoPlayer.Builder(contexto).build() }
    var estado by remember { mutableStateOf("parado") }
    var error by remember { mutableStateOf("ninguno") }
    var fichero by remember { mutableStateOf("") }

    /** Carga un fichero de la carpeta assets. */
    fun cargar(nombre: String) {
        error = "ninguno"
        fichero = nombre
        reproductor.setMediaItem(MediaItem.fromUri("asset:///$nombre"))
        reproductor.prepare()
    }

    DisposableEffect(Unit) {
        // El reproductor avisa de lo que le pasa: solo hay que escucharlo
        reproductor.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(nuevo: Int) {
                estado = when (nuevo) {
                    Player.STATE_BUFFERING -> "cargando"
                    Player.STATE_READY -> "listo"
                    Player.STATE_ENDED -> "terminado"
                    else -> "parado"
                }
            }

            override fun onPlayerError(e: PlaybackException) {
                Log.e("MiEstudio", "No se puede reproducir $fichero: ${e.errorCodeName}")
                // TODO 4c · Guarda e.errorCodeName en la variable error (1 línea).
            }
        })
        cargar("melodia.wav")
        onDispose { reproductor.release() }   // al salir de la pantalla se libera
    }

    Text("Estado: $estado\nError: $error")

    // TEORÍA · ExoPlayer es el reproductor de Android (librería Media3).
    //   reproductor.play()  -> empieza o sigue por donde iba
    //   reproductor.pause() -> se detiene sin perder la posición
    //   Si algo falla, el reproductor llama a onPlayerError con el motivo.
    //
    // TODO 4 · Tres líneas:
    //   a) que el botón Reproducir reproduzca
    //   b) que el botón Pausar pause
    //   c) que el error se vea en pantalla (está arriba, en onPlayerError)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            // TODO 4a
        }) { Text("Reproducir") }
        Button(onClick = {
            // TODO 4b
        }) { Text("Pausar") }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { cargar("no_existe.wav") }) { Text("Provocar error") }
        OutlinedButton(onClick = { cargar("melodia.wav") }) { Text("Volver a cargar") }
    }
}
