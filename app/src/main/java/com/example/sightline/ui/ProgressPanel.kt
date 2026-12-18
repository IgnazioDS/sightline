package com.example.sightline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sightline.game.ScreenSnapshot
import com.pico.spatial.ui.design.Text

private val LIT_DOT = Color(0xFFFFCC66)
private val UNLIT_DOT = Color(0x66A5B8D0)
private const val DOT_SIZE_DP = 26
private const val TITLE_SP = 64
private const val NOTE_SP = 48

/** Picture number, one dot per shard (gold once it lines up), and whether the head faces the picture. */
@Composable
fun ProgressPanel(snapshot: ScreenSnapshot) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Picture ${snapshot.levelNumber} of ${snapshot.levelCount}", fontSize = TITLE_SP.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            snapshot.aligned.forEach { lit ->
                Box(
                    modifier = Modifier
                        .size(DOT_SIZE_DP.dp)
                        .clip(CircleShape)
                        .background(if (lit) LIT_DOT else UNLIT_DOT),
                ) {}
            }
        }
        Text(
            text = if (snapshot.facing) "Facing the picture" else "Turn to face the picture",
            fontSize = NOTE_SP.sp,
        )
    }
}
