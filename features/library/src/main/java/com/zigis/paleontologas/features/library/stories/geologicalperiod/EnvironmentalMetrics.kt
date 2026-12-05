package com.zigis.paleontologas.features.library.stories.geologicalperiod

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zigis.paleontologas.core.ui.theme.ApplicationTheme
import com.zigis.paleontologas.features.library.R
import com.zigis.paleontologas.features.library.data.PeriodCharacteristics
import java.text.DecimalFormat
import kotlin.math.abs

private enum class EnvironmentalMetric(
    @StringRes val title: Int,
    @StringRes val shortTitle: Int,
    val unit: String,
    val accent: Color,
    val bands: List<Pair<Double, Color>>
) {
    GLOBAL(
        R.string.global_mean_temperature,
        R.string.global_mean_temperature_short,
        "°C",
        Color(0xFFFF9800),
        listOf(45.0 to Color.Red, 26.0 to Color(0xFFFF9800), 18.0 to Color.Yellow, 10.0 to Color(0xFF4CAF50), 1.0 to Color.Cyan)
    ),
    SEA(
        R.string.tropical_sea_surface_temperature,
        R.string.tropical_sea_surface_temperature_short,
        "°C",
        Color.Cyan,
        listOf(40.0 to Color.Red, 32.0 to Color(0xFFFF9800), 26.0 to Color.Yellow, 18.0 to Color(0xFF4CAF50), 10.0 to Color.Cyan)
    ),
    OXYGEN(
        R.string.atmospheric_oxygen,
        R.string.atmospheric_oxygen_short,
        "%",
        Color(0xFF4CAF50),
        listOf(27.0 to Color.Blue, 23.0 to Color.Cyan, 17.0 to Color(0xFF4CAF50), 10.0 to Color.Yellow, 2.0 to Color(0xFFFF9800), 0.0 to Color.Red)
    )
}

private data class MetricSegment(val start: Double, val end: Double, val values: List<Double>) {
    val duration: Double get() = abs(start - end)
}

private data class MetricSample(val position: Float, val value: Double)

@Composable
fun EnvironmentalMetrics(
    timeScale: String,
    characteristics: List<PeriodCharacteristics>,
    modifier: Modifier = Modifier
) {
    var metric by remember { mutableStateOf(EnvironmentalMetric.GLOBAL) }
    val segments = remember(metric, characteristics) {
        characteristics.map { part ->
            MetricSegment(
                part.startInMillionYears,
                part.endInMillionYears,
                when (metric) {
                    EnvironmentalMetric.GLOBAL -> part.globalMeanTemperature
                    EnvironmentalMetric.SEA -> part.tropicalSeaSurfaceTemperature
                    EnvironmentalMetric.OXYGEN -> part.atmosphericOxygen
                }
            )
        }
    }
    val populated = segments.filter { it.values.isNotEmpty() }
    val values = populated.flatMap { it.values }
    val duration = populated.sumOf { it.duration }
    val average = if (duration > 0) {
        populated.sumOf { it.values.trapezoidalAverage() * it.duration } / duration
    } else values.trapezoidalAverage()
    val dataMinimum = values.minOrNull()
    val dataMaximum = values.maxOrNull()
    val yAxisMinimum = when {
        metric == EnvironmentalMetric.OXYGEN -> 0.0
        dataMinimum != null && dataMinimum > 0 -> 0.0
        else -> null
    }
    val yAxisMaximum = when {
        metric == EnvironmentalMetric.OXYGEN -> null
        dataMaximum != null && dataMaximum < 35 -> 35.0
        else -> null
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFE8EDF2))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EnvironmentalMetric.entries.forEach { option ->
                val isSelected = option == metric
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable(role = Role.Tab) { metric = option }
                        .semantics {
                            selected = isSelected
                            role = Role.Tab
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(option.shortTitle),
                        color = if (isSelected) ApplicationTheme.colors.contentText else Color(0xFF4F5F7A),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.width(20.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(metric.accent))
            Text(stringResource(metric.title), color = ApplicationTheme.colors.contentText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(R.string.average, average, metric.unit, Modifier.weight(1f))
            MetricCard(R.string.lowest, values.minOrNull() ?: 0.0, metric.unit, Modifier.weight(1f))
            MetricCard(R.string.highest, values.maxOrNull() ?: 0.0, metric.unit, Modifier.weight(1f))
        }

        PeriodMetricPlot(
            title = stringResource(metric.title),
            unit = metric.unit,
            timeScale = timeScale,
            segments = segments,
            colorBands = metric.bands,
            yAxisMinimum = yAxisMinimum,
            yAxisMaximum = yAxisMaximum,
            emptyRangeLabel = if (metric == EnvironmentalMetric.SEA) stringResource(R.string.water_in_vaporized_state) else null
        )
    }
}

