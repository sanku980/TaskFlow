package com.example.taskflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskflow.data.Priority
import com.example.taskflow.data.Task
import com.example.taskflow.data.TaskStatus
import com.example.taskflow.data.formatDueDate
import com.example.taskflow.ui.components.DonutChart
import com.example.taskflow.ui.components.LegendRow
import com.example.taskflow.ui.components.StatCard
import com.example.taskflow.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    tasks: List<Task>,
    userName: String = "John",
    onViewAllClick: () -> Unit = {}
) {
    val total      = tasks.size
    val completed  = tasks.count { it.status == TaskStatus.COMPLETED }
    val pending    = tasks.count { it.status == TaskStatus.PENDING }
    val inProgress = tasks.count { it.status == TaskStatus.IN_PROGRESS }
    val highPriority = tasks.count { it.priority == Priority.HIGH }

    fun pct(n: Int) = if (total == 0) 0 else (n * 100) / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Menu, contentDescription = "Menu",
                tint = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.width(16.dp))
            Text("Dashboard", fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.Notifications, contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(Modifier.height(12.dp))

        // Greeting
        Text("Hello, $userName 👋", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)
        Text("Here's your overview", fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(20.dp))

        // Stat cards — 2x2 grid
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Icons.AutoMirrored.Outlined.List, "Total Tasks", "$total", GreenPrimary,
                Modifier.weight(1f))
            StatCard(Icons.Outlined.CheckCircle, "Completed", "$completed", GreenPrimary,
                Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Icons.Outlined.DateRange, "Pending", "$pending", Color(0xFFF59E0B),
                Modifier.weight(1f))
            StatCard(Icons.Outlined.Warning, "High Priority", "$highPriority", Color(0xFFEF4444),
                Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        // Tasks Overview card (donut + legend)
        Text("Tasks Overview", fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DonutChart(completed, pending, inProgress)
            Spacer(Modifier.width(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendRow(GreenPrimary, "Completed", completed, pct(completed))
                LegendRow(Color(0xFFF59E0B), "Pending", pending, pct(pending))
                LegendRow(Color(0xFFF97316), "In Progress", inProgress, pct(inProgress))
            }
        }

        Spacer(Modifier.height(24.dp))

        // Upcoming Tasks header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming Tasks", fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.weight(1f))
            Text("View all", fontSize = 14.sp, color = GreenPrimary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onViewAllClick() })
        }
        Spacer(Modifier.height(12.dp))

        // Show the next 3 non-completed tasks, soonest first
        val upcoming = tasks
            .filter { it.status != TaskStatus.COMPLETED }
            .sortedBy { it.dueDate }
            .take(3)

        upcoming.forEach { task ->
            UpcomingTaskRow(task)
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun UpcomingTaskRow(task: Task) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GreenPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.DateRange, contentDescription = null,
                tint = GreenPrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface)
            Text(formatDueDate(task.dueDate), fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PriorityBadge(task.priority)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PriorityBadge(priority: Priority) {
    val color = when (priority) {
        Priority.HIGH   -> Color(0xFFEF4444)
        Priority.MEDIUM -> Color(0xFFF59E0B)
        Priority.LOW    -> GreenPrimary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(priority.label, fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
    }
}