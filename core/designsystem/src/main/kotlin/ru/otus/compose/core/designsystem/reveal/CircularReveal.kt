package ru.otus.compose.core.designsystem.reveal

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.hypot

// Inspired by Benjamin Monjoie's CircularReveal: https://gist.github.com/bmonjoie/8506040b2ea534eac931378348622725
@Composable
fun <T> CircularReveal(
    targetState: T,
    modifier: Modifier = Modifier,
    animationSpec: FiniteAnimationSpec<Float> = tween(),
    content: @Composable (T) -> Unit,
) {
    var currentState by remember { mutableStateOf(targetState) }
    var oldStateScreenshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var touchPosition by remember { mutableStateOf<Offset?>(null) }
    val revealProgress = remember { Animatable(1f) }
    val contentLayer = rememberGraphicsLayer()

    LaunchedEffect(targetState) {
        if (targetState == currentState) return@LaunchedEffect
        oldStateScreenshot = contentLayer.toImageBitmap()
        currentState = targetState
        try {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(1f, animationSpec)
        } finally {
            oldStateScreenshot = null
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    touchPosition = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).position
                }
            }
            .drawWithContent {
                contentLayer.record { this@drawWithContent.drawContent() }
                val screenshot = oldStateScreenshot
                if (screenshot == null) {
                    drawLayer(contentLayer)
                } else {
                    drawImage(screenshot)
                    val center = touchPosition ?: this.center
                    val radius = distanceToFarthestCorner(center, size) * revealProgress.value
                    val circle = Path().apply { addOval(Rect(center, radius)) }
                    clipPath(circle) { drawLayer(contentLayer) }
                }
            },
    ) {
        // Composed once (not once per state), so the content's state survives the switch.
        content(currentState)
    }
}

private fun distanceToFarthestCorner(center: Offset, size: Size): Float = maxOf(
    hypot(center.x, center.y),
    hypot(size.width - center.x, center.y),
    hypot(center.x, size.height - center.y),
    hypot(size.width - center.x, size.height - center.y),
)