@Composable
private fun MetricCard(@StringRes title: Int, value: Double, unit: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F5F9))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(title), color = Color(0xFF4F5F7A), fontSize = 13.sp, maxLines = 1)
        Text("${formatNumber(value)} $unit", color = ApplicationTheme.colors.contentText, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun PeriodMetricPlot(
    title: String,
    unit: String,
    timeScale: String,
    segments: List<MetricSegment>,
    colorBands: List<Pair<Double, Color>>,
    yAxisMinimum: Double?,
    yAxisMaximum: Double?,
    emptyRangeLabel: String?
) {
    val samples = remember(segments) { createSamples(segments) }
    if (samples.size < 2) return

    val values = samples.map { it.value }
    val minimum = yAxisMinimum ?: values.min()
    val maximum = yAxisMaximum ?: values.max()
    val bounds = timeScale.split('-', limit = 2).let { it.first() to (it.getOrNull(1) ?: it.first()) }
    var animate by remember(segments) { mutableStateOf(false) }
    val progress by animateFloatAsState(if (animate) 1f else 0f, tween(1200), label = "metric draw")
    LaunchedEffect(segments) { animate = true }
    val accessibility = "$title, ${formatValue(samples.first().value, unit)} at ${bounds.first} Ma, ${formatValue(samples.last().value, unit)} at ${bounds.second} Ma"
    val themeTextColor = ApplicationTheme.colors.contentText

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F5F9))
            .semantics { contentDescription = accessibility }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val left = 48.dp.toPx()
            val right = 12.dp.toPx()
            val top = 18.dp.toPx()
            val bottom = 28.dp.toPx()
            val plotWidth = size.width - left - right
            val plotHeight = size.height - top - bottom
            val range = (maximum - minimum).coerceAtLeast(1.0)
            val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 5.dp.toPx()))

            listOf(0f, .5f, 1f).forEach { fraction ->
                val y = top + plotHeight * fraction
                drawLine(themeTextColor.copy(alpha = .12f), Offset(left, y), Offset(size.width - right, y), 1.dp.toPx(), pathEffect = dash)
            }
            listOf(1f / 3f, 2f / 3f).forEach { fraction ->
                val x = left + plotWidth * fraction
                drawLine(themeTextColor.copy(alpha = .12f), Offset(x, top - 8.dp.toPx()), Offset(x, size.height - bottom + 8.dp.toPx()), 1.dp.toPx(), pathEffect = dash)
            }

            val points = samples.map { sample ->
                Offset(
                    left + plotWidth * sample.position,
                    top + plotHeight * (1f - ((sample.value - minimum) / range).toFloat())
                )
            }
            val linePath = smoothPath(points)
            val area = smoothPath(points).apply {
                lineTo(points.last().x, size.height - bottom)
                lineTo(points.first().x, size.height - bottom)
                close()
            }
            val gradientStops = metricGradientStops(maximum, minimum, colorBands)
            clipRect(right = size.width * progress) {
                drawPath(area, Brush.verticalGradient(listOf(Color(0x6B6B94B8), Color(0x1F6B94B8)), top, size.height - bottom))
                drawPath(
                    linePath,
                    Brush.verticalGradient(colorStops = gradientStops, startY = top, endY = size.height - bottom),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Text(formatValue(maximum, unit), color = Color(0xFF4F5F7A), fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp, top = 8.dp))
        Text(formatValue(minimum, unit), color = Color(0xFF4F5F7A), fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 22.dp))

        val total = segments.sumOf { it.duration }
        if (emptyRangeLabel != null && total > 0) {
            val leading = segments.takeWhile { it.values.isEmpty() }.sumOf { it.duration } / total
            val trailing = segments.asReversed().takeWhile { it.values.isEmpty() }.sumOf { it.duration } / total
            if (leading > 0 || trailing > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 48.dp, end = 12.dp).align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leading > 0) Text(emptyRangeLabel, Modifier.weight(leading.toFloat()), color = Color(0xFF4F5F7A), fontSize = 12.sp, textAlign = TextAlign.Center)
                    val middle = (1.0 - leading - trailing).coerceAtLeast(0.0)
                    if (middle > 0) Box(Modifier.weight(middle.toFloat()))
                    if (trailing > 0) Text(emptyRangeLabel, Modifier.weight(trailing.toFloat()), color = Color(0xFF4F5F7A), fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(start = 48.dp, end = 12.dp, bottom = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            timelineLabels(bounds.first, bounds.second).forEach { Text(it, color = Color(0xFF4F5F7A), fontSize = 10.sp) }
        }
    }
}

