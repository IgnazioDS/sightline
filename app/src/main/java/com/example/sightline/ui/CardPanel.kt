package com.example.sightline.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sightline.game.CardCopy
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text

/** The instruction card: headline, hint and a Restart button. Mounted in the 3D scene, not over it. */
@Composable
fun CardPanel(card: CardCopy, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = card.headline, fontSize = 64.sp)
        Text(text = card.hint, fontSize = 44.sp)
        Button(onClick = onRestart) {
            Text(text = "Restart", fontSize = 44.sp)
        }
    }
}
