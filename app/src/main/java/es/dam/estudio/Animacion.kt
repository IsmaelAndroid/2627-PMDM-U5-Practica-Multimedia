package es.dam.estudio

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun Animacion() {
    var grande by remember { mutableStateOf(false) }

    // TEORÍA · Animar es cambiar un número poco a poco. animateFloatAsState hace ese camino
    //   solo: cuando cambia el destino, pasa por todos los valores intermedios.
    //   val x by animateFloatAsState(targetValue = destino, animationSpec = tween(1000))
    //   tween(1000) -> tarda 1000 milisegundos
    //
    // TODO 5 · Cambia esta línea para que la escala llegue a 2f si grande es true,
    //   y a 1f si no lo es, tardando 1 segundo.
    val escala = 1f

    Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.nota),
            contentDescription = "Nota musical",
            modifier = Modifier.size(72.dp).graphicsLayer { scaleX = escala; scaleY = escala }
        )
    }
    Text("Escala: %.2f".format(escala))
    Button(onClick = { grande = !grande }) { Text(if (grande) "Encoger" else "Agrandar") }
}
