package com.example.olahragakuy.pages.training

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.TrainingStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.localizedExerciseDescription
import com.example.olahragakuy.ui.i18n.localizedExerciseInstructions
import com.example.olahragakuy.ui.i18n.localizedExerciseName
import com.example.olahragakuy.ui.i18n.localizedGuidedDayDescription
import com.example.olahragakuy.ui.i18n.localizedGuidedDayTitle
import com.example.olahragakuy.ui.i18n.training
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private val DayTileBg = Color(0xFF172F4B)
private val DayTileUnlockedBg = Color(0xFF1C3A5C)
private val DayTileBorder = Color(0xFF284C75)
private val ExerciseCardTopBg = Color(0xFF1D3C61)
private val ExerciseCardBottomBg = Color(0xFF0E2137)
private val GuideSheetBg = Color(0xFF204168)

@Composable
fun GuidedWorkoutDaysScreen(
    modifier: Modifier = Modifier,
    days: List<GuidedWorkoutDay> = WorkoutFirestoreStore.allDays(),
    isLoading: Boolean = WorkoutFirestoreStore.isLoading,
    errorMessage: String? = WorkoutFirestoreStore.errorMessage,
    isSeeding: Boolean = WorkoutFirestoreStore.isSeeding,
    seedMessage: String? = WorkoutFirestoreStore.seedMessage,
    currentUserId: String? = GuidedWorkoutProgressStore.activeUserId,
    isLoadingProgress: Boolean = GuidedWorkoutProgressStore.isLoading,
    highestUnlockedDay: Int = GuidedWorkoutProgressStore.highestUnlockedDay,
    completedDays: Set<Int> = GuidedWorkoutProgressStore.completedDays,
    onBack: () -> Unit = {},
    onTabSelected: (HomeNavTab) -> Unit = {},
    onDayClick: (Int) -> Unit = {},
    onSeedClick: () -> Unit = { WorkoutCatalogSeeder.seedToFirestore(onlyIfEmpty = false) },
    unreadChatCount: Int = 0,
) {
    val strings = LocalAppStrings.current
    val trainingStrings = strings.training
    val commonStrings = strings.common
    var lockedNotice by rememberSaveable(currentUserId) { mutableStateOf<String?>(null) }
    val columns = 7
    val dayRows = days.sortedBy { it.dayNumber }.chunked(columns)

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = trainingStrings.guidedWorkoutTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
            )
        },
        bottomBar = {
            KuyBottomNavBar(
                selectedTab = HomeNavTab.TRAINING,
                onSelectTab = onTabSelected,
                unreadChatCount = unreadChatCount,
            )
        },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = trainingStrings.guidedDaysSubtitle,
                color = HomeText.copy(alpha = 0.72f),
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )

            Spacer(modifier = Modifier.height(18.dp))

            when {
                (isLoading && days.isEmpty()) || isLoadingProgress -> {
                    FirestoreStatusCard(
                        title = trainingStrings.loadingFromFirestoreTitle,
                        description = trainingStrings.loadingGuidedDaysDescription,
                        showProgress = true,
                        actionLabel = null,
                        onActionClick = {},
                    )
                }

                days.isEmpty() -> {
                    FirestoreStatusCard(
                        title = if (errorMessage != null) {
                            trainingStrings.firestoreLoadFailedTitle
                        } else {
                            trainingStrings.firestoreEmptyDataTitle
                        },
                        description = buildString {
                            if (errorMessage != null) {
                                append(errorMessage)
                            } else {
                                append(trainingStrings.firestoreEmptyGuidedDescription)
                            }
                            if (!seedMessage.isNullOrBlank()) {
                                append("\n\n")
                                append(seedMessage)
                            }
                        },
                        showProgress = isSeeding,
                        actionLabel = if (isSeeding) {
                            trainingStrings.uploadingLabel
                        } else {
                            trainingStrings.seedWorkoutDataButton
                        },
                        actionEnabled = !isSeeding,
                        onActionClick = onSeedClick,
                    )
                }

                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        dayRows.forEach { rowDays ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowDays.forEach { day ->
                                    val status = resolveGuidedDayStatus(
                                        dayNumber = day.dayNumber,
                                        highestUnlockedDay = highestUnlockedDay,
                                        completedDays = completedDays,
                                    )
                                    GuidedDayTile(
                                        dayNumber = day.dayNumber,
                                        status = status,
                                        trainingStrings = trainingStrings,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (status == GuidedDayStatus.LOCKED) {
                                                lockedNotice = trainingStrings.formatLockedDayMessage(
                                                    requiredDay = highestUnlockedDay,
                                                    targetDay = day.dayNumber,
                                                )
                                            } else {
                                                onDayClick(day.dayNumber)
                                            }
                                        },
                                    )
                                }
                                repeat(columns - rowDays.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    lockedNotice?.let { message ->
        AlertDialog(
            onDismissRequest = { lockedNotice = null },
            title = { Text(trainingStrings.lockedDayDialogTitle) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { lockedNotice = null }) {
                    Text(commonStrings.gotIt, color = HomeOrange)
                }
            },
        )
    }
}

