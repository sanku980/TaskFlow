package com.example.taskflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// One of the four stat cards (Total / Completed / Pending / High Priority)
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            value,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The donut chart in "Tasks Overview"
@Composable
fun DonutChart(
    completed: Int,
    pending: Int,
    inProgress: Int,
    modifier: Modifier = Modifier
) {
    val total = (completed + pending + inProgress).coerceAtLeast(1)
    val green  = MaterialTheme.colorScheme.primary
    val amber  = Color(0xFFF59E0B)
    val orange = Color(0xFFF97316)

    val segments = listOf(
        completed to green,
        pending to amber,
        inProgress to orange
    )

    Canvas(modifier = modifier.size(120.dp)) {
        val stroke = 22f
        val diameter = size.minDimension - stroke
        val topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
        val arcSize = Size(diameter, diameter)

        var startAngle = -90f
        segments.forEach { (count, color) ->
            if (count > 0) {
                val sweep = 360f * count / total
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep - 4f,   // small gap between segments
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }
        }
    }
}

// A single legend row next to the donut (colored dot + label + count + percent)
@Composable
fun LegendRow(color: Color, label: String, count: Int, percent: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(
            "$count",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(6.dp))
        Text("($percent%)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}