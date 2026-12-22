package es.dam.estudio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Hace una foto y la guarda en [fichero].
 *
 * @param captura la pieza de CameraX que hace fotos
 * @param alGuardar se llama cuando la foto ya está guardada
 * @param alFallar se llama con el mensaje si algo sale mal
 */
fun hacerFoto(
    contexto: Context,
    captura: ImageCapture,
    fichero: File,
    alGuardar: () -> Unit,
    alFallar: (String) -> Unit
) {
    // Dónde se guarda la foto
    val opciones = ImageCapture.OutputFileOptions.Builder(fichero).build()

    // En qué hilo se avisa: el principal, porque vamos a cambiar la pantalla
    val hilo = ContextCompat.getMainExecutor(contexto)

    // Qué se hace al terminar, tanto si sale bien como si sale mal
    val respuesta = object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(resultado: ImageCapture.OutputFileResults) = alGuardar()
        override fun onError(e: ImageCaptureException) = alFallar(e.message ?: "Error de cámara")
    }

    // TEORÍA · ImageCapture es la clase de CameraX que hace fotos. Hacer una foto tarda,
    //   así que takePicture no devuelve nada: avisa después, llamando a la respuesta.
    //   captura.takePicture(opciones, hilo, respuesta)
    //     opciones  -> dónde se guarda
    //     hilo      -> en qué hilo avisa
    //     respuesta -> qué se hace al terminar
    //
    // TODO 1 · Haz la foto con las tres variables que ya tienes preparadas (1 línea).
}

// ---------- Desde aquí ya está terminado ----------

@Composable
fun Camara(foto: File?, alHacerFoto: (File) -> Unit) {
    val contexto = LocalContext.current
    val captura = remember { ImageCapture.Builder().build() }
    var error by remember { mutableStateOf("") }
    var permiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    // El permiso de cámara se declara en el manifiesto y además se pide al usuario
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    if (!permiso) {
        Text("La app necesita la cámara para hacer la foto.")
        Button(onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) }) { Text("Dar permiso") }
        return
    }

    VistaPrevia(captura)
    Button(onClick = {
        val fichero = File(contexto.filesDir, "foto_${System.currentTimeMillis()}.jpg")
        hacerFoto(contexto, captura, fichero, { alHacerFoto(fichero) }, { error = it })
    }) { Text("Hacer foto") }

    if (error.isNotEmpty()) Text("Error: $error")
    if (foto == null) Text("Sin foto todavía") else FotoYGris(foto)
}

/** Lo que ve la cámara en directo. */
@Composable
private fun VistaPrevia(captura: ImageCapture) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(220.dp).clipToBounds(),
        factory = { ctx ->
            PreviewView(ctx).also { vista ->
                vista.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                val futuro = ProcessCameraProvider.getInstance(ctx)
                futuro.addListener({
                    val previa = Preview.Builder().build()
                    previa.surfaceProvider = vista.surfaceProvider
                    // La cámara queda atada a la pantalla: al salir, se suelta sola
                    futuro.get().bindToLifecycle(
                        ctx as LifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, previa, captura
                    )
                }, ContextCompat.getMainExecutor(ctx))
            }
        }
    )
}

/** Enseña la foto original y, al lado, la versión en gris. */
@Composable
private fun FotoYGris(foto: File) {
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var gris by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(foto) {
        withContext(Dispatchers.Default) {   // procesar píxeles tarda: fuera del hilo principal
            val imagen = leerFoto(foto)
            original = imagen
            gris = imagen?.let { aGris(it) }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        original?.let { Image(it.asImageBitmap(), "Foto original", Modifier.weight(1f)) }
        gris?.let { Image(it.asImageBitmap(), "Foto en gris", Modifier.weight(1f)) }
    }
    original?.let { Text("Izquierda: original · Derecha: en gris\n${it.width} x ${it.height} píxeles") }
}
