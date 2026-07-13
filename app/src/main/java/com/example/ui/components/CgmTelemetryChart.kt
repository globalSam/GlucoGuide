package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.GlucoseEntry
import com.example.ui.theme.*

@Composable
fun CgmTelemetryChart(
    glucoseEntries: List<GlucoseEntry>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), shape = MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        if (glucoseEntries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No readings to map. Enter blood glucose logs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Display grid and draw telemetry line
            val sortedEntries = glucoseEntries.sortedBy { it.timestamp }
            
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        // Glucose bounds to plot: 40 to 250 mg/dL
                        val minGlucose = 40f
                        val maxGlucose = 250f
                        val glucoseRange = maxGlucose - minGlucose

                        fun getX(index: Int, total: Int): Float {
                            if (total <= 1) return width / 2f
                            return index * (width / (total - 1))
                        }

                        fun getY(glucose: Float): Float {
                            val clamped = glucose.coerceIn(minGlucose, maxGlucose)
                            val ratio = (clamped - minGlucose) / glucoseRange
                            return height - (ratio * height) // Inverted since 0,0 is top-left
                        }

                        // 1. Draw Target Range Zone (70 - 140 mg/dL)
                        val targetLowY = getY(70f)
                        val targetHighY = getY(140f)
                        drawRect(
                            color = NormalGlucose.copy(alpha = 0.08f),
                            topLeft = Offset(0f, targetHighY),
                            size = androidx.compose.ui.geometry.Size(width, targetLowY - targetHighY)
                        )

                        // 2. Draw horizontal gridlines (70, 140, 200 mg/dL)
                        val gridlines = listOf(70f, 140f, 200f)
                        gridlines.forEach { valY ->
                            val y = getY(valY)
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.3f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                        }

                        // 3. Draw Telemetry Trend Curve/Line
                        if (sortedEntries.size > 1) {
                            val path = Path().apply {
                                val firstY = getY(sortedEntries[0].reading)
                                moveTo(getX(0, sortedEntries.size), firstY)
                                sortedEntries.forEachIndexed { index, entry ->
                                    if (index > 0) {
                                        val x = getX(index, sortedEntries.size)
                                        val y = getY(entry.reading)
                                        lineTo(x, y)
                                    }
                                }
                            }
                            drawPath(
                                path = path,
                                color = ChartLineColor,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }

                        // 4. Draw reading nodes
                        sortedEntries.forEachIndexed { index, entry ->
                            val x = getX(index, sortedEntries.size)
                            val y = getY(entry.reading)
                            val nodeColor = when {
                                entry.reading < 70f -> LowGlucose
                                entry.reading <= 140f -> NormalGlucose
                                entry.reading <= 180f -> ElevatedGlucose
                                else -> DangerGlucose
                            }

                            // Outline glow
                            drawCircle(
                                color = Color.White,
                                radius = 6.dp.toPx(),
                                center = Offset(x, y)
                            )
                            // Outer color node
                            drawCircle(
                                color = nodeColor,
                                radius = 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
                
                // Bottom Legends
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem("Low (<70)", LowGlucose)
                    LegendItem("Target (70-140)", NormalGlucose)
                    LegendItem("High (140-180)", ElevatedGlucose)
                    LegendItem("Danger (>180)", DangerGlucose)
                }
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, shape = androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
