package com.frametv.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.frametv.app.data.model.Artwork
import com.frametv.app.data.model.ArtworkSource
import com.frametv.app.data.model.DisplaySettings
import com.frametv.app.data.model.ScalingMode
import com.frametv.app.engine.burnin.BurnInOffset
import kotlin.math.roundToInt

@Composable
fun FramedArtwork(
    artwork: Artwork,
    settings: DisplaySettings,
    burnInOffset: BurnInOffset,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    val animatedOffsetX by animateFloatAsState(
        targetValue = burnInOffset.x,
        animationSpec = tween(durationMillis = 3000),
        label = "burnInX"
    )
    val animatedOffsetY by animateFloatAsState(
        targetValue = burnInOffset.y,
        animationSpec = tween(durationMillis = 3000),
        label = "burnInY"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(settings.backgroundColor.color),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = (animatedOffsetX * density.density).roundToInt(),
                        y = (animatedOffsetY * density.density).roundToInt()
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val screenWidth = maxWidth
            val screenHeight = maxHeight
            val matFraction = settings.matThickness.fractionOfScreen

            val matHorizontal = screenWidth * matFraction
            val matVertical = screenHeight * matFraction

            // Available area for the artwork after mat is applied
            val availableWidth = screenWidth - matHorizontal * 2
            val availableHeight = screenHeight - matVertical * 2

            val artAspectRatio = if (artwork.aspectRatio > 0f) artwork.aspectRatio else 1f
            val availableAspectRatio = availableWidth / availableHeight

            // Determine artwork dimensions to fit within the available area
            val (artWidth, artHeight) = when (settings.scalingMode) {
                ScalingMode.FIT_INSIDE_MAT -> {
                    if (artAspectRatio > availableAspectRatio) {
                        availableWidth to (availableWidth / artAspectRatio)
                    } else {
                        (availableHeight * artAspectRatio) to availableHeight
                    }
                }
                ScalingMode.FILL_MAT_AREA -> {
                    if (artAspectRatio > availableAspectRatio) {
                        (availableHeight * artAspectRatio) to availableHeight
                    } else {
                        availableWidth to (availableWidth / artAspectRatio)
                    }
                }
                ScalingMode.CENTERED_EXACT -> {
                    if (artAspectRatio > availableAspectRatio) {
                        availableWidth to (availableWidth / artAspectRatio)
                    } else {
                        (availableHeight * artAspectRatio) to availableHeight
                    }
                }
            }

            // The mat card wraps the artwork with padding
            val cardWidth = artWidth + matHorizontal * 2
            val cardHeight = artHeight + matVertical * 2

            val shadowModifier = if (settings.shadowEnabled) {
                Modifier.shadow(
                    elevation = 12.dp,
                    ambientColor = Color.Black.copy(alpha = 0.4f),
                    spotColor = Color.Black.copy(alpha = 0.3f)
                )
            } else {
                Modifier
            }

            Box(
                modifier = Modifier
                    .width(cardWidth)
                    .height(cardHeight)
                    .then(shadowModifier)
                    .background(settings.matColor.color),
                contentAlignment = Alignment.Center
            ) {
                val imageModel = when (val source = artwork.source) {
                    is ArtworkSource.Bundled -> source.resId
                    is ArtworkSource.Asset -> "file:///android_asset/${source.assetPath}"
                    is ArtworkSource.LocalFile -> source.path
                    is ArtworkSource.RemoteUrl -> source.url
                }

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageModel)
                        .crossfade(false)
                        .build(),
                    contentDescription = "${artwork.title} by ${artwork.artist}",
                    contentScale = when (settings.scalingMode) {
                        ScalingMode.FILL_MAT_AREA -> ContentScale.Crop
                        else -> ContentScale.Fit
                    },
                    modifier = Modifier
                        .width(artWidth)
                        .height(artHeight)
                )
            }
        }
    }
}
