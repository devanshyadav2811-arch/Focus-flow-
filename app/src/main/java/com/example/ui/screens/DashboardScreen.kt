package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.StudySession
import com.example.data.entity.Subject
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusFlowViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FocusFlowViewModel,
    onNavigateToTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessions.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var showQuickLogDialog by remember { mutableStateOf(false) }

    // --- Statistics Calculations ---
    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // Today's total study seconds calculated dynamically from DB
    val todayStudySeconds = sessions
        .filter { it.timestamp >= todayStart }
        .sumOf { it.durationSeconds }

    val todayStudyHours = todayStudySeconds / 3600f
    val todayStudyMinutes = (todayStudySeconds % 3600) / 60

    // Streak count (consecutive days with at least 1 study session)
    val streakDays = remember(sessions) {
        if (sessions.isEmpty()) return@remember 0
        
        val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val studiedDates = sessions.map { format.format(Date(it.timestamp)) }.toSet()
        
        var currentStreak = 0
        var checkCalendar = Calendar.getInstance()
        
        // Count backward from today
        while (studiedDates.contains(format.format(checkCalendar.time))) {
            currentStreak++
            checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // If they didn't study today, check if they studied yesterday to keep yesterday's completed streak active
        if (currentStreak == 0) {
            checkCalendar = Calendar.getInstance()
            checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
            while (studiedDates.contains(format.format(checkCalendar.time))) {
                currentStreak++
                checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
            }
        }
        currentStreak
    }

    // Task Completion stats
    val totalTaskCount = tasks.size
    val completedTaskCount = tasks.count { it.isCompleted }
    val taskCompletionPercent = if (totalTaskCount > 0) {
        (completedTaskCount * 100) / totalTaskCount
    } else 0

    // Productivity Rating Level logic
    val cumulativeStudyHours = sessions.sumOf { it.durationSeconds } / 3600f
    val productivityLevel = when {
        cumulativeStudyHours <= 0f -> "Initiate Scholar"
        cumulativeStudyHours < 1.0f -> "Focus Novice"
        cumulativeStudyHours < 4.0f -> "Deep Miner"
        cumulativeStudyHours < 8.0f -> "Cognitive Master"
        else -> "Legendary Scholar"
    }

    val productivityDescription = when (productivityLevel) {
        "Initiate Scholar" -> "Ready to begin your deep focus journey. Log your first Pomodoro session!"
        "Focus Novice" -> "Establishing focus habits. Great starting consistency!"
        "Deep Miner" -> "Capable of extended deep cognitive sessions. Building real stamina."
        "Cognitive Master" -> "Highly disciplined. Effortlessly navigating complex workloads."
        else -> "Unstoppable study force. Pristine concentration and output!"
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
            // Dashboard Welcome Card with sleek gradient flare (rounded 28dp as per theme)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(StudyIndigo, AccentGradientStart, BreakTeal)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "FocusFlow",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome to your Academic Sanctuary",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Level: $productivityLevel",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = productivityDescription,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // METRICS ROW - Today's Focused Hours & Streak Counter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today study time card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_hours_card"),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = StudyIndigo, modifier = Modifier.size(18.dp))
                            Text("STUDIED TODAY", fontSize = 11.sp, color = TextSecondaryDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = String.format("%.1f hrs", todayStudyHours),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$todayStudyMinutes mins focused",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }
                }

                // Daily Streak Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("streak_count_card"),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = AttentionRose, modifier = Modifier.size(18.dp))
                            Text("STUDY STREAK", fontSize = 11.sp, color = TextSecondaryDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$streakDays Days",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (streakDays > 0) "Keep the flame burning!" else "Start a new streak!",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // SECOND METRICS ROW - Task Completion Rate & Total Sessions count
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Task Score Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = BreakTeal, modifier = Modifier.size(18.dp))
                            Text("TASKS METRIC", fontSize = 11.sp, color = TextSecondaryDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$taskCompletionPercent%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$completedTaskCount of $totalTaskCount actions done",
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }

                // Cumulative Sessions Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.OfflineBolt, contentDescription = null, tint = AlertAmber, modifier = Modifier.size(18.dp))
                            Text("SESSIONS COUNT", fontSize = 11.sp, color = TextSecondaryDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${sessions.size}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Cumulative blocks logged",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // QUICK ACTION BUTTONS (Start Pomodoro or Manual log study session list parameters)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToTimer,
                    colors = ButtonDefaults.buttonColors(containerColor = StudyIndigo),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(54.dp)
                        .testTag("dashboard_start_session_btn")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Deep Work Timer", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { showQuickLogDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = StudyIndigo
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("dashboard_manual_log_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manual Block", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // HISTORICAL FOCUS SESSION FLOW ENTRIES
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Study Activity",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${sessions.take(5).size} listed",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // List of entries
        if (sessions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = TextSecondaryDark.copy(alpha = 0.4f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No study activities logged yet.",
                                color = TextSecondaryDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        } else {
            items(sessions.take(5)) { s ->
                RecentSessionRow(session = s, onDelete = { viewModel.deleteSession(s.id) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Quick Manual Log study session dialogue helper
    if (showQuickLogDialog) {
        var durationInput by remember { mutableStateOf("45") }
        var studyNotes by remember { mutableStateOf("") }
        var selectedSubjectIndex by remember { mutableIntStateOf(0) }
        var dropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showQuickLogDialog = false },
            title = {
                Text(
                    "Manual Study Logging",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Input studied durations for your subjects offline:",
                        color = TextSecondaryDark,
                        fontSize = 13.sp
                    )

                    // Subject select
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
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

                    // Duration Input field
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = { durationInput = it },
                        label = { Text("Duration (minutes)", color = TextSecondaryDark) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Study Notes
                    OutlinedTextField(
                        value = studyNotes,
                        onValueChange = { studyNotes = it },
                        label = { Text("Activity summary / Notes", color = TextSecondaryDark) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudyIndigo,
                            unfocusedBorderColor = BorderNavyDark,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val minutes = durationInput.trim().toIntOrNull() ?: 45
                        val notesVal = studyNotes.trim().takeIf { it.isNotEmpty() }
                        
                        val subj = if (selectedSubjectIndex in subjects.indices) subjects[selectedSubjectIndex] else null
                        viewModel.addManualSession(
                            subjectId = subj?.id,
                            subjectName = subj?.name ?: "General studying",
                            durationSeconds = minutes * 60,
                            notes = notesVal
                        )
                        showQuickLogDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudyIndigo),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Save Study Activity")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuickLogDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondaryDark)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = CardNavyDark
        )
    }
}

@Composable
fun RecentSessionRow(
    session: StudySession,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavyDark),
        shape = RoundedCornerShape(24.dp) // Sleek rounded Card
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(StudyIndigo.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = StudyIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = session.subjectName ?: "Science activity Study",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    val dateStr = remember(session.timestamp) {
                        val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                        formatter.format(Date(session.timestamp))
                    }
                    Text(
                        text = "$dateStr • ${session.durationSeconds / 60} mins",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )

                    if (!session.notes.isNullOrBlank()) {
                        Text(
                            text = "\"${session.notes}\"",
                            color = BreakTeal,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete entry",
                    tint = TextSecondaryDark.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
