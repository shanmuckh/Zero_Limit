package com.example.me_vs_me.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.me_vs_me.R
import com.example.me_vs_me.ui.theme.PrimaryPurple
import com.example.me_vs_me.ui.theme.SurfaceMedium
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun HeaderSection(
    targetDateMs: Long?,
    onTargetGoalClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    var showQuoteDialog by remember { mutableStateOf(false) }

    val daysLeft = targetDateMs?.let { ms ->
        val target = java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, target).toInt().coerceAtLeast(0)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PrimaryPurple.copy(alpha = 0.15f))
                .clickable { onTargetGoalClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (daysLeft != null) "$daysLeft DAYS LEFT TO GOAL" else "SET YOUR GOAL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = PrimaryPurple
                )
                if (targetDateMs != null) {
                    val date = java.time.Instant.ofEpochMilli(targetDateMs)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    Text(
                        text = "Target: ${date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryPurple.copy(alpha = 0.7f)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNotificationClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .clickable { showQuoteDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    // Updated to use ic_skull_foreground (rasterized asset) because 
                    // painterResource does not support adaptive-icon XML (ic_skull.xml).
                    Icon(
                        painter = painterResource(id = R.mipmap.ic_skull_foreground),
                        contentDescription = "Zero Limit Logo",
                        tint = Color.Unspecified, // Keep original colors
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }

    if (showQuoteDialog) {
        AlertDialog(
            onDismissRequest = { showQuoteDialog = false },
            confirmButton = {
                TextButton(onClick = { showQuoteDialog = false }) {
                    Text("Respect", color = PrimaryPurple)
                }
            },
            title = { Text("Zero Limit", color = PrimaryPurple) },
            text = {
                Text(
                    "We all saw Superman with all his powers and still chose to be Batman. That's how deep the pain runs.",
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )
            },
            containerColor = SurfaceMedium,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
