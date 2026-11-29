package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IconShapeStyle
import com.example.model.InstalledApp
import kotlin.math.abs

fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 28)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED -> RoundedCornerShape(12.dp)
}

@Composable
fun AppIconImage(
    app: InstalledApp,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    size: Dp,
    iconShape: IconShapeStyle,
    modifier: Modifier = Modifier,
) {
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = loadIcon(app)
    }

    val shape = iconShape.toComposeShape()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                if (iconBitmap == null) {
                    monogramBrushFor(app.packageName)
                } else {
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surfaceContainer,
                        )
                    )
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = iconBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGridTile(
    app: InstalledApp,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    iconSize: Dp,
    iconShape: IconShapeStyle,
    showLabel: Boolean,
    isPinned: Boolean,
    isCompactCover: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileShape = RoundedCornerShape(if (isCompactCover) 16.dp else 20.dp)
    Column(
        modifier = modifier
            .clip(tileShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(
                horizontal = if (isCompactCover) 4.dp else 6.dp,
                vertical = if (isCompactCover) 6.dp else 8.dp,
            )
            .testTag("app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            AppIconImage(
                app = app,
                loadIcon = loadIcon,
                size = iconSize,
                iconShape = iconShape,
            )
            if (isPinned) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(if (isCompactCover) 5.dp else 7.dp))
            Text(
                text = app.label,
                style = if (isCompactCover) {
                    MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 13.sp)
                } else {
                    MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 15.sp)
                },
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun monogramBrushFor(seed: String): Brush {
    val palettes = listOf(
        listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
        listOf(Color(0xFF059669), Color(0xFF047857)),
        listOf(Color(0xFF7C3AED), Color(0xFF5B21B6)),
        listOf(Color(0xFFD97706), Color(0xFFB45309)),
        listOf(Color(0xFFDB2777), Color(0xFF9D174D)),
        listOf(Color(0xFF0891B2), Color(0xFF0E7490)),
    )
    val index = abs(seed.hashCode()) % palettes.size
    return Brush.linearGradient(palettes[index])
}
