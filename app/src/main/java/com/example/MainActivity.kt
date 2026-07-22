package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.UserProfileEntity
import com.example.data.viewmodel.ScreenRoute
import com.example.data.viewmodel.StudyViewModel
import com.example.ui.components.SurpriseTestDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FocusRewardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlanGeneratorScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StatsProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.VibrantPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: StudyViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val tasks by viewModel.studyTasks.collectAsStateWithLifecycle()
    val funFact by viewModel.randomFunFact.collectAsStateWithLifecycle()

    val goalInput by viewModel.goalInput.collectAsStateWithLifecycle()
    val selectedSubjects by viewModel.selectedSubjects.collectAsStateWithLifecycle()
    val dailyHours by viewModel.dailyHoursInput.collectAsStateWithLifecycle()
    val preferredTime by viewModel.preferredTimeInput.collectAsStateWithLifecycle()
    val gcalSyncEnabled by viewModel.gcalSyncEnabled.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingPlan.collectAsStateWithLifecycle()

    val selectedQuizSubject by viewModel.selectedQuizSubject.collectAsStateWithLifecycle()
    val currentQuizQuestions by viewModel.currentQuizQuestions.collectAsStateWithLifecycle()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val isQuizCompleted by viewModel.isQuizCompleted.collectAsStateWithLifecycle()
    val isSurpriseTestActive by viewModel.isSurpriseTestActive.collectAsStateWithLifecycle()
    val showSurpriseTestDialog by viewModel.showSurpriseTestDialog.collectAsStateWithLifecycle()

    val isFocusActive by viewModel.isFocusModeActive.collectAsStateWithLifecycle()
    val focusSeconds by viewModel.focusSecondsRemaining.collectAsStateWithLifecycle()

    val isScrollActive by viewModel.isScrollRewardActive.collectAsStateWithLifecycle()
    val scrollSeconds by viewModel.scrollRewardSecondsRemaining.collectAsStateWithLifecycle()

    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (showSurpriseTestDialog) {
        SurpriseTestDialog(
            onConfirmStart = {
                viewModel.dismissSurpriseTestDialog()
                viewModel.startQuiz(subject = "General Science", isSurprise = true)
            },
            onDismiss = { viewModel.dismissSurpriseTestDialog() }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentScreen != ScreenRoute.Auth) {
                BottomBarNav(
                    currentRoute = currentScreen,
                    onNavigate = { viewModel.navigateTo(it) },
                    onNewPlanClick = { viewModel.navigateTo(ScreenRoute.PlanGenerator) }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                ScreenRoute.Home -> {
                    HomeScreen(
                        userProfile = userProfile ?: UserProfileEntity(),
                        tasks = tasks,
                        funFact = funFact,
                        isFocusActive = isFocusActive,
                        onToggleFocusMode = {
                            if (isFocusActive) viewModel.stopFocusMode() else viewModel.startFocusMode(25)
                        },
                        onCompleteTask = { viewModel.completeStudyTask(it) },
                        onOpenPlanGenerator = { viewModel.navigateTo(ScreenRoute.PlanGenerator) },
                        onOpenQuiz = { subj -> viewModel.startQuiz(subj) },
                        onRefreshFunFact = { viewModel.fetchFreshFact() },
                        onProfileClick = { viewModel.navigateTo(ScreenRoute.StatsProfile) },
                        onSurpriseTestClick = { viewModel.triggerSurpriseTest() }
                    )
                }

                ScreenRoute.PlanGenerator -> {
                    PlanGeneratorScreen(
                        goalInput = goalInput,
                        onGoalChange = { viewModel.goalInput.value = it },
                        selectedSubjects = selectedSubjects,
                        onToggleSubject = { viewModel.toggleSubjectSelection(it) },
                        dailyHours = dailyHours,
                        onHoursChange = { viewModel.dailyHoursInput.value = it },
                        preferredTime = preferredTime,
                        onPreferredTimeChange = { viewModel.preferredTimeInput.value = it },
                        gcalSyncEnabled = gcalSyncEnabled,
                        onGcalSyncChange = { viewModel.gcalSyncEnabled.value = it },
                        isGenerating = isGenerating,
                        onGenerateClick = { viewModel.generateNewPlan() },
                        onBackClick = { viewModel.navigateTo(ScreenRoute.Home) }
                    )
                }

                ScreenRoute.Quiz -> {
                    QuizScreen(
                        subject = selectedQuizSubject,
                        questions = currentQuizQuestions,
                        currentIndex = currentQuestionIndex,
                        score = quizScore,
                        isCompleted = isQuizCompleted,
                        isSurpriseTest = isSurpriseTestActive,
                        onAnswerSubmitted = { viewModel.submitAnswer(it) },
                        onBackClick = { viewModel.navigateTo(ScreenRoute.Home) },
                        onRestartQuiz = { viewModel.startQuiz(selectedQuizSubject, isSurpriseTestActive) }
                    )
                }

                ScreenRoute.FocusReward -> {
                    FocusRewardScreen(
                        isFocusActive = isFocusActive,
                        focusSeconds = focusSeconds,
                        onStartFocusMode = { mins -> viewModel.startFocusMode(mins) },
                        onStopFocusMode = { viewModel.stopFocusMode() },
                        isScrollActive = isScrollActive,
                        scrollSeconds = scrollSeconds,
                        scrollMinutesAvailable = userProfile?.scrollRewardMinutesAvailable ?: 0,
                        onStartScrollReward = { viewModel.startScrollRewardSession() },
                        onStopScrollReward = { viewModel.stopScrollRewardSession() },
                        onBackClick = { viewModel.navigateTo(ScreenRoute.Home) }
                    )
                }

                ScreenRoute.StatsProfile -> {
                    StatsProfileScreen(
                        userProfile = userProfile ?: UserProfileEntity(),
                        onBackClick = { viewModel.navigateTo(ScreenRoute.Home) },
                        onSignOutClick = { viewModel.navigateTo(ScreenRoute.Auth) }
                    )
                }

                ScreenRoute.Auth -> {
                    AuthScreen(
                        onSignInSuccess = { name, email ->
                            viewModel.navigateTo(ScreenRoute.Home)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomBarNav(
    currentRoute: ScreenRoute,
    onNavigate: (ScreenRoute) -> Unit,
    onNewPlanClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Color(0xFFF3EDF7))
            .testTag("bottom_bar_navigation")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            NavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentRoute == ScreenRoute.Home,
                onClick = { onNavigate(ScreenRoute.Home) }
            )

            // Quiz Tab
            NavItem(
                icon = Icons.Default.Quiz,
                label = "Quizzes",
                isSelected = currentRoute == ScreenRoute.Quiz,
                onClick = { onNavigate(ScreenRoute.Quiz) }
            )

            // Center FAB (New AI Plan)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(VibrantPrimary)
                    .clickable { onNewPlanClick() }
                    .shadow(4.dp, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Plan",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Focus & Rewards Tab
            NavItem(
                icon = Icons.Default.PhoneAndroid,
                label = "Rewards",
                isSelected = currentRoute == ScreenRoute.FocusReward,
                onClick = { onNavigate(ScreenRoute.FocusReward) }
            )

            // Stats & Profile Tab
            NavItem(
                icon = Icons.Default.Analytics,
                label = "Stats",
                isSelected = currentRoute == ScreenRoute.StatsProfile,
                onClick = { onNavigate(ScreenRoute.StatsProfile) }
            )
        }
    }
}

@Composable
fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) VibrantPrimary else Color(0xFF49454F),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) VibrantPrimary else Color(0xFF49454F)
        )
    }
}
