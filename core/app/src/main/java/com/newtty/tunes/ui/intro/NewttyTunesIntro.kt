package com.newtty.tunes.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newtty.tunes.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Night = Color(0xFF002023)
private val Cream = Color(0xFFF4EDE4)
private val Coral = Color(0xFFE76F51)
private val Green = Color(0xFF2A9D8F)

/** Opening animation: the N lands, the name rises, the story line follows. Tap to skip. */
@Composable
fun NewttyTunesIntro(onDone: () -> Unit) {
    val logo = remember { Animatable(0f) }
    val name = remember { Animatable(0f) }
    val story = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { logo.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
        launch { delay(450); name.animateTo(1f, tween(600)) }
        launch { delay(950); story.animateTo(1f, tween(600)) }
        delay(2400)
        onDone()
    }
    Box(
        Modifier.fillMaxSize().background(Night)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDone() },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painterResource(R.drawable.newtty_logo),
                contentDescription = "Newtty Tunes",
                modifier = Modifier.size(220.dp).graphicsLayer {
                    alpha = logo.value
                    scaleX = 0.6f + 0.4f * logo.value
                    scaleY = scaleX
                    rotationZ = -20f * (1f - logo.value)
                },
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = name.value
                    translationY = 40.dp.toPx() * (1f - name.value)
                },
            ) {
                Text("NEWTTY", color = Cream, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("T U N E S", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "Every Music Has A Story",
                color = Cream,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 22.dp).graphicsLayer { alpha = story.value },
            )
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Coral, Cream, Green).forEach { color ->
                    Box(Modifier.size(8.dp).graphicsLayer { alpha = story.value }.clip(CircleShape).background(color))
                }
            }
        }
    }
}
