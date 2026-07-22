package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuizQuestionEntity
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VibrantPrimary

@Composable
fun QuizScreen(
    subject: String,
    questions: List<QuizQuestionEntity>,
    currentIndex: Int,
    score: Int,
    isCompleted: Boolean,
    isSurpriseTest: Boolean,
    onAnswerSubmitted: (Int) -> Unit,
    onBackClick: () -> Unit,
    onRestartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOption by remember(currentIndex) { mutableStateOf<Int?>(null) }
    var isAnswerEvaluated by remember(currentIndex) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("quiz_screen")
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
                    text = if (isSurpriseTest) "⚡ Surprise Pop Quiz" else "$subject Challenge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )
                Text(
                    text = if (isSurpriseTest) "Double XP Active (+100 XP)" else "Test core retention & earn XP",
                    fontSize = 12.sp,
                    color = VibrantPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isCompleted) {
            // Quiz Result View
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF08A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Victory",
                            tint = Color(0xFFA16207),
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Quiz Challenge Completed! 🎉",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF1D1B20)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Final Score: $score / ${questions.size}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = VibrantPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val earnedXp = score * 25 + if (isSurpriseTest) 50 else 0
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEADDFF))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "+$earnedXp XP Earned • 5m Scroll Token Unlocked!",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onRestartQuiz,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8DEF8)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Try Again", color = Color(0xFF21005D), fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onBackClick,
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (questions.isNotEmpty() && currentIndex < questions.size) {
            val q = questions[currentIndex]

            // Question Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF21005D)
                )
                Text(
                    text = "Score: $score",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SuccessGreen
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { (currentIndex + 1) / questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = VibrantPrimary,
                trackColor = Color(0xFFEADDFF)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question Box Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE8DEF8))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = q.subject,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF21005D)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = q.questionText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1D1B20),
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Options List
            val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
            options.forEachIndexed { index, optionText ->
                val isSelected = selectedOption == index
                val isCorrect = index == q.correctOptionIndex

                val cardBg = when {
                    isAnswerEvaluated && isCorrect -> Color(0xFFDCFCE7)
                    isAnswerEvaluated && isSelected && !isCorrect -> Color(0xFFFEE2E2)
                    isSelected -> Color(0xFFEADDFF)
                    else -> Color.White
                }

                val borderStrokeColor = when {
                    isAnswerEvaluated && isCorrect -> SuccessGreen
                    isAnswerEvaluated && isSelected && !isCorrect -> Color.Red
                    isSelected -> VibrantPrimary
                    else -> Color(0xFFCAC4D0).copy(alpha = 0.6f)
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, borderStrokeColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable(enabled = !isAnswerEvaluated) {
                            selectedOption = index
                        }
                        .testTag("quiz_option_$index")
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) VibrantPrimary else Color(0xFFF7F2FA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D")[index],
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF1D1B20),
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = optionText,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = Color(0xFF1D1B20),
                            modifier = Modifier.weight(1f)
                        )

                        if (isAnswerEvaluated && isCorrect) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Correct",
                                tint = SuccessGreen
                            )
                        } else if (isAnswerEvaluated && isSelected && !isCorrect) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Incorrect",
                                tint = Color.Red
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explanation box if evaluated
            if (isAnswerEvaluated) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFEF9C3))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "💡 Explanation: ${q.explanation}",
                        fontSize = 12.sp,
                        color = Color(0xFF713F12),
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Action Buttons
            if (!isAnswerEvaluated) {
                Button(
                    onClick = {
                        if (selectedOption != null) {
                            isAnswerEvaluated = true
                        }
                    },
                    enabled = selectedOption != null,
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_answer_button")
                ) {
                    Text("Check Answer", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            } else {
                Button(
                    onClick = {
                        selectedOption?.let { onAnswerSubmitted(it) }
                        selectedOption = null
                        isAnswerEvaluated = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("next_question_button")
                ) {
                    Text(
                        text = if (currentIndex + 1 < questions.size) "Next Question ➔" else "See Quiz Results 🏆",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            // Loading Questions State
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading $subject quiz questions...", color = Color.Gray)
            }
        }
    }
}
