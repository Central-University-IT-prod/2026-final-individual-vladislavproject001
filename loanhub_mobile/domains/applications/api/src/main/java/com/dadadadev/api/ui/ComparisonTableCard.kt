package com.dadadadev.api.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadadadev.api.domain.repository.ApplicationComparisonTable
import com.dadadadev.common.ui.formatters.formatAsApplicationDate

@Composable
fun ComparisonTableCard(table: ApplicationComparisonTable) {
    val scrollState = rememberScrollState()
    val columnWidth = 150.dp // Увеличил ширину колонки для текста
    val labelWidth = 140.dp
    val rowHeight = 80.dp // Увеличил высоту строки с 56.dp до 80.dp для 3 строк текста
    val headerHeight = 72.dp // Увеличил высоту шапки

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.extraLarge.copy(
                    bottomStart = androidx.compose.foundation.shape.ZeroCornerSize,
                    bottomEnd = androidx.compose.foundation.shape.ZeroCornerSize,
                ),
                shadowElevation = 2.dp,
            ) {
                Text(
                    text = "Сравнение с другими заявками",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            // Сама таблица с горизонтальным скроллом
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(vertical = 12.dp)
            ) {
                // Первый столбец - названия метрик
                Column(modifier = Modifier.width(labelWidth)) {
                    // Пустая ячейка для шапки (где даты)
                    Box(
                        modifier = Modifier
                            .height(headerHeight)
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(topStart = 12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(topStart = 12.dp)
                            )
                    )

                    table.rows.forEachIndexed { index, row ->
                        val isLastRow = index == table.rows.lastIndex
                        Box(
                            modifier = Modifier
                                .height(rowHeight)
                                .fillMaxWidth()
                                .background(
                                    color = if (index % 2 == 0)
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = if (isLastRow)
                                        RoundedCornerShape(bottomStart = 12.dp)
                                    else RoundedCornerShape(0.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp), // Добавил вертикальные отступы
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 3, // Ограничиваем до 3 строк
                                minLines = 1, // Минимум 1 строка
                                lineHeight = 20.sp, // Явно задаем высоту строки
                            )
                        }
                    }
                }

                // Столбцы заявок
                table.columns.forEachIndexed { columnIndex, summary ->
                    Column(modifier = Modifier.width(columnWidth)) {
                        // Шапка столбца - дата создания
                        Box(
                            modifier = Modifier
                                .height(headerHeight)
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = if (columnIndex == 0)
                                        RoundedCornerShape(topEnd = 12.dp)
                                    else RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    shape = if (columnIndex == 0)
                                        RoundedCornerShape(topEnd = 12.dp)
                                    else RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Заявка ${columnIndex + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = summary.createdAt.formatAsApplicationDate(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    maxLines = 2, // Дата может быть длинной
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        // Значения ячеек для этой заявки
                        table.rows.forEachIndexed { rowIndex, row ->
                            val isLastRow = rowIndex == table.rows.lastIndex
                            val cell = row.cells.find { it.applicationId == summary.id }

                            val backgroundColor = if (cell?.isDifferent == true) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else if (rowIndex % 2 == 0) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                            } else {
                                Color.Transparent
                            }

                            Box(
                                modifier = Modifier
                                    .height(rowHeight)
                                    .fillMaxWidth()
                                    .background(backgroundColor)
                                    .border(
                                        width = if (cell?.isDifferent == true) 2.dp else 1.dp,
                                        color = if (cell?.isDifferent == true)
                                            MaterialTheme.colorScheme.tertiary
                                        else
                                            MaterialTheme.colorScheme.outlineVariant,
                                        shape = if (isLastRow && columnIndex == table.columns.lastIndex)
                                            RoundedCornerShape(bottomEnd = 12.dp)
                                        else if (isLastRow && columnIndex == 0)
                                            RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 12.dp)
                                        else RoundedCornerShape(0.dp)
                                    )
                                    .clip(
                                        if (cell?.isDifferent == true)
                                            RoundedCornerShape(8.dp)
                                        else RoundedCornerShape(0.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 8.dp), // Увеличил вертикальные отступы
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cell?.displayValue ?: "—",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (cell?.isDifferent == true)
                                        FontWeight.Bold
                                    else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (cell?.isDifferent == true)
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurface,
                                    maxLines = 3, // Поддержка до 3 строк
                                    minLines = 1,
                                    lineHeight = 20.sp, // Явно задаем высоту строки для consistent отображения
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
