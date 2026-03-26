package com.dadadadev.api.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dadadadev.designsystem.components.shimmer

/**
 * Переиспользуемый скаффолд для экранов предпросмотра/просмотра заявки.
 *
 * [pages]          — основная таблица (одинакова везде)
 * [bottomContent]  — слот: кнопка "Отправить" / сводная таблица / null
 */
@Composable
fun PreviewScaffold(
    pages: List<PreviewPage>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    bottomContent: (@Composable () -> Unit)? = null,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(pages, key = { it.title }) { page ->
            PreviewPageCard(page = page)
        }

        // Слот для доп. контента снизу
        if (bottomContent != null) {
            item(key = "bottom_content") {
                bottomContent()
            }
        }
    }
}

// ─── Card ─────────────────────────────────────────────────────────────────────

@Composable
fun PreviewPageCard(page: PreviewPage) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = colorScheme.surfaceContainer),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column {
            Surface(
                color = colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.extraLarge.copy(
                    bottomStart = androidx.compose.foundation.shape.ZeroCornerSize,
                    bottomEnd = androidx.compose.foundation.shape.ZeroCornerSize,
                ),
            ) {
                Text(
                    text = page.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer,
                )
            }

            page.rows.forEachIndexed { index, row ->
                PreviewTableRow(
                    row = row,
                    isLast = index == page.rows.lastIndex,
                )
            }
        }
    }
}

// ─── Row ──────────────────────────────────────────────────────────────────────

@Composable
fun PreviewTableRow(row: PreviewRow, isLast: Boolean) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = row.label,
                modifier = Modifier.weight(0.45f),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Text(
                text = row.value,
                modifier = Modifier.weight(0.55f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = when (row.highlight) {
                    HighlightColor.GREEN  -> Color(0xFF2E7D32)
                    HighlightColor.YELLOW -> Color(0xFFF9A825)
                    HighlightColor.RED    -> colorScheme.error
                    null                  -> colorScheme.onSurface
                },
            )
        }
        if (row.isConverting && row.isMoney) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            ) {
                Spacer(modifier = Modifier.weight(0.45f))
                Box(
                    modifier = Modifier
                        .weight(0.55f)
                        .height(12.dp)
                        .shimmer(cornerRadius = 6.dp),
                )
            }
        }
        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
        }
    }
}
