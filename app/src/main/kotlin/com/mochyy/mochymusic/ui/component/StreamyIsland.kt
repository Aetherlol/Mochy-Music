// Part of Streamy, a modified version of Mochy Music by realidkroo (GPL-3.0)
// https://github.com/realidkroo/mochy-music
package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import coil3.compose.AsyncImage
import kotlin.math.abs

/** Place last inside the root Box so it draws on top. Shows only on phones with a centred camera cutout. */
@Composable
fun BoxScope.StreamyIsland(
    title: String?,
    artist: String,
    artworkUrl: String?,
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val cutout = ViewCompat.getRootWindowInsets(view)?.displayCutout?.boundingRects
        ?.firstOrNull { it.top == 0 && abs(it.centerX() - view.width / 2) < view.width / 10 }
        ?: return
    var expanded by remember { mutableStateOf(false) }
    if (title == null || (!isPlaying && !expanded)) return

    val camera = with(density) { cutout.height().toDp() }
    val width by animateDpAsState(if (expanded) 340.dp else 210.dp, label = "width")
    val height by animateDpAsState(if (expanded) camera + 150.dp else camera + 4.dp, label = "height")

    Box(
        Modifier.align(Alignment.TopCenter).size(width, height)
            .clip(RoundedCornerShape(if (expanded) 32.dp else 24.dp))
            .background(Color.Black)
            .clickable { expanded = !expanded },
    ) {
        if (expanded) {
            AsyncImage(artworkUrl, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            // darkens the cover so white text stays readable
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.55f)))
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp).fillMaxWidth()) {
                Text(title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(onPrevious) { Text("Back", color = Color.White) }
                    TextButton(onPlayPause) { Text(if (isPlaying) "Pause" else "Play", color = Color.White) }
                    TextButton(onNext) { Text("Next", color = Color.White) }
                }
            }
        } else {
            AsyncImage(
                artworkUrl, "Open player controls",
                Modifier.align(Alignment.CenterStart).padding(start = 8.dp).size(24.dp).clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
