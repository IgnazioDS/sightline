package com.example.sightline.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sightline.game.CardButton
import com.example.sightline.game.CardCopy
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text

private const val HEADLINE_SP = 72
private const val HINT_SP = 52

/** The instruction card: headline, hint, and a button when there is one. Mounted in the 3D scene, not over it. */
@Composable
fun CardPanel(card: CardCopy, onButton: (CardButton) -> Unit) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = card.headline, fontSize = HEADLINE_SP.sp)
        Text(text = card.hint, fontSize = HINT_SP.sp)
        card.button?.let { button ->
            Button(onClick = { onButton(button) }) {
                Text(text = button.label, fontSize = HINT_SP.sp)
            }
        }
    }
}
