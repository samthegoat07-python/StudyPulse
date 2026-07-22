package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VibrantPrimary

@Composable
fun FocusRewardScreen(
    isFocusActive: Boolean,
    focusSeconds: Int,
    onStartFocusMode: (Int) -> Unit,
    onStopFocusMode: () -> Unit,
    isScrollActive: Boolean,
    scrollSeconds: Int,
    scrollMinutesAvailable: Int,
    onStartScrollReward: () -> Unit,
    onStopScrollReward: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("focus_reward_screen")
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFFEADDFF))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF21005D)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Distraction Blocker & Rewards",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )
                Text(
                    text = "Focus deep & earn 5m scrolling breaks",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION 1: Focus Mode Distraction Blocker
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isFocusActive) VibrantPrimary else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isFocusActive) Color.White.copy(alpha = 0.2f) else Color(0xFFEADDFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Focus",
                            tint = if (isFocusActive) Color.White else Color(0xFF21005D),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Distraction App Blocker",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isFocusActive) Color.White else Color(0xFF1D1B20)
                        )
                        Text(
                            text = if (isFocusActive) "Social apps currently locked 🛡️" else "Block Instagram, TikTok & YouTube during study",
                            fontSize = 11.sp,
                            color = if (isFocusActive) Color.White.copy(alpha = 0.8f) else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Timer Display
                val minutes = focusSeconds / 60
                val seconds = focusSeconds % 60
                val timeFormatted = String.format("%02d:%02d", minutes, seconds)

                Text(
                    text = timeFormatted,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isFocusActive) Color.White else VibrantPrimary
                )

                Text(
                    text = if (isFocusActive) "Focus Timer Running..." else "25 Minute Pomodoro Session",
                    fontSize = 12.sp,
                    color = if (isFocusActive) Color.White.copy(alpha = 0.8f) else Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (!isFocusActive) {
                    Button(
                        onClick = { onStartFocusMode(25) },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start 25m Focus Session", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onStopFocusMode,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("End Focus Mode", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION 2: 5 Minutes Scroll Reward Launcher
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF08A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Scroll Reward",
                            tint = Color(0xFFA16207),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "5-Min Social Scroll Reward",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF713F12)
                        )
                        Text(
                            text = "Available tokens: $scrollMinutesAvailable Minutes",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF854D0E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isScrollActive) {
                    val scrollMins = scrollSeconds / 60
                    val scrollSecs = scrollSeconds % 60
                    val scrollFormatted = String.format("%02d:%02d", scrollMins, scrollSecs)

                    Text(
                        text = scrollFormatted,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF854D0E)
                    )

                    Text(
                        text = "🎉 Enjoy your earned 5-minute scrolling break!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF713F12)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onStopScrollReward,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF854D0E)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pause / Resume Studying", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "Earn 5 minutes of guilt-free scrolling for every regular study task or quiz completed!",
                        fontSize = 12.sp,
                        color = Color(0xFF713F12),
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onStartScrollReward,
                        enabled = scrollMinutesAvailable >= 5,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF854D0E)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("use_scroll_reward_button")
                    ) {
                        Icon(imageVector = Icons.Default.PhoneAndroid, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (scrollMinutesAvailable >= 5) "Use 5m Scroll Reward Token" else "Complete 1 Homework to Unlock",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
