package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

/**
 * Draws a soft neumorphic raised shadow (light top-left highlight and soft dark bottom-right shadow).
 */
@androidx.compose.runtime.Composable
fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 24.dp,
    lightShadowColor: Color = ShadowLight,
    darkShadowColor: Color = ShadowDark,
    lightOffset: Dp = 6.dp,
    darkOffset: Dp = 6.dp,
    blurRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    val cornerRadiusPx = cornerRadius.toPx()
    val blurRadiusPx = blurRadius.toPx()

    drawIntoCanvas { canvas ->
        // Dark shadow at bottom-right
        val darkPaint = Paint().apply {
            color = darkShadowColor
            asFrameworkPaint().apply {
                isAntiAlias = true
                if (blurRadiusPx > 0f) {
                    maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
        }
        canvas.drawRoundRect(
            left = 0f + darkOffset.toPx() * 0.4f,
            top = 0f + darkOffset.toPx() * 0.4f,
            right = size.width + darkOffset.toPx() * 0.6f,
            bottom = size.height + darkOffset.toPx() * 0.6f,
            radiusX = cornerRadiusPx,
            radiusY = cornerRadiusPx,
            paint = darkPaint
        )

        // Light highlight at top-left
        val lightPaint = Paint().apply {
            color = lightShadowColor
            asFrameworkPaint().apply {
                isAntiAlias = true
                if (blurRadiusPx > 0f) {
                    maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
        }
        canvas.drawRoundRect(
            left = 0f - lightOffset.toPx() * 0.6f,
            top = 0f - lightOffset.toPx() * 0.6f,
            right = size.width - lightOffset.toPx() * 0.4f,
            bottom = size.height - lightOffset.toPx() * 0.4f,
            radiusX = cornerRadiusPx,
            radiusY = cornerRadiusPx,
            paint = lightPaint
        )
    }
}

/**
 * Draws a soft neumorphic inset / pressed shadow.
 */
@androidx.compose.runtime.Composable
fun Modifier.neumorphicInset(
    cornerRadius: Dp = 24.dp,
    insetDarkColor: Color = ShadowInsetDark,
    insetLightColor: Color = ShadowInsetLight,
    blurRadius: Dp = 8.dp
): Modifier = this.drawBehind {
    val cornerRadiusPx = cornerRadius.toPx()
    val blurRadiusPx = blurRadius.toPx()

    drawIntoCanvas { canvas ->
        canvas.save()
        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    radiusX = cornerRadiusPx,
                    radiusY = cornerRadiusPx
                )
            )
        }
        canvas.clipPath(path)

        // Inset Dark Shadow (top-left)
        val darkPaint = Paint().apply {
            color = insetDarkColor
            asFrameworkPaint().apply {
                isAntiAlias = true
                if (blurRadiusPx > 0f) {
                    maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
        }
        canvas.drawRoundRect(
            left = -4.dp.toPx(),
            top = -4.dp.toPx(),
            right = size.width,
            bottom = size.height,
            radiusX = cornerRadiusPx,
            radiusY = cornerRadiusPx,
            paint = darkPaint
        )

        // Inset Light Shadow (bottom-right)
        val lightPaint = Paint().apply {
            color = insetLightColor
            asFrameworkPaint().apply {
                isAntiAlias = true
                if (blurRadiusPx > 0f) {
                    maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
        }
        canvas.drawRoundRect(
            left = 4.dp.toPx(),
            top = 4.dp.toPx(),
            right = size.width + 4.dp.toPx(),
            bottom = size.height + 4.dp.toPx(),
            radiusX = cornerRadiusPx,
            radiusY = cornerRadiusPx,
            paint = lightPaint
        )

        canvas.restore()
    }
}

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    backgroundColor: Color = NeumorphicSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .neumorphicRaised(cornerRadius = cornerRadius)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(contentPadding)
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun NeumorphicCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    backgroundColor: Color = NeumorphicSurfaceContainer,
    isPressedExplicit: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressed = isPressed || isPressedExplicit

    val shape = CircleShape
    val cornerRadius = size / 2

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (pressed) {
                    Modifier.neumorphicInset(cornerRadius = cornerRadius)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = cornerRadius)
                }
            )
            .clip(shape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun NeumorphicActionCircleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    textColor: Color = PrimarySlate
) {
    NeumorphicCircleButton(
        onClick = onClick,
        modifier = modifier,
        size = size,
        backgroundColor = NeumorphicSurfaceContainer
    ) {
        Text(
            text = text,
            style = ButtonLabel,
            color = textColor
        )
    }
}

@Composable
fun NeumorphicIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = PrimarySlate
) {
    NeumorphicCircleButton(
        onClick = onClick,
        modifier = modifier,
        size = size,
        backgroundColor = NeumorphicSurfaceContainer
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}