@Composable
internal fun FirestoreStatusCard(
    title: String,
    description: String,
    showProgress: Boolean,
    actionLabel: String?,
    onActionClick: () -> Unit,
    actionEnabled: Boolean = true,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DayTileUnlockedBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (showProgress) {
                CircularProgressIndicator(
                    color = HomeOrange,
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 3.dp,
                )
            }
            Text(
                text = title,
                color = HomeText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                color = HomeText.copy(alpha = 0.78f),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    enabled = actionEnabled,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KuyButton,
                        contentColor = HomeText,
                    ),
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun GuidedDayTile(
    dayNumber: Int,
    status: GuidedDayStatus,
    trainingStrings: TrainingStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    val bgColor = when (status) {
        GuidedDayStatus.LOCKED -> DayTileBg
        GuidedDayStatus.UNLOCKED, GuidedDayStatus.COMPLETED -> DayTileUnlockedBg
    }
    val borderColor = when (status) {
        GuidedDayStatus.COMPLETED -> HomeOrange.copy(alpha = 0.7f)
        GuidedDayStatus.UNLOCKED -> DayTileBorder.copy(alpha = 0.65f)
        GuidedDayStatus.LOCKED -> DayTileBorder.copy(alpha = 0.25f)
    }

    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (status == GuidedDayStatus.LOCKED) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = trainingStrings.formatLockedDayContentDescription(dayNumber),
                tint = HomeText.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = trainingStrings.dayWordLabel,
                    color = HomeText.copy(alpha = 0.72f),
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                )
                Text(
                    text = dayNumber.toString(),
                    color = HomeText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                )
            }
            if (status == GuidedDayStatus.COMPLETED) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = trainingStrings.statusCompletedLabel,
                    tint = HomeOrange,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(11.dp),
                )
            }
        }
    }
}

