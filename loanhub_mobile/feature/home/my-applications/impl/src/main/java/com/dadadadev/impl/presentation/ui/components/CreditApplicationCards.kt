package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.designsystem.components.CreditAssistantFormatButtons
import com.dadadadev.designsystem.components.CreditAssistantOutlinedActionButton

@Composable
fun CreditApplicationCard(
    summary: ApplicationSummary,
    isFileOperationInProgress: Boolean,
    onCardClick: () -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onDelete: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var showExportFormats by rememberSaveable(summary.id.raw) { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
        label = "credit_card_scale",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        onClick = onCardClick,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = summary.type.toApplicationIcon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = summary.type.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                CreditStatusChip(status = summary.status)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCell(
                    modifier = Modifier.weight(1f),
                    label = "Остаток",
                    value = summary.amount?.toFormattedMoney() ?: "—",
                )
                if (summary.status != ApplicationStatus.APPROVED) {
                    MetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Вероятность",
                        value = summary.approval.toApprovalLabel(),
                    )
                } else {
                    MetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Статус",
                        value = "Одобрена",
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CreditAssistantOutlinedActionButton(
                        text = "Экспорт",
                        modifier = Modifier.weight(1f),
                        onClick = { showExportFormats = !showExportFormats },
                        enabled = !isFileOperationInProgress,
                        leadingIcon = Icons.Outlined.FileDownload,
                    )
                    if (summary.status != ApplicationStatus.APPROVED) {
                        TextButton(
                            modifier = Modifier.weight(1f),
                            onClick = onDelete,
                            enabled = !isFileOperationInProgress,
                        ) {
                            Text("Удалить", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showExportFormats,
                    enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 3 },
                    exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 3 },
                ) {
                    CreditAssistantFormatButtons(
                        onJsonClick = onExportJson,
                        onCsvClick = onExportCsv,
                        enabled = !isFileOperationInProgress,
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCell(
    modifier: Modifier,
    label: String,
    value: String,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.merge(
                    TextStyle(fontFeatureSettings = "tnum"),
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CreditStatusChip(status: ApplicationStatus) {
    val (container, content) = when (status) {
        ApplicationStatus.DRAFT -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurfaceVariant
        ApplicationStatus.IMPORTED -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) to MaterialTheme.colorScheme.tertiary
        ApplicationStatus.SUBMITTED -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) to MaterialTheme.colorScheme.secondary
        ApplicationStatus.APPROVED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) to MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = container,
    ) {
        Text(
            text = status.title,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = content,
        )
    }
}