private fun createSamples(segments: List<MetricSegment>): List<MetricSample> {
    val totalDuration = segments.sumOf { it.duration }
    if (totalDuration <= 0) return emptyList()
    var elapsed = 0.0
    val result = mutableListOf<MetricSample>()
    segments.forEach { segment ->
        val duration = segment.duration / totalDuration
        segment.values.forEachIndexed { index, value ->
            val fraction = if (segment.values.size > 1) index.toDouble() / (segment.values.size - 1) else .5
            val position = (elapsed + duration * fraction).toFloat()
            if (result.lastOrNull()?.let { abs(it.position - position) < .000001 } == true) {
                val old = result.removeAt(result.lastIndex)
                result += MetricSample(position, (old.value + value) / 2)
            } else result += MetricSample(position, value)
        }
        elapsed += duration
    }
    return result
}

private fun smoothPath(points: List<Offset>): Path = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val previous = points[index - 1]
        val current = points[index]
        val control = (current.x - previous.x) * .42f
        cubicTo(previous.x + control, previous.y, current.x - control, current.y, current.x, current.y)
    }
}

private fun metricGradientStops(maximum: Double, minimum: Double, bands: List<Pair<Double, Color>>): Array<Pair<Float, Color>> {
    if (maximum <= minimum) return arrayOf(0f to colorFor(maximum, bands), 1f to colorFor(minimum, bands))
    val stops = mutableListOf(0f to colorFor(maximum, bands))
    bands.sortedByDescending { it.first }.forEach { (threshold, _) ->
        if (threshold in (minimum + .0001)..<maximum) {
            val upper = (threshold + 2).coerceAtMost(maximum)
            val lower = (threshold - 2).coerceAtLeast(minimum)
            stops += ((maximum - upper) / (maximum - minimum)).toFloat() to colorFor(threshold + .001, bands)
            stops += ((maximum - lower) / (maximum - minimum)).toFloat() to colorFor(threshold - .001, bands)
        }
    }
    stops += 1f to colorFor(minimum, bands)
    return stops.sortedBy { it.first }.toTypedArray()
}

private fun colorFor(value: Double, bands: List<Pair<Double, Color>>): Color =
    bands.sortedByDescending { it.first }.firstOrNull { value >= it.first }?.second ?: Color.Blue

private fun List<Double>.trapezoidalAverage(): Double = when (size) {
    0 -> 0.0
    1 -> first()
    else -> zipWithNext { a, b -> (a + b) / 2 }.average()
}

private fun timelineLabels(start: String, end: String): List<String> {
    val startValue = start.toDoubleOrNull()
    val endValue = end.toDoubleOrNull()
    if (startValue == null || endValue == null) return listOf("$start Ma", "$end Ma")
    return listOf(0.0, 1.0 / 3.0, 2.0 / 3.0, 1.0).map { fraction ->
        "${formatTime(startValue + (endValue - startValue) * fraction)} Ma"
    }
}

private fun formatTime(value: Double): String = when {
    value > 1000 -> DecimalFormat("0").format(value)
    value > 10 -> DecimalFormat("0.#").format(value)
    else -> DecimalFormat("0.##").format(value)
}

private fun formatValue(value: Double, unit: String) = "${formatNumber(value)} $unit"
private fun formatNumber(value: Double) = DecimalFormat("0.#").format(value)
