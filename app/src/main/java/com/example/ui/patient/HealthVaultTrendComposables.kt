package com.example.ui.patient

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiLabTrendAnalysisResult
import com.example.data.model.ParameterTrend
import com.example.data.model.TrendDataPoint

@Composable
fun HealthVaultTrendDashboard(
    isAnalyzing: Boolean,
    trendResult: AiLabTrendAnalysisResult?,
    onReAnalyzeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (trendResult == null && isAnalyzing) {
        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color(0xFF4F46E5))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Analyzing historical Vault lab reports with Gemini AI...", color = Color.White, fontSize = 13.sp)
            }
        }
        return
    }

    if (trendResult == null) return

    var selectedParamIndex by remember { mutableStateOf(0) }
    val selectedTrend = trendResult.parameterTrends.getOrNull(selectedParamIndex) ?: trendResult.parameterTrends.firstOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4F46E5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Trend",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text("AI Vault Health Trends", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                            Text(trendResult.timeRangeCovered, fontSize = 11.sp, color = Color(0xFFA5F3FC))
                        }
                    }

                    IconButton(
                        onClick = onReAnalyzeClick,
                        modifier = Modifier.testTag("reanalyze_trends_button")
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Re-analyze", tint = Color.White)
                        }
                    }
                }

                // Trajectory Status Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFB91C1C).copy(alpha = 0.25f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = "Alert", tint = Color(0xFFFCA5A5), modifier = Modifier.size(22.dp))
                        Text(
                            text = trendResult.overallHealthTrajectory,
                            color = Color(0xFFFEE2E2),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                Text(
                    text = trendResult.executiveSummary,
                    color = Color(0xFFE2E2E6),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Flagged Significant Changes Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFE0E2EC))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(20.dp))
                    Text("Flagged Significant Changes & Patterns", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))
                }

                trendResult.flaggedChanges.forEach { flag ->
                    val isCritical = flag.contains("CRITICAL") || flag.contains("🚨")
                    val isWarning = flag.contains("GLYCEMIC") || flag.contains("⚠️") || flag.contains("ANEMIA") || flag.contains("LIPID")
                    val bgColor = if (isCritical) Color(0xFFFEF2F2) else if (isWarning) Color(0xFFFFFBEB) else Color(0xFFF0FDF4)
                    val borderColor = if (isCritical) Color(0xFFFECACA) else if (isWarning) Color(0xFFFDE68A) else Color(0xFFBBF7D0)
                    val textColor = if (isCritical) Color(0xFF991B1B) else if (isWarning) Color(0xFF92400E) else Color(0xFF166534)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = flag,
                            color = textColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Parameter Trend Graph Card
        if (selectedTrend != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E2EC))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Interactive Lab Metric Trends", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))

                    // Filter Chips Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        trendResult.parameterTrends.forEachIndexed { idx, trend ->
                            val isSelected = idx == selectedParamIndex
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedParamIndex = idx },
                                label = {
                                    Text(
                                        text = trend.parameterName.take(16),
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF4F46E5),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFF1F5F9),
                                    labelColor = Color(0xFF334155)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("trend_chip_${idx}")
                            )
                        }
                    }

                    // Current Selected Metric Detail Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF8FAFC))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(selectedTrend.parameterName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            Text("Normal Range: ${selectedTrend.referenceRange} ${selectedTrend.unit}", fontSize = 10.sp, color = Color(0xFF64748B))
                        }

                        val statusColor = when (selectedTrend.currentStatus) {
                            "RED" -> Color(0xFFEF4444)
                            "YELLOW" -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${selectedTrend.dataPoints.lastOrNull()?.valueDisplay ?: ""} (${selectedTrend.percentChange})",
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Custom Compose Canvas Line Chart
                    TrendLineChartCanvas(trend = selectedTrend)

                    // AI Insight Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEEF2FF))
                            .padding(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                            Text(
                                text = selectedTrend.aiInsight,
                                fontSize = 11.sp,
                                color = Color(0xFF1E1B4B),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Clinical Action Plan Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                    Text("AI Recommended Clinical Action Plan", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                }

                Text(
                    text = trendResult.clinicalActionPlan,
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun TrendLineChartCanvas(
    trend: ParameterTrend,
    modifier: Modifier = Modifier
) {
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }
    val dataPoints = trend.dataPoints
    if (dataPoints.isEmpty()) return

    val minVal = (dataPoints.minOf { it.value }.coerceAtMost(trend.normalMin) * 0.85).coerceAtLeast(0.0)
    val maxVal = (dataPoints.maxOf { it.value }.coerceAtLeast(trend.normalMax) * 1.15)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(dataPoints) {
                    detectTapGestures { offset ->
                        val width = size.width
                        val paddingX = 40.dp.toPx()
                        val chartWidth = width - (paddingX * 2)
                        val stepX = chartWidth / (dataPoints.size - 1).coerceAtLeast(1)

                        val tappedIndex = dataPoints.indices.minByOrNull { idx ->
                            val pointX = paddingX + idx * stepX
                            kotlin.math.abs(pointX - offset.x)
                        }
                        selectedPointIndex = tappedIndex
                    }
                }
                .testTag("trend_chart_canvas")
        ) {
            val width = size.width
            val height = size.height
            val paddingX = 40.dp.toPx()
            val paddingTop = 20.dp.toPx()
            val paddingBottom = 30.dp.toPx()

            val chartWidth = width - (paddingX * 2)
            val chartHeight = height - paddingTop - paddingBottom

            // 1. Draw Normal Reference Range Band
            val normMinY = paddingTop + chartHeight * (1.0f - ((trend.normalMin - minVal) / (maxVal - minVal)).toFloat())
            val normMaxY = paddingTop + chartHeight * (1.0f - ((trend.normalMax - minVal) / (maxVal - minVal)).toFloat())

            drawRect(
                color = Color(0xFF22C55E).copy(alpha = 0.10f),
                topLeft = Offset(paddingX, normMaxY.coerceAtLeast(paddingTop)),
                size = Size(chartWidth, (normMinY - normMaxY).coerceAtLeast(4f))
            )

            // Dashed reference lines
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.5f),
                start = Offset(paddingX, normMinY),
                end = Offset(paddingX + chartWidth, normMinY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = pathEffect
            )
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.5f),
                start = Offset(paddingX, normMaxY),
                end = Offset(paddingX + chartWidth, normMaxY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = pathEffect
            )

            // Horizontal Grid Lines
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val gridY = paddingTop + chartHeight * (i.toFloat() / gridSteps)
                drawLine(
                    color = Color(0xFFE2E8F0),
                    start = Offset(paddingX, gridY),
                    end = Offset(paddingX + chartWidth, gridY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Calculate point coordinates
            val stepX = chartWidth / (dataPoints.size - 1).coerceAtLeast(1)
            val points = dataPoints.mapIndexed { idx, dp ->
                val x = paddingX + idx * stepX
                val normValueRatio = ((dp.value - minVal) / (maxVal - minVal)).toFloat()
                val y = paddingTop + chartHeight * (1.0f - normValueRatio)
                Offset(x, y)
            }

            // Draw line connecting points
            val linePath = Path().apply {
                if (points.isNotEmpty()) {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        val p1 = points[i - 1]
                        val p2 = points[i]
                        val cx = (p1.x + p2.x) / 2
                        cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
                    }
                }
            }

            val lineColor = when (trend.currentStatus) {
                "RED" -> Color(0xFFEF4444)
                "YELLOW" -> Color(0xFFF59E0B)
                else -> Color(0xFF10B981)
            }

            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw data point dots
            points.forEachIndexed { idx, pt ->
                val dp = dataPoints[idx]
                val pointColor = when (dp.statusFlag) {
                    "RED" -> Color(0xFFEF4444)
                    "YELLOW" -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }

                val isSelected = selectedPointIndex == idx

                drawCircle(
                    color = pointColor,
                    radius = if (isSelected) 8.dp.toPx() else 5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = if (isSelected) 4.dp.toPx() else 2.5.dp.toPx(),
                    center = pt
                )

                // Draw Date Label below X axis
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#64748B")
                    textSize = 24f
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(
                    dp.date,
                    pt.x,
                    height - 6.dp.toPx(),
                    paint
                )
            }
        }

        // Tap Tooltip Display
        selectedPointIndex?.let { idx ->
            val point = dataPoints.getOrNull(idx)
            if (point != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Date: ${point.date}", color = Color.White, fontSize = 11.sp)
                        Text("Value: ${point.valueDisplay}", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Flag: ${point.statusFlag}", color = if (point.statusFlag == "RED") Color(0xFFFCA5A5) else Color(0xFF86EFAC), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
