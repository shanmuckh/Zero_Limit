package com.example.me_vs_me.ui.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.me_vs_me.ui.theme.PrimaryPurple
import com.example.me_vs_me.ui.theme.SurfaceMedium

@Composable
fun DisciplineGraph(
    dailyCompletion: Map<Int, Float>,
    daysInMonth: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceMedium)
            .padding(16.dp)
    ) {
        Text(
            text = "DISCIPLINE",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(top = 16.dp)
        ) {
            val width = size.width
            val height = size.height
            val days = (1..daysInMonth).toList()
            if (days.isEmpty()) return@Canvas

            val maxY = 100f
            val stepX = width / (days.size - 1).coerceAtLeast(1)

            val path = Path()
            val fillPath = Path()

            days.forEachIndexed { i, day ->
                val pct = dailyCompletion[day] ?: 0f
                val x = i * stepX
                val y = height - (pct / maxY * height)

                if (i == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            if (days.isNotEmpty()) {
                fillPath.lineTo((days.size - 1) * stepX, height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PrimaryPurple.copy(alpha = 0.3f),
                            PrimaryPurple.copy(alpha = 0f)
                        )
                    )
                )
                drawPath(
                    path = path,
                    color = PrimaryPurple,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
