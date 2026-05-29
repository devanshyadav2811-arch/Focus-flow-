package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Subject
import com.example.data.entity.Task
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusFlowViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TasksScreen(
    viewModel: FocusFlowViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Dialog form state
    var taskTitle by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") } // "HIGH", "MEDIUM", "LOW"
    var selectedSubjectIndex by remember { mutableIntStateOf(0) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var deadlineDaysOffset by remember { mutableStateOf("1") } // e.g. "1" day from now, "3" days, etc.

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Study Checklist",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Keep track of deadlines, subgoals, & priority targets",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                FilledIconButton(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(28.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = StudyIndigo),
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add new task", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // List sections: active tasks vs completed tasks
        val activeTasks = tasks.filter { !it.isCompleted }
        val completedTasks = tasks.filter { it.isCompleted }

        if (tasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ListAlt,
                                contentDescription = null,
                                tint = TextSecondaryDark.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "All clear! No tasks found.",
                                color = TextSecondaryDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Tap the '+' button above to schedule study assignments.",
                                color = TextSecondaryDark,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        } else {
            if (activeTasks.isNotEmpty()) {
                item {
                    Text(
                        "In Progress",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                items(activeTasks) { task ->
                    TaskCardRow(
                        task = task,
                        onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                        onDelete = { viewModel.deleteTask(task.id) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (completedTasks.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Completed",
                        color = TextSecondaryDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                items(completedTasks) { task ->
                    TaskCardRow(
                        task = task,
                        onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                        onDelete = { viewModel.deleteTask(task.id) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    // Task Creation Dialog Box
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    "Schedule New Action",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimaryDark
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task Description / Goal", color = TextSecondaryDark) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_title_input")
                    )

                    // Priority selection
                    Text(
                        "Priority Level:",
                        color = TextPrimaryDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val priorities = listOf("LOW", "MEDIUM", "HIGH")
                        priorities.forEach { p ->
                            val isSelected = priority == p
                            val pColor = when (p) {
                                "HIGH" -> AttentionRose
                                "MEDIUM" -> AlertAmber
                                else -> BreakTeal
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) pColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) pColor else BorderNavyDark,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { priority = p }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p,
                                    color = if (isSelected) Color.White else TextSecondaryDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Associated Subject dropdown
                    Text(
                        "Affiliate Subject Area:",
                        color = TextPrimaryDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StudyIndigo)
                        ) {
                            val activeTag = if (subjects.isNotEmpty() && selectedSubjectIndex < subjects.size) {
                                subjects[selectedSubjectIndex].name
                            } else "General study"
                            Text("Subject: $activeTag")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier.background(CardNavyDark)
                        ) {
                            DropdownMenuItem(
                                text = { Text("General Study", color = TextPrimaryDark) },
                                onClick = {
                                    selectedSubjectIndex = -1
                                    dropdownExpanded = false
                                }
                            )
                            subjects.forEachIndexed { idx, sub ->
                                DropdownMenuItem(
                                    text = { Text(sub.name, color = TextPrimaryDark) },
                                    onClick = {
                                        selectedSubjectIndex = idx
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Deadline days offset
                    OutlinedTextField(
                        value = deadlineDaysOffset,
                        onValueChange = { deadlineDaysOffset = it },
                        label = { Text("Days until Deadline", color = TextSecondaryDark) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val titleStr = taskTitle.trim()
                        if (titleStr.isNotEmpty()) {
                            val offset = deadlineDaysOffset.trim().toIntOrNull() ?: 1
                            val deadlineTime = Calendar.getInstance().apply {
                                add(Calendar.DAY_OF_YEAR, offset)
                            }.timeInMillis
 
                            val associatedSub = if (selectedSubjectIndex in subjects.indices) subjects[selectedSubjectIndex] else null
                            viewModel.addTask(
                                title = titleStr,
                                priority = priority,
                                deadline = deadlineTime,
                                subjectId = associatedSub?.id,
                                subjectName = associatedSub?.name ?: "General study"
                            )
 
                            // reset
                            taskTitle = ""
                            priority = "MEDIUM"
                            selectedSubjectIndex = 0
                            deadlineDaysOffset = "1"
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudyIndigo),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("submit_task_btn")
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreateDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondaryDark)
                ) {
                    Text("Dismiss")
                }
            },
            containerColor = CardNavyDark
        )
    }
}

@Composable
fun TaskCardRow(
    task: Task,
    onCheckedChange: () -> Unit,
    onDelete: () -> Unit
) {
    val dateText = remember(task.deadline) {
        if (task.deadline == null) return@remember "No Deadline"
        val format = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        format.format(Date(task.deadline))
    }

    val priorityColor = when (task.priority) {
        "HIGH" -> AttentionRose
        "MEDIUM" -> AlertAmber
        else -> BreakTeal
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) CardNavyDark.copy(alpha = 0.5f) else CardNavyDark
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Task Checkbox
                IconButton(
                    onClick = onCheckedChange,
                    modifier = Modifier.testTag("task_checkbox_${task.id}")
                ) {
                    Icon(
                        imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = "Complete task indicator",
                        tint = if (task.isCompleted) BreakTeal else TextSecondaryDark,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = task.title,
                        color = if (task.isCompleted) TextSecondaryDark else MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        // Priority Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(priorityColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.priority,
                                color = priorityColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Subject Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(StudyIndigo.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.subjectName ?: "General studying",
                                color = AccentGradientStart,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Deadline indicator
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = TextSecondaryDark, modifier = Modifier.size(12.dp))
                            Text(text = dateText, fontSize = 10.sp, color = TextSecondaryDark)
                        }
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete task action",
                    tint = TextSecondaryDark.copy(alpha = 0.45f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