@Composable
fun GuidedWorkoutDetailScreen(
    dayNumber: Int,
    modifier: Modifier = Modifier,
    dayPlan: GuidedWorkoutDay? = WorkoutFirestoreStore.dayPlanOrNull(dayNumber),
    exerciseLookup: (String) -> WorkoutExerciseDetail? = WorkoutFirestoreStore::exerciseOrNull,
    onBack: () -> Unit = {},
    onExerciseClick: (String) -> Unit = {},
    onStartWorkoutClick: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val trainingStrings = strings.training
    val commonStrings = strings.common
    var startNotice by rememberSaveable { mutableStateOf<String?>(null) }
    val resolvedDayTitle = localizedGuidedDayTitle(
        dayNumber = dayNumber,
        fallbackTitle = dayPlan?.title.orEmpty(),
        strings = strings,
    )

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = resolvedDayTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
            )
        },
        bottomBar = {
            if (dayPlan != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HomeNavy)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    Button(
                        onClick = {
                            if (onStartWorkoutClick != null) {
                                onStartWorkoutClick()
                            } else {
                                startNotice = trainingStrings.formatWorkoutSessionComingSoon(resolvedDayTitle)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KuyButton,
                            contentColor = HomeText,
                        ),
                    ) {
                        Text(
                            text = trainingStrings.startButton,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            if (dayPlan == null) {
                FirestoreStatusCard(
                    title = trainingStrings.formatDayDataUnavailableTitle(dayNumber),
                    description = trainingStrings.dayDataUnavailableDescription,
                    showProgress = WorkoutFirestoreStore.isLoading,
                    actionLabel = commonStrings.back,
                    onActionClick = onBack,
                )
                return@Column
            }

            val resolvedDayDescription = localizedGuidedDayDescription(
                dayNumber = dayPlan.dayNumber,
                fallbackDescription = dayPlan.description,
                strings = strings,
            )
            if (resolvedDayDescription.isNotBlank()) {
                Text(
                    text = resolvedDayDescription,
                    color = HomeText.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = trainingStrings.workoutEstimateHeading,
                color = HomeText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.Top,
            ) {
                WorkoutMetricColumn(
                    value = dayPlan.calories.toString(),
                    label = trainingStrings.metricKcalLabel,
                )
                WorkoutMetricColumn(
                    value = dayPlan.durationLabel,
                    label = trainingStrings.metricMinutesLabel,
                )
                WorkoutMetricColumn(
                    value = trainingStrings.metricDifficultyLabel,
                    label = localizedWorkoutDifficultyLabel(dayPlan.difficultyLabel, strings),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                dayPlan.exercises.forEach { step ->
                    val detail = exerciseLookup(step.exerciseId)
                    val exerciseName = localizedExerciseName(
                        exerciseId = step.exerciseId,
                        fallbackName = detail?.name ?: step.exerciseId,
                        strings = strings,
                    )
                    GuidedExerciseCard(
                        exerciseName = exerciseName,
                        targetLabel = step.localizedTargetLabel(strings),
                        exerciseType = detail?.type ?: step.exerciseType,
                        onClick = { onExerciseClick(step.exerciseId) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    startNotice?.let { message ->
        AlertDialog(
            onDismissRequest = { startNotice = null },
            title = { Text(commonStrings.information) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { startNotice = null }) {
                    Text(commonStrings.gotIt, color = HomeOrange)
                }
            },
        )
    }
}

@Composable
internal fun WorkoutMetricColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = HomeOrange,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = HomeText.copy(alpha = 0.78f),
            fontSize = 10.sp,
        )
    }
}

@Composable
internal fun GuidedExerciseCard(
    exerciseName: String,
    targetLabel: String,
    exerciseType: ExerciseType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trainingStrings = LocalAppStrings.current.training
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(ExerciseCardTopBg, ExerciseCardBottomBg),
                ),
            )
            .border(
                width = 1.dp,
                color = DayTileBorder.copy(alpha = 0.35f),
                shape = shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WorkoutExerciseIllustration(
            type = exerciseType,
            modifier = Modifier.size(width = 62.dp, height = 46.dp),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = exerciseName,
                color = HomeText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = targetLabel,
                color = HomeText.copy(alpha = 0.74f),
                fontSize = 11.sp,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = trainingStrings.formatViewExerciseGuideContentDescription(exerciseName),
            tint = HomeText.copy(alpha = 0.9f),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
fun ExerciseDetailScreen(
    exerciseKey: String,
    modifier: Modifier = Modifier,
    detail: WorkoutExerciseDetail? = WorkoutFirestoreStore.exerciseOrNull(exerciseKey),
    onBack: () -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val trainingStrings = strings.training
    val commonStrings = strings.common
    val effectiveExerciseId = detail?.id?.takeIf { it.isNotBlank() } ?: exerciseKey
    val resolvedExerciseTitle = detail?.name?.takeIf { it.isNotBlank() }?.let { rawName ->
        localizedExerciseName(
            exerciseId = effectiveExerciseId,
            fallbackName = rawName,
            strings = strings,
        )
    } ?: trainingStrings.exerciseGuideTitle

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = resolvedExerciseTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
            )
        },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = insets.calculateTopPadding()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                if (detail == null) {
                    FirestoreStatusCard(
                        title = trainingStrings.exerciseGuideUnavailableTitle,
                        description = trainingStrings.formatExerciseGuideUnavailableDescription(exerciseKey),
                        showProgress = WorkoutFirestoreStore.isLoading,
                        actionLabel = commonStrings.back,
                        onActionClick = onBack,
                    )
                    return@Column
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    WorkoutExerciseIllustration(
                        type = detail.type,
                        modifier = Modifier.size(width = 230.dp, height = 205.dp),
                    )
                }
            }

            if (detail == null) return@Column

            val resolvedDescription = localizedExerciseDescription(
                exerciseId = effectiveExerciseId,
                fallbackDescription = detail.description,
                strings = strings,
            )
            val resolvedSteps = localizedExerciseInstructions(
                exerciseId = effectiveExerciseId,
                fallbackInstructions = detail.steps,
                strings = strings,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = GuideSheetBg,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = trainingStrings.exerciseGuideTitle,
                        color = HomeOrange,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    if (resolvedDescription.isNotBlank()) {
                        Text(
                            text = resolvedDescription,
                            color = HomeText.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }

                    resolvedSteps.forEachIndexed { index, stepText ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = "${index + 1}.",
                                color = HomeText,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                            )
                            Text(
                                text = stepText,
                                color = HomeText,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

private val PreviewExercisesMap by lazy {
    WorkoutCatalogSeeder.buildSeedExercises().associateBy { it.id.uppercase() }
}

@Preview(name = "Latihan Terarah - Hari (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GuidedWorkoutDaysScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GuidedWorkoutDaysScreen(
            days = WorkoutCatalogSeeder.buildSeedGuidedDays(),
            isLoading = false,
            isLoadingProgress = false,
            errorMessage = null,
            isSeeding = false,
            seedMessage = null,
        )
    }
}

@Preview(name = "Guided Workout - Days (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GuidedWorkoutDaysEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        GuidedWorkoutDaysScreen(
            days = WorkoutCatalogSeeder.buildSeedGuidedDays(),
            isLoading = false,
            isLoadingProgress = false,
            errorMessage = null,
            isSeeding = false,
            seedMessage = null,
            highestUnlockedDay = 3,
            completedDays = setOf(1, 2),
        )
    }
}

@Preview(name = "Detail Latihan Terarah (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GuidedWorkoutDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GuidedWorkoutDetailScreen(
            dayNumber = 1,
            dayPlan = WorkoutCatalogSeeder.buildSeedGuidedDays().first(),
            exerciseLookup = { PreviewExercisesMap[it.uppercase()] },
        )
    }
}

@Preview(name = "Guided Workout Detail (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GuidedWorkoutDetailEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        GuidedWorkoutDetailScreen(
            dayNumber = 1,
            dayPlan = WorkoutCatalogSeeder.buildSeedGuidedDays().first(),
            exerciseLookup = { PreviewExercisesMap[it.uppercase()] },
        )
    }
}

@Preview(name = "Detail Gerakan - Sit Up (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ExerciseDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ExerciseDetailScreen(
            exerciseKey = ExerciseType.SIT_UP.name,
            detail = PreviewExercisesMap[ExerciseType.SIT_UP.name],
        )
    }
}

@Preview(name = "Exercise Guide - Sit Up (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ExerciseDetailEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ExerciseDetailScreen(
            exerciseKey = ExerciseType.SIT_UP.name,
            detail = PreviewExercisesMap[ExerciseType.SIT_UP.name],
        )
    }
}
