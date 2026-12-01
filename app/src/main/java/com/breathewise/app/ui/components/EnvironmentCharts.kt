package com.breathewise.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.breathewise.app.repository.TimeFormatting
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import java.util.Locale

data class ChartPoint(
    val isoTime: String,
    val value: Double?
)

@Composable
fun HourlyLineChartCard(
    title: String,
    subtitle: String,
    unit: String,
    points: List<ChartPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val validPoints = remember(points) {
        points.mapIndexedNotNull { index, pt ->
            pt.value?.let { Triple(index, pt.isoTime, it) }
        }
    }

    BreatheCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (validPoints.size < 2) {
                Text(
                    text = "Not enough hourly points available from the API to plot this chart.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val modelProducer = remember { CartesianChartModelProducer() }
                val labels = remember(validPoints) {
                    points.map { TimeFormatting.formatHourLabel(it.isoTime) }
                }

                LaunchedEffect(validPoints) {
                    modelProducer.runTransaction {
                        lineSeries {
                            series(
                                x = validPoints.map { it.first.toDouble() },
                                y = validPoints.map { it.third }
                            )
                        }
                    }
                }

                val bottomFormatter = remember(labels) {
                    CartesianValueFormatter { _, value, _ ->
                        val idx = value.toInt()
                        labels.getOrElse(idx) { "" }
                    }
                }
                val startFormatter = remember(unit) {
                    CartesianValueFormatter { _, value, _ ->
                        val num = if (value % 1.0 == 0.0) {
                            value.toInt().toString()
                        } else {
                            String.format(Locale.US, "%.1f", value)
                        }
                        if (unit.isNotBlank()) "$num$unit" else num
                    }
                }

                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(
                            lineProvider = LineCartesianLayer.LineProvider.series(
                                LineCartesianLayer.rememberLine(
                                    fill = LineCartesianLayer.LineFill.single(fill(lineColor))
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(valueFormatter = startFormatter),
                        bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = bottomFormatter)
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
            }
        }
    }
}

@Composable
fun HourlyColumnChartCard(
    title: String,
    subtitle: String,
    unit: String,
    points: List<ChartPoint>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val validPoints = remember(points) {
        points.mapIndexedNotNull { index, pt ->
            pt.value?.let { Triple(index, pt.isoTime, it) }
        }
    }

    BreatheCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (validPoints.size < 2) {
                Text(
                    text = "Not enough hourly points available from the API to plot this chart.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val modelProducer = remember { CartesianChartModelProducer() }
                val labels = remember(validPoints) {
                    points.map { TimeFormatting.formatHourLabel(it.isoTime) }
                }

                LaunchedEffect(validPoints) {
                    modelProducer.runTransaction {
                        columnSeries {
                            series(
                                x = validPoints.map { it.first.toDouble() },
                                y = validPoints.map { it.third }
                            )
                        }
                    }
                }

                val bottomFormatter = remember(labels) {
                    CartesianValueFormatter { _, value, _ ->
                        val idx = value.toInt()
                        labels.getOrElse(idx) { "" }
                    }
                }
                val startFormatter = remember(unit) {
                    CartesianValueFormatter { _, value, _ ->
                        "${value.toInt()}$unit"
                    }
                }

                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberColumnCartesianLayer(
                            columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                                rememberLineComponent(
                                    fill = fill(barColor),
                                    thickness = 10.dp
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(valueFormatter = startFormatter),
                        bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = bottomFormatter)
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }
    }
}
