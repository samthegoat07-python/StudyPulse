package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.FunFactEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.FunFactCard
import com.example.ui.components.LevelHeader
import com.example.ui.components.StudyTaskCard
import com.example.ui.theme.VibrantPrimary

@Composable
fun HomeScreen(
    userProfile: UserProfileEntity,
    tasks: List<StudyTaskEntity>,
    funFact: FunFactEntity?,
    isFocusActive: Boolean,
    onToggleFocusMode: () -> Unit,
    onCompleteTask: (StudyTaskEntity) -> Unit,
    onOpenPlanGenerator: () -> Unit,
    onOpenQuiz: (String) -> Unit,
    onRefreshFunFact: () -> Unit,
    onProfileClick: () -> Unit,
    onSurpriseTestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_lazy_column")
        ) {
            // Top Level Banner
            item {
                LevelHeader(
                    userProfile = userProfile,
                    onProfileClick = onProfileClick,
                    onSurpriseTestClick = onSurpriseTestClick
                )
            }

            // Hero Banner Image
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.study_hero_banner_1784703236193),
                            contentDescription = "Study Workspace",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                        )
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.CenterStart)
                        ) {
                            Text(
                                text = "🎯 Goal: ${userProfile.goalDescription}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "6 Core Subjects • Biology, Chem, Physics, History, Geo, Computer",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Quick Focus Mode Bar
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = VibrantPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleFocusMode() }
                        .testTag("focus_mode_toggle_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFocusActive) Icons.Default.Security else Icons.Default.PlayArrow,
                                contentDescription = "Focus Mode",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFocusActive) "FOCUS MODE ACTIVE 🛡️" else "START FOCUS MODE",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (isFocusActive) "Distractions blocked • Earn +100 XP" else "Block social distractions & earn scroll rewards",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }

                        Switch(
                            checked = isFocusActive,
                            onCheckedChange = { onToggleFocusMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VibrantPrimary,
                                checkedTrackColor = Color.White,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }

            // Quick Fun Fact Card
            item {
                FunFactCard(
                    fact = funFact,
                    onRefreshClick = onRefreshFunFact
                )
            }

            // Today's Plan Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Today's Plan",
                            tint = VibrantPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Today's Study Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                    }

                    Button(
                        onClick = onOpenPlanGenerator,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEADDFF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "New AI Plan",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "New AI Plan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )
                        }
                    }
                }
            }

            // Study Tasks List
            if (tasks.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📚 Ready to build your Study Plan?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF1D1B20)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap 'New AI Plan' to input your availability and subjects (Biology, Physics, Chem, History, Geo, CS) and sync with Google Calendar!",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onOpenPlanGenerator,
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary)
                            ) {
                                Text("Generate Study Plan Now")
                            }
                        }
                    }
                }
            } else {
                items(tasks) { task ->
                    StudyTaskCard(
                        task = task,
                        onCompleteToggle = { onCompleteTask(task) },
                        onCalendarSyncClick = {}
                    )
                }
            }

            // Subjects Quick Quiz Shortcut Selector
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Quick Subject Quizzes & Tests",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val subjectsList = listOf("Biology", "Chemistry", "Physics", "History", "Geography", "Computer")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjectsList.take(3).forEach { subj ->
                        SubjectChip(
                            subject = subj,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenQuiz(subj) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjectsList.drop(3).forEach { subj ->
                        SubjectChip(
                            subject = subj,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenQuiz(subj) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }
}

@Composable
fun SubjectChip(
    subject: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE8DEF8))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Quiz,
                contentDescription = subject,
                tint = VibrantPrimary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = subject,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF21005D)
            )
        }
    }
}
