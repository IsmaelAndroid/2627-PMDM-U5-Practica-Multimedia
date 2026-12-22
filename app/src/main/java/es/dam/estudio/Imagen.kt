package es.dam.estudio

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File

/**
 * Convierte un píxel de color en un píxel gris.
 *
 * @param pixel el color original
 * @return el mismo píxel en gris
 */
fun pixelGris(pixel: Int): Int {
    val rojo = Color.red(pixel)     // de 0 a 255
    val verde = Color.green(pixel)
    val azul = Color.blue(pixel)

    // TEORÍA · Un píxel es gris cuando su rojo, su verde y su azul valen lo mismo.
    //   Ese valor no es la media: el ojo ve más el verde, así que pesa más.
    //   gris = 0.299 de rojo + 0.587 de verde + 0.114 de azul
    //   Color.rgb(r, g, b) -> crea un color con esas tres cantidades (números enteros)
    //
    // TODO 2 · Calcula el gris y devuelve el color (2 líneas).
    //   a) val gris = (…).toInt()
    //   b) return con Color.rgb y el mismo valor tres veces
    return pixel   // borra esta línea al hacer el TODO 2
}

// PARTE 6 · Documenta esta función con KDoc, como la de arriba: qué hace y qué es cada parámetro.
fun guardarComo(imagen: Bitmap, formato: Bitmap.CompressFormat, fichero: File) {
    // TEORÍA · Un Bitmap es la imagen sin comprimir, en memoria. compress la convierte a un
    //   formato y la escribe en un flujo de salida.
    //   imagen.compress(formato, calidad, salida)   la calidad va de 0 a 100
    //   use { } cierra el fichero al terminar; dentro, el flujo se llama it
    //
    // TODO 3 · Guarda la imagen con calidad 80 (1 línea, dentro de use).
    fichero.outputStream().use {
    }
}

// ---------- Desde aquí ya está terminado ----------

/** Aplica [pixelGris] a todos los píxeles de la imagen. */
fun aGris(imagen: Bitmap): Bitmap {
    val pixeles = IntArray(imagen.width * imagen.height)
    imagen.getPixels(pixeles, 0, imagen.width, 0, 0, imagen.width, imagen.height)
    for (i in pixeles.indices) pixeles[i] = pixelGris(pixeles[i])
    return Bitmap.createBitmap(pixeles, imagen.width, imagen.height, Bitmap.Config.ARGB_8888)
}

/** Lee la foto y la endereza. Devuelve null si el fichero no es una imagen. */
fun leerFoto(fichero: File): Bitmap? {
    val imagen = BitmapFactory.decodeFile(fichero.absolutePath) ?: return null
    val grados = when (ExifInterface(fichero.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> return imagen
    }
    val giro = Matrix().apply { postRotate(grados) }
    return Bitmap.createBitmap(imagen, 0, 0, imagen.width, imagen.height, giro, true)
}
