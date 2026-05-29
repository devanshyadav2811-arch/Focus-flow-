package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.StudySession
import com.example.data.entity.Subject
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusFlowViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnalyticsScreen(
    viewModel: FocusFlowViewModel,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessions.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    // --- Data Processing for Last 7 Days ---
    val last7DaysData = remember(sessions) {
        val calendar = Calendar.getInstance()
        val format = SimpleDateFormat("E", Locale.getDefault())
        val list = mutableListOf<DayStudyData>()
        
        // Loop backward 7 days
        for (i in 0..6) {
            val checkCal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val dateStr = format.format(checkCal.time)
            
            // Start of day
            val startOfDay = checkCal.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            // End of day
            val endOfDay = startOfDay + 24 * 3600 * 1000

            val daySessions = sessions.filter { it.timestamp in startOfDay until endOfDay }
            val minutesStr = daySessions.sumOf { it.durationSeconds } / 60
            
            list.add(DayStudyData(dayLabel = dateStr, minutes = minutesStr))
        }
        list.reverse()
        list
    }

    // --- Subject wise study distribution details ---
    val subjectDistribution = remember(sessions, subjects) {
        if (sessions.isEmpty()) return@remember emptyList<SubjectShare>()
        
        val totalSeconds = sessions.sumOf { it.durationSeconds }.coerceAtLeast(1)
        val shares = mutableListOf<SubjectShare>()

        subjects.forEach { subj ->
            val seconds = sessions.filter { it.subjectId == subj.id }.sumOf { it.durationSeconds }
            if (seconds > 0) {
                shares.add(
                    SubjectShare(
                        name = subj.name,
                        colorHex = subj.colorHex,
                        minutes = seconds / 60,
                        shareFraction = seconds.toFloat() / totalSeconds.toFloat()
                    )
                )
            }
        }

        // Add general studying if there are untagged sessions
        val generalSeconds = sessions.filter { it.subjectId == null }.sumOf { it.durationSeconds }
        if (generalSeconds > 0) {
            shares.add(
                SubjectShare(
                    name = "General Studying",
                    colorHex = "#8B5CF6",
                    minutes = generalSeconds / 60,
                    shareFraction = generalSeconds.toFloat() / totalSeconds.toFloat()
                )
            )
        }
        shares.sortByDescending { it.minutes }
        shares
    }

    // --- Peak study stats & AI diagnostic feedback advisory ---
    val peakDayLabel = remember(last7DaysData) {
        val peak = last7DaysData.maxByOrNull { it.minutes }
        if (peak == null || peak.minutes == 0) "None Yet" else "${peak.dayLabel} (${peak.minutes} mins)"
    }

    val dynamicAdvisoryNote = remember(subjectDistribution, tasks) {
        when {
            subjectDistribution.isEmpty() -> {
                "Your academic advisor is scanning. Start your first 25m Pomodoro Study session in the Deep Focus tab to unleash statistical analytics!"
            }
            subjectDistribution.size == 1 -> {
                "Superb focus on ${subjectDistribution.first().name}! Try creating a secondary subject badge inside the Organizer. Balanced learning prevents examination fatigue."
            }
            else -> {
                val top = subjectDistribution.first()
                val bottom = subjectDistribution.last()
                val topPercent = (top.shareFraction * 100).toInt()
                val bottomPercent = (bottom.shareFraction * 100).toInt()
                "Focused diagnostics complete. You spent $topPercent% of study duration centered on ${top.name}, and only $bottomPercent% on ${bottom.name}. Devote 30 mins to studying ${bottom.name} today for optimal academic equilibrium!"
            }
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
            Text(
                text = "Productivity Analytics",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Data-driven diagnostics of your active study stamina",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // 1. FOCUS TREND BAR CHART (Canvas Columns Render)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trend_chart_card"),
                colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Study Trend (Last 7 Days)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Allocated concentration minutes per day",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Draw Chart Column Bars
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            
                            val paddingSide = 20.dp.toPx()
                            val usableWidth = w - paddingSide * 2
                            val colWidth = 24.dp.toPx()
                            val colCount = last7DaysData.size
                            val spaceBetween = (usableWidth - (colWidth * colCount)) / (colCount - 1).coerceAtLeast(1)

                            // Grid trace guidelines
                            val linesCount = 4
                            for (l in 0 until linesCount) {
                                val gridY = h * (l.toFloat() / (linesCount - 1))
                                drawLine(
                                    color = Color(0x0C94A3B8),
                                    start = Offset(0f, gridY),
                                    end = Offset(w, gridY),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            // Peak minutes selector
                            val maxMins = last7DaysData.maxOfOrNull { it.minutes }?.coerceAtLeast(60) ?: 60

                            last7DaysData.forEachIndexed { i, day ->
                                val x = paddingSide + i * (colWidth + spaceBetween)
                                val fraction = day.minutes.toFloat() / maxMins.toFloat()
                                val barHeight = h * fraction

                                // Draw Column Bar
                                drawRoundRect(
                                    color = if (day.minutes > 0) StudyIndigo else BorderNavyDark,
                                    topLeft = Offset(x, h - barHeight),
                                    size = androidx.compose.ui.geometry.Size(colWidth, barHeight),
                                    style = androidx.compose.ui.graphics.drawscope.Fill
                                )

                                // Draw Mini value marker above col
                                if (day.minutes > 0) {
                                    // Little dot on top
                                    drawCircle(
                                        color = BreakTeal,
                                        radius = 4f,
                                        center = Offset(x + colWidth / 2, h - barHeight)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Labels Row under bars
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        last7DaysData.forEach { day ->
                            Text(
                                text = day.dayLabel,
                                color = TextSecondaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 2. SUBJECT COMPARISON SHARE CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Subject Allocation",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Distribution of cumulative focus intervals",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (subjectDistribution.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No study distribution metadata logged.", color = TextSecondaryDark, fontSize = 12.sp)
                        }
                    } else {
                        // Horizontal multi-colored progress segmentation bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .clip(RoundedCornerShape(11.dp))
                        ) {
                            subjectDistribution.forEach { share ->
                                val color = Color(android.graphics.Color.parseColor(share.colorHex))
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(share.shareFraction.coerceAtLeast(0.02f))
                                        .background(color)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Segment description legends list
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            subjectDistribution.forEach { share ->
                                val color = Color(android.graphics.Color.parseColor(share.colorHex))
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
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Text(share.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Text(
                                        text = "${share.minutes} mins (${(share.shareFraction * 100).toInt()}%)",
                                        color = TextSecondaryDark,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 3. AI COMPANION STRATEGY FEEDBACK ADVISORY
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavyDark),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "AI Diagnostic Advise",
                            tint = AccentGradientStart,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "AI Workspace Diagnostics",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = dynamicAdvisoryNote,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Peak Day Stat Badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Peak Stamina Day:", color = TextSecondaryDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = peakDayLabel,
                            color = BreakTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

data class DayStudyData(
    val dayLabel: String,
    val minutes: Int
)

data class SubjectShare(
    val name: String,
    val colorHex: String,
    val minutes: Int,
    val shareFraction: Float
)
