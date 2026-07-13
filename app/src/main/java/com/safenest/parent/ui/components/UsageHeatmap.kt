package com.safenest.parent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.parent.ui.theme.Primary
import com.safenest.parent.ui.theme.TextSecondary

private val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val hourLabels = listOf("0h", "6h", "12h", "18h")
private val hourLabelPositions = listOf(0, 6, 12, 18)

@Composable
fun UsageHeatmap(
    data: Array<IntArray>,
    modifier: Modifier = Modifier
) {
    val maxValue = data.maxOfOrNull { row -> row.maxOrNull() ?: 0 } ?: 1
    val effectiveMax = if (maxValue == 0) 1 else maxValue
    val cellSize = 14.dp
    val cellShape = RoundedCornerShape(2.dp)
    val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier) {
        // Hour labels row
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            // Spacer for day label column
            Spacer(modifier = Modifier.width(32.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in hourLabelPositions.indices) {
                    val hourIndex = hourLabelPositions[i]
                    Box(
                        modifier = Modifier.width(cellSize * (24 / hourLabelPositions.size)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = hourLabels[i],
                            color = MaterialTheme.colorScheme.outline,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Grid rows
        for (dayIndex in 0 until 7) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 1.dp)
            ) {
                // Day label
                Text(
                    text = dayLabels[dayIndex],
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.width(32.dp),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Hour cells
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (hourIndex in 0 until 24) {
                        val seconds = if (dayIndex < data.size && hourIndex < data[dayIndex].size) {
                            data[dayIndex][hourIndex]
                        } else {
                            0
                        }

                        val alpha = if (seconds > 0) {
                            (seconds.toFloat() / effectiveMax).coerceIn(0.15f, 1.0f)
                        } else {
                            0f
                        }

                        val cellColor = if (seconds > 0) {
                            Primary.copy(alpha = alpha)
                        } else {
                            emptyCellColor
                        }

                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .clip(cellShape)
                                .background(cellColor)
                                .border(
                                    width = 0.5.dp,
                                    color = emptyCellColor.copy(alpha = 0.5f),
                                    shape = cellShape
                                )
                        )
                    }
                }
            }
        }

        // Legend
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.padding(start = 36.dp)
        ) {
            Text(
                text = "Less",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            for (level in listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)) {
                val color = if (level == 0f) emptyCellColor else Primary.copy(alpha = level)
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(cellShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "More",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 9.sp
            )
        }
    }
}
