package com.example.taskflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskflow.data.Priority
import com.example.taskflow.data.Task
import com.example.taskflow.data.TaskStatus
import com.example.taskflow.data.formatDueDate
import com.example.taskflow.ui.theme.GreenPrimary
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    existing: Task?,
    onSave: (Task) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Work") }
    var priority by remember { mutableStateOf(existing?.priority ?: Priority.MEDIUM) }
    var status by remember { mutableStateOf(existing?.status ?: TaskStatus.PENDING) }
    var dueDate by remember { mutableLongStateOf(existing?.dueDate ?: System.currentTimeMillis()) }

    var showDatePicker by remember { mutableStateOf(false) }

    val categories = listOf("Work", "Study", "Personal", "Health")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (existing == null) "Add Task" else "Edit Task",
                    fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                Task(
                                    id = existing?.id ?: 0,
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = category,
                                    priority = priority,
                                    dueDate = dueDate,
                                    status = status
                                )
                            )
                        }
                    }
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Save", tint = GreenPrimary)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            FieldLabel("Title")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Task title") },
                colors = fieldColors()
            )

            Spacer(Modifier.height(16.dp))

            FieldLabel("Description")
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Add details...") },
                colors = fieldColors()
            )

            Spacer(Modifier.height(16.dp))

            FieldLabel("Category")
            DropdownField(
                value = category,
                options = categories,
                onSelect = { category = it }
            )

            Spacer(Modifier.height(16.dp))

            FieldLabel("Priority")
            DropdownField(
                value = priority.label,
                options = Priority.entries.map { it.label },
                onSelect = { label -> priority = Priority.entries.first { it.label == label } }
            )

            Spacer(Modifier.height(16.dp))

            FieldLabel("Due Date")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { showDatePicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatDueDate(dueDate), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Filled.DateRange, contentDescription = "Pick date",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(16.dp))

            FieldLabel("Status")
            DropdownField(
                value = status.label,
                options = TaskStatus.entries.map { it.label },
                onSelect = { label -> status = TaskStatus.entries.first { it.label == label } }
            )

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDatePicker) {
        SimpleDatePickerDialog(
            initialMillis = dueDate,
            onConfirm = { dueDate = it; showDatePicker = false },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun DropdownField(
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { expanded = true }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(value, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Version-proof date picker using three dropdowns (month / day / year)
@Composable
private fun SimpleDatePickerDialog(
    initialMillis: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val cal = remember { Calendar.getInstance().apply { timeInMillis = initialMillis } }
    var year by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(cal.get(Calendar.MONTH)) }   // 0-11
    var day by remember { mutableIntStateOf(cal.get(Calendar.DAY_OF_MONTH)) }

    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val daysInMonth = Calendar.getInstance().apply {
        set(Calendar.YEAR, year); set(Calendar.MONTH, month)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)
    if (day > daysInMonth) day = daysInMonth
    val years = (2024..2030).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val result = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                onConfirm(result)
            }) { Text("OK", color = GreenPrimary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        title = { Text("Select Due Date") },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownField(
                    value = months[month],
                    options = months,
                    onSelect = { month = months.indexOf(it) }
                )
                DropdownField(
                    value = "$day",
                    options = (1..daysInMonth).map { "$it" },
                    onSelect = { day = it.toInt() }
                )
                DropdownField(
                    value = "$year",
                    options = years.map { "$it" },
                    onSelect = { year = it.toInt() }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor   = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedBorderColor      = GreenPrimary,
    unfocusedBorderColor    = MaterialTheme.colorScheme.surfaceVariant,
    focusedTextColor        = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor      = MaterialTheme.colorScheme.onSurface,
    cursorColor             = GreenPrimary
)