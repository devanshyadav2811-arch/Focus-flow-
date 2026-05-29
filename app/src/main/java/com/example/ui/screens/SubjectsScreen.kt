package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Subject
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusFlowViewModel
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectsScreen(
    viewModel: FocusFlowViewModel,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.subjects.collectAsState()
    val sessions by viewModel.sessions.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Dialog state
    var subjectName by remember { mutableStateOf("") }
    var goalHoursInput by remember { mutableStateOf("2") }
    val colorPresets = listOf("#6366F1", "#10B981", "#F43F5E", "#EC4899", "#8B5CF6", "#F59E0B", "#06B6D4", "#14B8A6")
    var selectedColor by remember { mutableStateOf(colorPresets.first()) }

    // Calculate today's logged seconds per subject
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayMidnight = calendar.timeInMillis

    val subjectProgressList = remember(subjects, sessions) {
        subjects.map { subject ->
            val todayLoggedSeconds = sessions
                .filter { it.subjectId == subject.id && it.timestamp >= todayMidnight }
                .sumOf { it.durationSeconds }
            
            val todayLoggedMins = todayLoggedSeconds / 60
            val goalMins = subject.goalMinutes.coerceAtLeast(1)
            val percentage = (todayLoggedMins.toFloat() / goalMins.toFloat()).coerceIn(0f, 1f)
            
            SubjectProgress(
                subject = subject,
                todayMinutes = todayLoggedMins,
                progressFraction = percentage
            )
        }
    }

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
                        text = "Subject Settings",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Organize, target goals, & examine progress meters",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                FilledIconButton(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(28.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = StudyIndigo),
                    modifier = Modifier.testTag("add_subject_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add new subject", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (subjectProgressList.isEmpty()) {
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
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = TextSecondaryDark.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No subjects registered yet.",
                                color = TextSecondaryDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Tap the '+' button above to add custom modules.",
                                color = TextSecondaryDark,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(subjectProgressList) { item ->
                SubjectProgressCard(
                    progress = item,
                    onDelete = { viewModel.deleteSubject(item.subject.id) }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Create Subject Dialog Drawer
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    "Create Custom Subject",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimaryDark
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Subject Name", color = TextSecondaryDark) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = goalHoursInput,
                        onValueChange = { goalHoursInput = it },
                        label = { Text("Daily Study Target (Hours)", color = TextSecondaryDark) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Color swatches select
                    Text(
                        "Tag Accent Color:",
                        color = TextPrimaryDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        colorPresets.forEach { color ->
                            val isSelected = selectedColor == color
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(color)))
                                    .clickable { selectedColor = color }
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) TextPrimaryDark else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nameStr = subjectName.trim()
                        if (nameStr.isNotEmpty()) {
                            val hours = goalHoursInput.trim().toFloatOrNull() ?: 2.0f
                            val goalMins = (hours * 60).toInt()
                            viewModel.addSubject(name = nameStr, colorHex = selectedColor, goalMinutes = goalMins)
                            // reset
                            subjectName = ""
                            goalHoursInput = "2"
                            selectedColor = colorPresets.first()
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudyIndigo),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Register Subject")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreateDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondaryDark)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = CardNavyDark
        )
    }
}

data class SubjectProgress(
    val subject: Subject,
    val todayMinutes: Int,
    val progressFraction: Float
)

@Composable
fun SubjectProgressCard(
    progress: SubjectProgress,
    onDelete: () -> Unit
) {
    val hexColor = Color(android.graphics.Color.parseColor(progress.subject.colorHex))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavyDark),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(hexColor)
                    )
                    Text(
                        text = progress.subject.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete subject",
                        tint = TextSecondaryDark.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { progress.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = hexColor,
                trackColor = BorderNavyDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Progress labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val goalHoursStr = String.format(Locale.getDefault(), "%.1f", progress.subject.goalMinutes / 60.0f)
                val studiedHoursStr = String.format(Locale.getDefault(), "%.1f", progress.todayMinutes / 60.0f)
                Text(
                    text = "Spent $studiedHoursStr of $goalHoursStr hours today",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )

                Text(
                    text = "${(progress.progressFraction * 100).toInt()}% Done",
                    color = hexColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
