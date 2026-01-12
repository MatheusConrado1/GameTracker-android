package com.example.gametracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gametracker.domain.model.Game
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
fun SwipeableGameCard(
    game: Game,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swipeableState = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()

    val swipeThreshold = 150f

    val offsetX = swipeableState.value.x
    val rotation = offsetX / 20f

    val overlayColor = when {
        offsetX > 0 -> Color.Green.copy(alpha = (offsetX / 1000f).coerceIn(0f, 0.4f))
        offsetX < 0 -> Color.Red.copy(alpha = (-offsetX / 1000f).coerceIn(0f, 0.4f))
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .offset { IntOffset(swipeableState.value.x.roundToInt(), swipeableState.value.y.roundToInt()) }
            .rotate(rotation)
            .graphicsLayer {
                val scale = 1f - (offsetX.absoluteValue / 2000f).coerceAtMost(0.05f)
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        val currentX = swipeableState.value.x

                        scope.launch {
                            if (currentX.absoluteValue > swipeThreshold) {
                                val targetX = if (currentX > 0) 1500f else -1500f

                                swipeableState.animateTo(
                                    targetValue = Offset(targetX, 0f),
                                    animationSpec = tween(durationMillis = 300)
                                )

                                if (currentX > 0) onSwipeRight() else onSwipeLeft()
                            } else {
                                swipeableState.animateTo(
                                    targetValue = Offset.Zero,
                                    animationSpec = tween(durationMillis = 400)
                                )
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            swipeableState.snapTo(
                                Offset(
                                    x = swipeableState.value.x + dragAmount.x,
                                    y = swipeableState.value.y + dragAmount.y
                                )
                            )
                        }
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(game.coverUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black),
                                startY = 200f
                            )
                        )
                )

                Box(modifier = Modifier.fillMaxSize().background(overlayColor))

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = game.genres.take(2).joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    if (game.metacritic != null) {
                        Text(
                            text = "Metacritic: ${game.metacritic}",
                            color = if (game.metacritic > 75) Color.Green else Color(0xFFFFCC00),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                if (offsetX > 100f) {
                    Text(
                        "QUERO",
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(40.dp)
                            .rotate(-20f)
                            .border(4.dp, Color.Green, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        color = Color.Green, fontSize = 32.sp, fontWeight = FontWeight.Bold
                    )
                }
                if (offsetX < -100f) {
                    Text(
                        "PASSO",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(40.dp)
                            .rotate(20f)
                            .border(4.dp, Color.Red, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        color = Color.Red, fontSize = 32.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}