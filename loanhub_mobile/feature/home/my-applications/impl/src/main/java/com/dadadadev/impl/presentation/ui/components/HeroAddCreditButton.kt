package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.dadadadev.designsystem.theme.HeroGradientEnd
import com.dadadadev.designsystem.theme.HeroGradientStart
import com.dadadadev.designsystem.theme.ShimmerCenter
import com.dadadadev.designsystem.theme.ShimmerStart
import kotlinx.coroutines.delay

@Composable
fun HeroAddCreditButton(
    onClick: () -> Unit,
) {
    var playShimmer by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1300)
        playShimmer = false
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(32.dp))
            .clearAndSetSemantics { contentDescription = "bp_add_credit_hero" }
            .clickable(onClick = onClick)
            .greenShimmer(playShimmer),
        color = Color.Transparent,
        shape = RoundedCornerShape(32.dp),
        shadowElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(HeroGradientStart, HeroGradientEnd),
                        start = Offset.Zero,
                        end = Offset.Infinite,
                    ),
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                    Text(
                        text = "Добавить кредит",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                androidx.compose.material3.Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun Modifier.greenShimmer(
    visible: Boolean,
): Modifier {
    if (!visible) return this

    val transition = rememberInfiniteTransition(label = "green_shimmer")
    val shift by transition.animateFloat(
        initialValue = -400f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450),
        ),
        label = "green_shimmer_shift",
    )

    return drawWithCache {
        val brush = Brush.linearGradient(
            colors = listOf(
                ShimmerStart.copy(alpha = 0.35f),
                ShimmerCenter.copy(alpha = 0.65f),
                ShimmerStart.copy(alpha = 0.35f),
            ),
            start = Offset(shift, 0f),
            end = Offset(shift + size.width, size.height),
        )
        onDrawWithContent {
            drawContent()
            drawRect(brush = brush)
        }
    }
}
