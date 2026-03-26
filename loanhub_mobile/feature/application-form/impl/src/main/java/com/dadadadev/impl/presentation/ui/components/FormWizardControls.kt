package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage

@Composable
fun FormBottomActions(
    canGoNext: Boolean,
    canSubmit: Boolean,
    isPreviewPage: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Назад")
        }
        Button(
            onClick = if (isPreviewPage) onSubmit else onNext,
            enabled = if (isPreviewPage) canSubmit else canGoNext,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(if (isPreviewPage) "Отправить" else "Далее")
        }
    }
}

@Composable
fun FormStepsWizard(
    pages: List<FormPage>,
    current: Int,
    values: Map<FieldKey, String>,
    errors: Map<FieldKey, String?>,
    modifier: Modifier = Modifier,
) {
    if (pages.size <= 1) return

    val density = LocalDensity.current
    var infoCardHeightPx by remember { mutableIntStateOf(0) }
    val infoCardHeight by remember(infoCardHeightPx) {
        derivedStateOf { with(density) { infoCardHeightPx.toDp() }.coerceAtLeast(1.dp) }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            val rawWizardHeight = (((pages.size - 1) * 40) + 22).dp
            val wizardHeight = maxOf(rawWizardHeight, infoCardHeight.coerceAtLeast(96.dp))
            val maxInfoOffset = (wizardHeight - infoCardHeight).coerceAtLeast(0.dp)
            val rawInfoOffset = (current * 40).dp
            val targetInfoOffset = rawInfoOffset.coerceAtMost(maxInfoOffset)
            val infoOffset by animateDpAsState(
                targetValue = targetInfoOffset,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "wizard_info_offset",
            )

            Column(
                modifier = Modifier.padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                pages.forEachIndexed { index, _ ->
                    StepDot(
                        isCurrent = index == current,
                        isCompleted = index < current,
                    )
                    if (index != pages.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(wizardHeight),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset {
                            IntOffset(
                                x = 0,
                                y = infoOffset.roundToPx(),
                            )
                        }
                        .onSizeChanged { infoCardHeightPx = it.height },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                    ),
                ) {
                    AnimatedContent(
                        targetState = current,
                        transitionSpec = {
                            (fadeIn(tween(190)) + slideInVertically(
                                animationSpec = tween(190),
                                initialOffsetY = { it / 4 },
                            )) togetherWith (fadeOut(tween(120)) + slideOutVertically(
                                animationSpec = tween(120),
                                targetOffsetY = { -it / 5 },
                            ))
                        },
                        label = "wizard_step_meta",
                    ) { index ->
                        val page = pages[index]
                        val fieldsTotal = page.fields.size.coerceAtLeast(1)
                        val fieldsFilled = page.fields.count { values[it.key].orEmpty().isNotBlank() }
                        val fieldsWithError = page.fields.count { !errors[it.key].isNullOrBlank() }

                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Шаг ${index + 1} из ${pages.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (fieldsWithError > 0) {
                                    "Ошибок в полях: $fieldsWithError"
                                } else {
                                    "Заполнено: $fieldsFilled / $fieldsTotal"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (fieldsWithError > 0) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDot(
    isCurrent: Boolean,
    isCompleted: Boolean,
) {
    val centerSize by animateDpAsState(
        targetValue = when {
            isCurrent -> 10.dp
            isCompleted -> 9.dp
            else -> 8.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "step_dot_size",
    )
    val centerColor = when {
        isCurrent -> MaterialTheme.colorScheme.primary
        isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface
    }

    Box(
        modifier = Modifier
            .size(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        width = 1.6.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        shape = CircleShape,
                    ),
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                        shape = CircleShape,
                    ),
            )
        }

        Box(
            modifier = Modifier
                .size(centerSize)
                .clip(CircleShape)
                .background(centerColor),
        )
    }
}
