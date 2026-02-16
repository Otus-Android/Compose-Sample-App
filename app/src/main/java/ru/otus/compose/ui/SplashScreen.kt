package ru.otus.compose.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import ru.otus.compose.R

@Composable
fun SplashScreen(
    onNavigateToCharacters: () -> Unit,
) {
    SplashContent()
    LaunchedEffect(true) {
        delay(500)
        onNavigateToCharacters()
    }
}

@Composable
fun SplashContent() {
    val image: Painter = painterResource(id = R.drawable.marvel_logo)
    Image(
        painter = image,
        modifier = Modifier
            .fillMaxSize(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
    )
}
