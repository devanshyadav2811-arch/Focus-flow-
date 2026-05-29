package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Subject
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusFlowViewModel
import kotlin.math.PI
import kotlin.math.sin


@Composable
fun TimerScreen(
    viewModel: FocusFlowViewModel,
    modifier: Modifier = Modifier
) {
    val isRunning by viewModel.isTimerRunning.collectAsState()
    val secondsRemaining by viewModel.timerSecondsRemaining.collectAsState()
    val secondsTotal by viewModel.timerSecondsTotal.collectAsState()
    val timerMode by viewModel.timerMode.collectAsState()
    val ambientMode by viewModel.ambientSoundMode.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val isLocked by viewModel.isFocusLockEnabled.collectAsState()

    val progress = if (secondsTotal > 0) secondsRemaining.toFloat() / secondsTotal.toFloat() else 0f

    // Ambient Animation values
    val infiniteTransition = rememberInfiniteTransition(label = "ambient")
    
    // Wave animation offset
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waves"
    )

    // Breathing pulse scale
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Cosmic stars rotation
    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cosmic"
    )

    // Rain drop offsets
    val rainTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- 1. Ambient Animation Canvas Layer ---
        if (isRunning && ambientMode != "None") {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                val width = size.width
                val height = size.height

                when (ambientMode) {
                    "Rain" -> {
                        // Draw falling raindrops
                        val count = 25
                        for (i in 0 until count) {
                            val x = (width * (i.toFloat() / count))
                            // Vary individual drop fall speed & offset
                            val individualYOffset = (i * 12345 % height)
                            val y = (rainTime * height + individualYOffset) % height
                            val length = 40f + (i * 7 % 30)

                            drawLine(
                                color = Color(0x3B6EA5FF),
                                start = Offset(x, y),
                                end = Offset(x - 5f, y + length),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                    "Waves" -> {
                        // Drawing calming sea tide currents
                        val wavePath = androidx.compose.ui.graphics.Path()
                        val wavePath2 = androidx.compose.ui.graphics.Path()

                        wavePath.moveTo(0f, height * 0.75f)
                        wavePath2.moveTo(0f, height * 0.79f)

                        for (x in 0..width.toInt() step 10) {
                            val y = height * 0.75f + sin(x * 0.005f + waveOffset) * 45f
                            wavePath.lineTo(x.toFloat(), y)

                            val y2 = height * 0.79f + sin(x * 0.004f - waveOffset + 1.2f) * 35f
                            wavePath2.lineTo(x.toFloat(), y2)
                        }

                        wavePath.lineTo(width, height)
                        wavePath.lineTo(0f, height)
                        wavePath.close()

                        wavePath2.lineTo(width, height)
                        wavePath2.lineTo(0f, height)
                        wavePath2.close()

                        drawPath(
                            path = wavePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x1E14B8A6), Color(0x0214B8A6)),
                                startY = height * 0.65f,
                                endY = height
                            )
                        )
                        drawPath(
                            path = wavePath2,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x186366F1), Color(0x026366F1)),
                                startY = height * 0.7f,
                                endY = height
                            )
                        )
                    }
                    "Deep Space" -> {
                        // Rotating orbit rings & floating points
                        val centerX = width / 2
                        val centerY = height / 2

                        drawCircle(
                            color = Color(0x0F818CF8),
                            radius = 320f * pulseScale,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Float points
                        val starCount = 15
                        for (i in 0 until starCount) {
                            val radius = 180f + (i * 25 % 200)
                            val angle = (starRotation * (PI / 180f) + (i * 2.4f)).toFloat()
                            val sX = centerX + radius * kotlin.math.cos(angle)
                            val sY = centerY + radius * sin(angle)

                            drawCircle(
                                color = Color(0x4DFFFFFF),
                                radius = 2.dp.toPx() + (i % 3),
                                center = Offset(sX, sY)
                            )
                        }
                    }
                    "Lo-Fi Glow" -> {
                        // Large breathing radial gradient
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x336366F1), Color(0x000F172A)),
                                center = Offset(width / 2, height / 2),
                                radius = 450f * pulseScale
                            ),
                            radius = 450f * pulseScale,
                            center = Offset(width / 2, height / 2)
                        )
                    }
                }
            }
        }

        // --- 2. Main Controls Layer ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (timerMode == "FOCUS") "Deep Focus Session" else "Calming Rest Interval",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isLocked) "Focus Lock Active" else "Est. scientific productivity interval",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                // Focus Lock toggle
                IconButton(
                    onClick = { viewModel.toggleFocusLock() },
                    modifier = Modifier
                        .scale(1.1f)
                        .scale(if (isLocked) 1.1f else 1.0f)
                        .testTag("lock_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                        contentDescription = "Focus Lock",
                        tint = if (isLocked) AttentionRose else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timer Preset Slots (disabled if locked is active to protect commitment)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val activeColor = if (timerMode == "FOCUS") StudyIndigo else BreakTeal
                val inactiveCardBg = MaterialTheme.colorScheme.surface

                Button(
                    onClick = { viewModel.setTimerDuration(25, "FOCUS") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerMode == "FOCUS") activeColor else inactiveCardBg,
                        contentColor = if (timerMode == "FOCUS") Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(28.dp),
                    enabled = !isLocked,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("preset_focus_25_btn")
                ) {
                    Text("Focus 25", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { viewModel.setTimerDuration(5, "SHORT_BREAK") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerMode == "SHORT_BREAK") BreakTeal else inactiveCardBg,
                        contentColor = if (timerMode == "SHORT_BREAK") Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(28.dp),
                    enabled = !isLocked,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp)
                        .testTag("preset_break_5_btn")
                ) {
                    Text("Short break", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { viewModel.setTimerDuration(15, "LONG_BREAK") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerMode == "LONG_BREAK") BreakTeal else inactiveCardBg,
                        contentColor = if (timerMode == "LONG_BREAK") Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(28.dp),
                    enabled = !isLocked,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp)
                        .testTag("preset_break_15_btn")
                ) {
                    Text("Long break", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // --- 3. Circular Micro-Clock Canvas & Display ---
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                // Circular Progress Arc Track
                val currentModeColor = if (timerMode == "FOCUS") StudyIndigo else BreakTeal
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Gray hollow trace
                    drawCircle(
                        color = BorderNavyDark,
                        radius = size.width / 2 - 12.dp.toPx(),
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Colored active remaining arc
                    drawArc(
                        color = currentModeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            width = size.width - 24.dp.toPx(),
                            height = size.height - 24.dp.toPx()
                        ),
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Inner Digit Clock Display
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val minutes = secondsRemaining / 60
                    val seconds = secondsRemaining % 60
                    val clockText = String.format("%02d:%02d", minutes, seconds)

                    Text(
                        text = clockText,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("timer_countdown_text")
                    )

                    Text(
                        text = if (timerMode == "FOCUS") "CONCENTRATE" else "REST MIND",
                        color = currentModeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Subject Selector (Binds session logs to a subject tag)
            if (!isLocked) {
                Text(
                    text = "Studying Subject",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = { viewModel.selectSubject(null) },
                            label = { Text("General study") },
                            leadingIcon = { Icon(Icons.Filled.Category, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StudyIndigo,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }

                    items(subjects) { subject ->
                        val isSelected = selectedSubject?.id == subject.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectSubject(subject) },
                            label = { Text(subject.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(subject.colorHex)))
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(android.graphics.Color.parseColor(subject.colorHex)),
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Ambient background sound simulation select
            if (!isLocked) {
                Text(
                    text = "Aesthetic Soundscape Canvas",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val ambientModes = listOf("None", "Rain", "Waves", "Deep Space", "Lo-Fi Glow")
                    
                    ambientModes.forEach { mode ->
                        val isSelected = ambientMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (isSelected) StudyIndigo.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) StudyIndigo else BorderNavyDark,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .clickable { viewModel.setAmbientSoundMode(mode) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode,
                                color = if (isSelected) StudyIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timer Trigger Controllers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isRunning) {
                    Button(
                        onClick = { viewModel.pauseTimer() },
                        colors = ButtonDefaults.buttonColors(containerColor = AttentionRose),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("timer_pause_btn")
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pause Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                } else {
                    Button(
                        onClick = { viewModel.startTimer() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (timerMode == "FOCUS") StudyIndigo else BreakTeal
                        ),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(52.dp)
                            .testTag("timer_start_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Start", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (timerMode == "FOCUS") "Start Deep Study" else "Begin Break", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                // Reset Action (Hidden in lock mode to encourage focus completeness)
                if (!isLocked) {
                    FilledIconButton(
                        onClick = { viewModel.resetTimer() },
                        shape = RoundedCornerShape(28.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("timer_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
                    }
                }
            }
        }
    }
}
