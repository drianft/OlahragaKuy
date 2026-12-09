package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus fitur kebugaran: Streak Harian, Latihan Terarah, Kostumisasi Latihan,
 * Pengingat Minum, dan Pelacak Langkah (ID ↔ EN).
 */
data class TrainingStrings(
    // 1. Streak Harian (StreakLogic, StreakRepository, StreakModels)
    val weekdayLabels: List<String>,
    val streakSubtitleCompletedToday: String,
    val streakSubtitleContinueToday: String,
    val streakSubtitleStart: String,
    val streakErrorLoadFailed: String,
    val streakErrorSaveFailed: String,
    val errorFirestoreConnectionFailed: String,
    val errorAccountNotLoggedIn: String,

    // 2. Satuan, Target & Label Kanonis Workout (GuidedWorkoutModels)
    val unitReps: String,
    val unitSeconds: String,
    val unitMinutes: String,
    val targetRepsTemplate: String,
    val targetSecondsTemplate: String,
    val targetMinutesTemplate: String,
    val dayTitleTemplate: String,
    val difficultyEasy: String,
    val difficultyMedium: String,
    val difficultyHard: String,
    val difficultyChallenging: String,
    val difficultyCustom: String,
    val categoryAbs: String,
    val categoryCore: String,
    val categoryLegsThighs: String,
    val categoryChestArms: String,
    val categoryCardio: String,
    val categoryGlutesCore: String,
    val categoryGeneral: String,

    // 3. Pesan Validasi & Error Repositori Latihan (GuidedWorkoutRepository & CustomWorkoutRepository)
    val errorLoadExercisesFailed: String,
    val errorLoadGuidedDaysFailed: String,
    val errorLoadGuidedProgressFailed: String,
    val errorSaveGuidedProgressFailed: String,
    val errorLoadCustomWorkoutsFailed: String,
    val errorLoginRequiredToSaveWorkout: String,
    val errorWorkoutNameEmpty: String,
    val errorSelectAtLeastOneExercise: String,
    val errorSaveCustomWorkoutFailed: String,
    val errorInvalidWorkoutData: String,
    val errorDeleteCustomWorkoutFailed: String,

    // 4. Beranda Latihan & Streak (TrainingHomeScreen & StreakModels)
    val streakCardTitle: String,
    val streakDaysUnit: String,
    val streakDayActiveStatus: String,
    val streakEmptyFallback: String,
    val streakSubtitleDefault: String,
    val streakDaysCountTemplate: String,
    val streakFlameContentDescription: String,
    val streakDayCompletedContentDescriptionTemplate: String,
    val streakDayIncompleteContentDescriptionTemplate: String,
    val routinesSectionTitle: String,
    val routineHomeWorkoutTitle: String,
    val routineHomeWorkoutDescription: String,
    val routineStepTrackerTitle: String,
    val routineStepTrackerDescription: String,
    val routineWaterReminderTitle: String,
    val routineWaterReminderDescription: String,
    val featureComingSoonTemplate: String,

    // 5. Menu Workout Rumahan (HomeWorkoutScreen)
    val homeWorkoutTitle: String,
    val guidedWorkoutTitle: String,
    val guidedWorkoutDescription: String,
    val customWorkoutTitle: String,
    val customWorkoutDescription: String,
    val openWorkoutModeContentDescriptionTemplate: String,

    // 6. Latihan Terarah, Panduan Gerakan & Seeder (GuidedWorkoutScreens & WorkoutCatalogSeeder)
    val guidedDaysSubtitle: String,
    val dayProgressOfTotalTemplate: String,
    val exerciseCountTemplate: String,
    val estimatedDurationTemplate: String,
    val statusCompletedLabel: String,
    val statusLockedLabel: String,
    val loadingFromFirestoreTitle: String,
    val loadingGuidedDaysDescription: String,
    val firestoreLoadFailedTitle: String,
    val firestoreEmptyDataTitle: String,
    val firestoreEmptyGuidedDescription: String,
    val uploadingLabel: String,
    val seedWorkoutDataButton: String,
    val lockedDayDialogTitle: String,
    val lockedDayMessageTemplate: String,
    val lockedDayContentDescriptionTemplate: String,
    val dayWordLabel: String,
    val startButton: String,
    val startWorkoutButton: String,
    val workoutSessionComingSoonTemplate: String,
    val dayDataUnavailableTitleTemplate: String,
    val dayDataUnavailableDescription: String,
    val workoutEstimateHeading: String,
    val metricKcalLabel: String,
    val metricMinutesLabel: String,
    val metricDifficultyLabel: String,
    val metricCategoryLabel: String,
    val viewExerciseGuideContentDescriptionTemplate: String,
    val exerciseGuideTitle: String,
    val exerciseGuideUnavailableTitle: String,
    val exerciseGuideUnavailableDescriptionTemplate: String,
    val seedStatusUploading: String,
    val seedStatusAlreadyAvailable: String,
    val seedStatusSuccessTemplate: String,
    val seedStatusFailedTemplate: String,
    val seedStatusCheckDaysFailedTemplate: String,
    val seedStatusCheckExercisesFailedTemplate: String,
    val seedAccessDeniedFallback: String,
    val seedGenericErrorFallback: String,

    // 7. Kostumisasi Latihan (CustomWorkoutScreens)
    val customLoadingWorkoutsTitle: String,
    val customLoadingWorkoutsDescription: String,
    val customLoadFailedTitle: String,
    val customEmptyWorkoutsTitle: String,
    val customEmptyWorkoutsDescription: String,
    val addWorkoutButton: String,
    val workoutDetailFallbackTitle: String,
    val deleteWorkoutContentDescription: String,
    val customWorkoutNotFoundTitle: String,
    val customWorkoutNotFoundDescription: String,
    val deleteWorkoutDialogTitle: String,
    val deleteWorkoutDialogMessageTemplate: String,
    val deleteWorkoutSuccessMessage: String,
    val saveWorkoutSuccessMessage: String,
    val createWorkoutTitle: String,
    val savingLabel: String,
    val saveWorkoutButton: String,
    val workoutNameLabel: String,
    val workoutNamePlaceholderTemplate: String,
    val pickExercisesLabel: String,
    val selectedExercisesCountTemplate: String,
    val loadingExercisesTitle: String,
    val loadingExercisesDescription: String,
    val loadExercisesFailedTitle: String,
    val emptyExercisesTitle: String,
    val emptyExercisesDescription: String,
    val exerciseSelectedContentDescription: String,
    val congratulationsTitle: String,
    val customWorkoutCreatedSubtitle: String,

    // 8. Sesi Latihan Aktif & Dialog (WorkoutSessionScreen)
    val sessionPerformExerciseLabel: String,
    val sessionRepetitionsLabel: String,
    val sessionSecondsLabel: String,
    val sessionMinutesLabel: String,
    val sessionExerciseProgressTemplate: String,
    val sessionGetReadyLabel: String,
    val sessionRestLabel: String,
    val sessionAddSecondsLabel: String,
    val sessionSkipLabel: String,
    val sessionPauseLabel: String,
    val sessionResumeLabel: String,
    val sessionPreviousLabel: String,
    val sessionStreakUpdatedMessage: String,
    val sessionCompletedSubtitle: String,
    val sessionQuitTitle: String,
    val sessionQuitMessage: String,
    val sessionQuitConfirmButton: String,
) {
    fun formatTargetReps(count: Int): String =
        String.format(Locale.ROOT, targetRepsTemplate, count)

    fun formatTargetSeconds(formattedClock: String): String =
        String.format(Locale.ROOT, targetSecondsTemplate, formattedClock)

    fun formatTargetMinutes(formattedClock: String): String =
        String.format(Locale.ROOT, targetMinutesTemplate, formattedClock)

    fun dayTitle(dayNumber: Int): String =
        String.format(Locale.ROOT, dayTitleTemplate, dayNumber)

    fun formatStreakDaysCount(days: Int): String =
        String.format(Locale.ROOT, streakDaysCountTemplate, days)

    fun formatStreakDayContentDescription(dayLabel: String, completed: Boolean): String =
        String.format(
            Locale.ROOT,
            if (completed) {
                streakDayCompletedContentDescriptionTemplate
            } else {
                streakDayIncompleteContentDescriptionTemplate
            },
            dayLabel,
        )

    fun formatFeatureComingSoon(featureTitle: String): String =
        String.format(Locale.ROOT, featureComingSoonTemplate, featureTitle)

    fun formatOpenWorkoutModeContentDescription(modeTitle: String): String =
        String.format(Locale.ROOT, openWorkoutModeContentDescriptionTemplate, modeTitle)

    fun formatDayProgressOfTotal(dayNumber: Int, totalDays: Int): String =
        String.format(Locale.ROOT, dayProgressOfTotalTemplate, dayNumber, totalDays)

    fun formatExerciseCount(count: Int): String =
        String.format(Locale.ROOT, exerciseCountTemplate, count)

    fun formatEstimatedDuration(durationLabel: String): String =
        String.format(Locale.ROOT, estimatedDurationTemplate, durationLabel)

    fun formatLockedDayMessage(requiredDay: Int, targetDay: Int): String =
        String.format(Locale.ROOT, lockedDayMessageTemplate, requiredDay, targetDay)

    fun formatLockedDayContentDescription(dayNumber: Int): String =
        String.format(Locale.ROOT, lockedDayContentDescriptionTemplate, dayNumber)

    fun formatWorkoutSessionComingSoon(dayTitle: String): String =
        String.format(Locale.ROOT, workoutSessionComingSoonTemplate, dayTitle)

    fun formatDayDataUnavailableTitle(dayNumber: Int): String =
        String.format(Locale.ROOT, dayDataUnavailableTitleTemplate, dayNumber)

    fun formatViewExerciseGuideContentDescription(exerciseName: String): String =
        String.format(Locale.ROOT, viewExerciseGuideContentDescriptionTemplate, exerciseName)

    fun formatExerciseGuideUnavailableDescription(exerciseKey: String): String =
        String.format(Locale.ROOT, exerciseGuideUnavailableDescriptionTemplate, exerciseKey)

    fun formatSeedStatusSuccess(exerciseCount: Int, dayCount: Int): String =
        String.format(Locale.ROOT, seedStatusSuccessTemplate, exerciseCount, dayCount)

    fun formatSeedStatusFailed(reason: String): String =
        String.format(Locale.ROOT, seedStatusFailedTemplate, reason)

    fun formatSeedStatusCheckDaysFailed(reason: String): String =
        String.format(Locale.ROOT, seedStatusCheckDaysFailedTemplate, reason)

    fun formatSeedStatusCheckExercisesFailed(reason: String): String =
        String.format(Locale.ROOT, seedStatusCheckExercisesFailedTemplate, reason)

    fun formatDeleteWorkoutDialogMessage(workoutName: String): String =
        String.format(Locale.ROOT, deleteWorkoutDialogMessageTemplate, workoutName)

    fun formatWorkoutNamePlaceholder(maxLength: Int): String =
        String.format(Locale.ROOT, workoutNamePlaceholderTemplate, maxLength)

    fun formatSelectedExercisesCount(count: Int): String =
        String.format(Locale.ROOT, selectedExercisesCountTemplate, count)

    fun formatSessionExerciseProgress(current: Int, total: Int): String =
        String.format(Locale.ROOT, sessionExerciseProgressTemplate, current, total)

    fun resolveStreakSubtitle(rawSubtitle: String): String {
        val clean = rawSubtitle.trim()
        if (clean.isEmpty()) return streakSubtitleDefault
        return when (clean) {
            TrainingStringsId.streakSubtitleDefault,
            TrainingStringsEn.streakSubtitleDefault,
            -> streakSubtitleDefault

            TrainingStringsId.streakSubtitleCompletedToday,
            TrainingStringsEn.streakSubtitleCompletedToday,
            -> streakSubtitleCompletedToday

            TrainingStringsId.streakSubtitleContinueToday,
            TrainingStringsEn.streakSubtitleContinueToday,
            -> streakSubtitleContinueToday

            TrainingStringsId.streakSubtitleStart,
            TrainingStringsEn.streakSubtitleStart,
            -> streakSubtitleStart

            else -> rawSubtitle
        }
    }

    fun difficultyLabel(rawDifficulty: String): String {
        val clean = rawDifficulty.trim()
        return when (clean.lowercase(Locale.ROOT)) {
            "mudah", "easy" -> difficultyEasy
            "sedang", "medium" -> difficultyMedium
            "sulit", "hard" -> difficultyHard
            "menantang", "challenging" -> difficultyChallenging
            "kostumisasi", "kustomisasi", "custom" -> difficultyCustom
            else -> clean.ifEmpty { difficultyEasy }
        }
    }

    fun exerciseCategoryLabel(rawCategory: String): String {
        val clean = rawCategory.trim()
        return when (clean.lowercase(Locale.ROOT)) {
            "" -> categoryGeneral
            "otot perut", "abs" -> categoryAbs
            "inti tubuh", "core" -> categoryCore
            "kaki & paha", "legs & thighs" -> categoryLegsThighs
            "dada & lengan", "chest & arms" -> categoryChestArms
            "kardio", "cardio" -> categoryCardio
            "pinggul & inti", "glutes & core" -> categoryGlutesCore
            "latihan umum", "general workout" -> categoryGeneral
            else -> clean
        }
    }
}

val TrainingStringsId = TrainingStrings(
    // 1. Streak Harian
    weekdayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
    streakSubtitleCompletedToday = "Target hari ini tercapai! Pertahankan streak anda.",
    streakSubtitleContinueToday = "Latihan atau jalan minimal 1 km hari ini agar streak berlanjut!",
    streakSubtitleStart = "Selesaikan latihan atau jalan minimal 1 km untuk mulai streak!",
    streakErrorLoadFailed = "Gagal memuat data streak dari Firestore.",
    streakErrorSaveFailed = "Gagal menyimpan streak ke Firestore.",
    errorFirestoreConnectionFailed = "Gagal terhubung ke Firestore.",
    errorAccountNotLoggedIn = "Akun belum login.",

    // 2. Satuan, Target & Label Kanonis Workout
    unitReps = "kali",
    unitSeconds = "detik",
    unitMinutes = "menit",
    targetRepsTemplate = "%d kali",
    targetSecondsTemplate = "%s detik",
    targetMinutesTemplate = "%s menit",
    dayTitleTemplate = "Hari %d",
    difficultyEasy = "Mudah",
    difficultyMedium = "Sedang",
    difficultyHard = "Sulit",
    difficultyChallenging = "Menantang",
    difficultyCustom = "Kostumisasi",
    categoryAbs = "Otot Perut",
    categoryCore = "Inti Tubuh",
    categoryLegsThighs = "Kaki & Paha",
    categoryChestArms = "Dada & Lengan",
    categoryCardio = "Kardio",
    categoryGlutesCore = "Pinggul & Inti",
    categoryGeneral = "Latihan Umum",

    // 3. Pesan Validasi & Error Repositori Latihan
    errorLoadExercisesFailed = "Gagal memuat workout_exercises dari Firestore.",
    errorLoadGuidedDaysFailed = "Gagal memuat guided_workout_days dari Firestore.",
    errorLoadGuidedProgressFailed = "Gagal memuat progres latihan dari Firestore.",
    errorSaveGuidedProgressFailed = "Gagal menyimpan progres latihan.",
    errorLoadCustomWorkoutsFailed = "Gagal memuat kostumisasi latihan dari Firestore.",
    errorLoginRequiredToSaveWorkout = "Silakan login terlebih dahulu untuk menyimpan latihan.",
    errorWorkoutNameEmpty = "Nama latihan tidak boleh kosong.",
    errorSelectAtLeastOneExercise = "Pilih minimal satu gerakan terlebih dahulu.",
    errorSaveCustomWorkoutFailed = "Gagal menyimpan latihan ke Firestore.",
    errorInvalidWorkoutData = "Data latihan tidak valid.",
    errorDeleteCustomWorkoutFailed = "Gagal menghapus latihan.",

    // 4. Beranda Latihan & Streak
    streakCardTitle = "Streak Latihan",
    streakDaysUnit = "Hari",
    streakDayActiveStatus = "Aktif",
    streakEmptyFallback = "Belum ada catatan streak",
    streakSubtitleDefault = "Pertahankan Streak Olahraga anda!",
    streakDaysCountTemplate = "%d Hari Beruntun",
    streakFlameContentDescription = "Streak Api",
    streakDayCompletedContentDescriptionTemplate = "%s selesai",
    streakDayIncompleteContentDescriptionTemplate = "%s belum selesai",
    routinesSectionTitle = "Rutinitas Olahraga",
    routineHomeWorkoutTitle = "Workout Rumahan",
    routineHomeWorkoutDescription = "Jaga badan anda tetap bugar dengan\nlatihan tubuh",
    routineStepTrackerTitle = "Pelacak Langkah",
    routineStepTrackerDescription = "Hitung setiap langkah yang anda\njalankan",
    routineWaterReminderTitle = "Pengingat Minum",
    routineWaterReminderDescription = "Jaga diri anda selalu terhidrasi",
    featureComingSoonTemplate = "Fitur %s segera hadir.",

    // 5. Menu Workout Rumahan
    homeWorkoutTitle = "Workout Rumahan",
    guidedWorkoutTitle = "Latihan Terarah",
    guidedWorkoutDescription = "Ikuti panduan latihan tersedia",
    customWorkoutTitle = "Kostumisasi Latihan",
    customWorkoutDescription = "Atur jadwal latihan anda sendiri",
    openWorkoutModeContentDescriptionTemplate = "Buka %s",

    // 6. Latihan Terarah, Panduan Gerakan & Seeder
    guidedDaysSubtitle = "Selesaikan latihan sebelumnya untuk membuka latihan berikutnya",
    dayProgressOfTotalTemplate = "Hari %1\$d dari %2\$d",
    exerciseCountTemplate = "%d gerakan",
    estimatedDurationTemplate = "Estimasi %s menit",
    statusCompletedLabel = "Selesai",
    statusLockedLabel = "Terkunci",
    loadingFromFirestoreTitle = "Memuat dari Firestore...",
    loadingGuidedDaysDescription = "Mengambil daftar hari dan progres akun dari Cloud Firestore.",
    firestoreLoadFailedTitle = "Gagal Memuat Data Firestore",
    firestoreEmptyDataTitle = "Belum Ada Data di Firestore",
    firestoreEmptyGuidedDescription = "Koleksi `workout_exercises` dan `guided_workout_days` di Firestore masih kosong.",
    uploadingLabel = "Mengunggah...",
    seedWorkoutDataButton = "Seed Data Latihan ke Firestore",
    lockedDayDialogTitle = "Latihan Terkunci",
    lockedDayMessageTemplate = "Selesaikan Hari %1\$d terlebih dahulu untuk membuka Hari %2\$d.",
    lockedDayContentDescriptionTemplate = "Hari %d terkunci",
    dayWordLabel = "Hari",
    startButton = "Mulai",
    startWorkoutButton = "Mulai Latihan",
    workoutSessionComingSoonTemplate = "Sesi latihan %s segera hadir.",
    dayDataUnavailableTitleTemplate = "Data Hari %d Belum Tersedia",
    dayDataUnavailableDescription = "Jadwal latihan hari ini belum ditemukan di koleksi `guided_workout_days` Firestore.",
    workoutEstimateHeading = "Estimasi Latihan",
    metricKcalLabel = "KKAL",
    metricMinutesLabel = "Menit",
    metricDifficultyLabel = "Kesulitan",
    metricCategoryLabel = "Kategori",
    viewExerciseGuideContentDescriptionTemplate = "Lihat panduan %s",
    exerciseGuideTitle = "Panduan Gerakan",
    exerciseGuideUnavailableTitle = "Panduan Gerakan Belum Tersedia",
    exerciseGuideUnavailableDescriptionTemplate = "Dokumen `%s` tidak ditemukan di koleksi `workout_exercises` Firestore.",
    seedStatusUploading = "Mengunggah data latihan ke Firestore...",
    seedStatusAlreadyAvailable = "Data latihan sudah tersedia di Firestore.",
    seedStatusSuccessTemplate = "Berhasil memasukkan %1\$d latihan & %2\$d hari ke Firestore.",
    seedStatusFailedTemplate = "Gagal seeding ke Firestore: %s",
    seedStatusCheckDaysFailedTemplate = "Gagal mengecek koleksi hari latihan: %s",
    seedStatusCheckExercisesFailedTemplate = "Gagal mengecek koleksi latihan: %s",
    seedAccessDeniedFallback = "Akses ditolak",
    seedGenericErrorFallback = "Error",

    // 7. Kostumisasi Latihan
    customLoadingWorkoutsTitle = "Memuat Kostumisasi Latihan...",
    customLoadingWorkoutsDescription = "Mengambil daftar latihan pribadimu dari Cloud Firestore.",
    customLoadFailedTitle = "Gagal Memuat Latihan",
    customEmptyWorkoutsTitle = "Belum Ada Latihan Kostumisasi",
    customEmptyWorkoutsDescription = "Buat rangkaian gerakan latihanmu sendiri dengan menekan tombol Tambah Latihan di bawah.",
    addWorkoutButton = "Tambah Latihan",
    workoutDetailFallbackTitle = "Detail Latihan",
    deleteWorkoutContentDescription = "Hapus latihan",
    customWorkoutNotFoundTitle = "Latihan Tidak Ditemukan",
    customWorkoutNotFoundDescription = "Data latihan kostumisasi ini belum tersedia atau sudah dihapus dari Firestore.",
    deleteWorkoutDialogTitle = "Hapus Latihan?",
    deleteWorkoutDialogMessageTemplate = "Latihan \"%s\" akan dihapus dari daftar kostumisasi kamu.",
    deleteWorkoutSuccessMessage = "Latihan berhasil dihapus.",
    saveWorkoutSuccessMessage = "Latihan berhasil disimpan.",
    createWorkoutTitle = "Tambah Latihan",
    savingLabel = "Menyimpan...",
    saveWorkoutButton = "Simpan Latihan",
    workoutNameLabel = "Nama Latihan",
    workoutNamePlaceholderTemplate = "Maksimal %d karakter",
    pickExercisesLabel = "Pilih Gerakan:",
    selectedExercisesCountTemplate = "%d dipilih",
    loadingExercisesTitle = "Memuat Gerakan dari Firestore...",
    loadingExercisesDescription = "Mengambil pilihan gerakan langsung dari koleksi `workout_exercises`.",
    loadExercisesFailedTitle = "Gagal Memuat Gerakan Firestore",
    emptyExercisesTitle = "Pilihan Gerakan Masih Kosong",
    emptyExercisesDescription = "Koleksi `workout_exercises` di Firestore belum berisi gerakan.",
    exerciseSelectedContentDescription = "Dipilih",
    congratulationsTitle = "Selamat",
    customWorkoutCreatedSubtitle = "Latihan pribadi kamu berhasil dibuat",

    // 8. Sesi Latihan Aktif & Dialog
    sessionPerformExerciseLabel = "Lakukan Gerakan",
    sessionRepetitionsLabel = "Repetisi",
    sessionSecondsLabel = "Detik",
    sessionMinutesLabel = "Menit",
    sessionExerciseProgressTemplate = "Gerakan %1\$d dari %2\$d",
    sessionGetReadyLabel = "Persiapan",
    sessionRestLabel = "Istirahat",
    sessionAddSecondsLabel = "+10d",
    sessionSkipLabel = "Lewati",
    sessionPauseLabel = "Jeda",
    sessionResumeLabel = "Lanjut",
    sessionPreviousLabel = "Sebelumnya",
    sessionStreakUpdatedMessage = "Streak harian kamu telah diperbarui.",
    sessionCompletedSubtitle = "Akun anda berhasil menyelesaikan latihan",
    sessionQuitTitle = "Menyerah?",
    sessionQuitMessage = "Apakah anda yakin ingin mengakhiri latihan?",
    sessionQuitConfirmButton = "Yakin",
)

val TrainingStringsEn = TrainingStrings(
    // 1. Daily Streak
    weekdayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    streakSubtitleCompletedToday = "Today's target reached! Keep your streak going.",
    streakSubtitleContinueToday = "Work out or walk at least 1 km today to keep your streak alive!",
    streakSubtitleStart = "Complete a workout or walk at least 1 km to start your streak!",
    streakErrorLoadFailed = "Failed to load streak data from Firestore.",
    streakErrorSaveFailed = "Failed to save streak to Firestore.",
    errorFirestoreConnectionFailed = "Failed to connect to Firestore.",
    errorAccountNotLoggedIn = "Account is not signed in.",

    // 2. Units, Targets & Canonical Workout Labels
    unitReps = "reps",
    unitSeconds = "sec",
    unitMinutes = "min",
    targetRepsTemplate = "%d reps",
    targetSecondsTemplate = "%s sec",
    targetMinutesTemplate = "%s min",
    dayTitleTemplate = "Day %d",
    difficultyEasy = "Easy",
    difficultyMedium = "Medium",
    difficultyHard = "Hard",
    difficultyChallenging = "Challenging",
    difficultyCustom = "Custom",
    categoryAbs = "Abs",
    categoryCore = "Core",
    categoryLegsThighs = "Legs & Thighs",
    categoryChestArms = "Chest & Arms",
    categoryCardio = "Cardio",
    categoryGlutesCore = "Glutes & Core",
    categoryGeneral = "General Workout",

    // 3. Workout Repository Validation & Error Messages
    errorLoadExercisesFailed = "Failed to load workout exercises from Firestore.",
    errorLoadGuidedDaysFailed = "Failed to load guided workout days from Firestore.",
    errorLoadGuidedProgressFailed = "Failed to load workout progress from Firestore.",
    errorSaveGuidedProgressFailed = "Failed to save workout progress.",
    errorLoadCustomWorkoutsFailed = "Failed to load custom workouts from Firestore.",
    errorLoginRequiredToSaveWorkout = "Please log in first to save a workout.",
    errorWorkoutNameEmpty = "Workout name cannot be empty.",
    errorSelectAtLeastOneExercise = "Select at least one exercise first.",
    errorSaveCustomWorkoutFailed = "Failed to save workout to Firestore.",
    errorInvalidWorkoutData = "Invalid workout data.",
    errorDeleteCustomWorkoutFailed = "Failed to delete workout.",

    // 4. Training Home & Streak
    streakCardTitle = "Workout Streak",
    streakDaysUnit = "Days",
    streakDayActiveStatus = "Active",
    streakEmptyFallback = "No streak records yet",
    streakSubtitleDefault = "Keep your workout streak going!",
    streakDaysCountTemplate = "%d-Day Streak",
    streakFlameContentDescription = "Streak Flame",
    streakDayCompletedContentDescriptionTemplate = "%s completed",
    streakDayIncompleteContentDescriptionTemplate = "%s not completed",
    routinesSectionTitle = "Workout Routines",
    routineHomeWorkoutTitle = "Home Workout",
    routineHomeWorkoutDescription = "Keep your body fit with\nbodyweight workouts",
    routineStepTrackerTitle = "Step Tracker",
    routineStepTrackerDescription = "Count every step you\ntake",
    routineWaterReminderTitle = "Drink Reminder",
    routineWaterReminderDescription = "Keep yourself hydrated every day",
    featureComingSoonTemplate = "%s feature is coming soon.",

    // 5. Home Workout Menu
    homeWorkoutTitle = "Home Workout",
    guidedWorkoutTitle = "Guided Workout",
    guidedWorkoutDescription = "Follow available guided plans",
    customWorkoutTitle = "Custom Workout",
    customWorkoutDescription = "Create your own workout schedule",
    openWorkoutModeContentDescriptionTemplate = "Open %s",

    // 6. Guided Workout, Exercise Guide & Seeder
    guidedDaysSubtitle = "Complete the previous workout to unlock the next one",
    dayProgressOfTotalTemplate = "Day %1\$d of %2\$d",
    exerciseCountTemplate = "%d exercises",
    estimatedDurationTemplate = "Est. %s min",
    statusCompletedLabel = "Completed",
    statusLockedLabel = "Locked",
    loadingFromFirestoreTitle = "Loading from Firestore...",
    loadingGuidedDaysDescription = "Fetching workout days and your account progress from Cloud Firestore.",
    firestoreLoadFailedTitle = "Failed to Load Firestore Data",
    firestoreEmptyDataTitle = "No Data in Firestore Yet",
    firestoreEmptyGuidedDescription = "The `workout_exercises` and `guided_workout_days` collections in Firestore are still empty.",
    uploadingLabel = "Uploading...",
    seedWorkoutDataButton = "Seed Workout Data to Firestore",
    lockedDayDialogTitle = "Workout Locked",
    lockedDayMessageTemplate = "Complete Day %1\$d first to unlock Day %2\$d.",
    lockedDayContentDescriptionTemplate = "Day %d locked",
    dayWordLabel = "Day",
    startButton = "Start",
    startWorkoutButton = "Start Workout",
    workoutSessionComingSoonTemplate = "%s workout session is coming soon.",
    dayDataUnavailableTitleTemplate = "Day %d Data Unavailable",
    dayDataUnavailableDescription = "This day's workout plan was not found in the Firestore `guided_workout_days` collection.",
    workoutEstimateHeading = "Workout Estimate",
    metricKcalLabel = "KCAL",
    metricMinutesLabel = "Minutes",
    metricDifficultyLabel = "Difficulty",
    metricCategoryLabel = "Category",
    viewExerciseGuideContentDescriptionTemplate = "View %s guide",
    exerciseGuideTitle = "Exercise Guide",
    exerciseGuideUnavailableTitle = "Exercise Guide Unavailable",
    exerciseGuideUnavailableDescriptionTemplate = "Document `%s` was not found in the Firestore `workout_exercises` collection.",
    seedStatusUploading = "Uploading workout data to Firestore...",
    seedStatusAlreadyAvailable = "Workout data is already available in Firestore.",
    seedStatusSuccessTemplate = "Successfully added %1\$d exercises & %2\$d days to Firestore.",
    seedStatusFailedTemplate = "Failed to seed to Firestore: %s",
    seedStatusCheckDaysFailedTemplate = "Failed to check guided days collection: %s",
    seedStatusCheckExercisesFailedTemplate = "Failed to check exercises collection: %s",
    seedAccessDeniedFallback = "Access denied",
    seedGenericErrorFallback = "Error",

    // 7. Custom Workouts
    customLoadingWorkoutsTitle = "Loading Custom Workouts...",
    customLoadingWorkoutsDescription = "Fetching your personal workouts from Cloud Firestore.",
    customLoadFailedTitle = "Failed to Load Workouts",
    customEmptyWorkoutsTitle = "No Custom Workouts Yet",
    customEmptyWorkoutsDescription = "Build your own exercise routine by tapping Create Workout below.",
    addWorkoutButton = "Create Workout",
    workoutDetailFallbackTitle = "Workout Detail",
    deleteWorkoutContentDescription = "Delete workout",
    customWorkoutNotFoundTitle = "Workout Not Found",
    customWorkoutNotFoundDescription = "This custom workout is unavailable or has been deleted from Firestore.",
    deleteWorkoutDialogTitle = "Delete Workout?",
    deleteWorkoutDialogMessageTemplate = "Workout \"%s\" will be removed from your custom list.",
    deleteWorkoutSuccessMessage = "Workout deleted successfully.",
    saveWorkoutSuccessMessage = "Workout saved successfully.",
    createWorkoutTitle = "Create Workout",
    savingLabel = "Saving...",
    saveWorkoutButton = "Save Workout",
    workoutNameLabel = "Workout Name",
    workoutNamePlaceholderTemplate = "Maximum %d characters",
    pickExercisesLabel = "Select Exercises:",
    selectedExercisesCountTemplate = "%d selected",
    loadingExercisesTitle = "Loading Exercises from Firestore...",
    loadingExercisesDescription = "Fetching exercise options directly from the `workout_exercises` collection.",
    loadExercisesFailedTitle = "Failed to Load Firestore Exercises",
    emptyExercisesTitle = "Exercise List Is Empty",
    emptyExercisesDescription = "The `workout_exercises` collection in Firestore has no exercises yet.",
    exerciseSelectedContentDescription = "Selected",
    congratulationsTitle = "Congratulations",
    customWorkoutCreatedSubtitle = "Your custom workout has been created",

    // 8. Active Workout Session & Dialogs
    sessionPerformExerciseLabel = "Perform Exercise",
    sessionRepetitionsLabel = "Repetitions",
    sessionSecondsLabel = "Seconds",
    sessionMinutesLabel = "Minutes",
    sessionExerciseProgressTemplate = "Exercise %1\$d of %2\$d",
    sessionGetReadyLabel = "Get Ready",
    sessionRestLabel = "Rest",
    sessionAddSecondsLabel = "+10s",
    sessionSkipLabel = "Skip",
    sessionPauseLabel = "Pause",
    sessionResumeLabel = "Resume",
    sessionPreviousLabel = "Previous",
    sessionStreakUpdatedMessage = "Your daily streak has been updated.",
    sessionCompletedSubtitle = "You have successfully completed the workout",
    sessionQuitTitle = "Give Up?",
    sessionQuitMessage = "Are you sure you want to end this workout?",
    sessionQuitConfirmButton = "Quit",
)

val AppStrings.training: TrainingStrings
    get() = if (language == AppLanguage.EN) TrainingStringsEn else TrainingStringsId

/**
 * Terjemahan EN untuk 8 gerakan standar dari `WorkoutCatalogSeeder` pada lapisan tampilan UI.
 * Data kanonis di Firestore tetap aman; untuk ID atau exerciseId non-standar selalu fallback ke teks Firestore.
 */
data class LocalizedExerciseCopy(
    val name: String,
    val description: String,
    val steps: List<String>,
)

private val StandardExercisesEn: Map<String, LocalizedExerciseCopy> = mapOf(
    "SIT_UP" to LocalizedExerciseCopy(
        name = "Sit Up",
        description = "Builds abdominal strength and helps maintain core stability for beginners.",
        steps = listOf(
            "Lie flat on your back with knees bent and feet flat on the floor.",
            "Place your hands behind your head or cross them over your chest.",
            "Slowly lift your upper body toward your knees while tightening your abs.",
            "Lower your body back down slowly until it touches the floor.",
            "Repeat for the target number of repetitions.",
        ),
    ),
    "PLANK_LURUS" to LocalizedExerciseCopy(
        name = "Straight Plank",
        description = "A static exercise that strengthens your core, shoulders, and back posture with no equipment needed.",
        steps = listOf(
            "Start face down with both palms placed directly under your shoulders.",
            "Extend both legs straight back, balancing on the tips of your toes.",
            "Keep your body in a straight line from head to heels without dropping your hips.",
            "Engage your core and breathe steadily throughout the duration.",
            "Gently lower your knees once the timer finishes.",
        ),
    ),
    "SQUAT" to LocalizedExerciseCopy(
        name = "Squat",
        description = "Strengthens your quads, hamstrings, and hips while improving balance.",
        steps = listOf(
            "Stand tall with your feet shoulder-width apart and toes slightly turned out.",
            "Extend both arms forward at chest height to help keep your balance.",
            "Bend your knees and push your hips back as if sitting down until your thighs are parallel to the floor.",
            "Keep your back upright and make sure your knees do not go past your toes.",
            "Press through your heels to stand back up, then repeat for the target reps.",
        ),
    ),
    "PUSH_UP" to LocalizedExerciseCopy(
        name = "Push Up",
        description = "Effectively builds chest, shoulder, and tricep strength at home.",
        steps = listOf(
            "Start in a straight plank position with your palms slightly wider than shoulder-width.",
            "Tighten your core so your hips and back stay aligned.",
            "Slowly bend your elbows and lower your chest toward the floor.",
            "Push through both hands until your arms are straight again.",
            "Repeat at a controlled pace (beginners may rest on their knees).",
        ),
    ),
    "JUMPING_JACK" to LocalizedExerciseCopy(
        name = "Jumping Jack",
        description = "A light cardio movement to raise your heart rate, boost stamina, and warm up your whole body.",
        steps = listOf(
            "Stand upright with your feet together and arms at your sides.",
            "Jump lightly while spreading your feet shoulder-width apart.",
            "At the same time, raise both arms overhead.",
            "Jump again to bring your feet back together and lower your arms to the start position.",
            "Continue rhythmically for the target duration or repetitions.",
        ),
    ),
    "LUNGES" to LocalizedExerciseCopy(
        name = "Lunges",
        description = "Trains leg strength alternately to improve knee stability, thighs, and glutes.",
        steps = listOf(
            "Stand upright with your feet hip-width apart and hands on your hips.",
            "Step one foot forward and lower your body until both knees form 90-degree angles.",
            "Keep your front knee aligned over your ankle and your chest upright.",
            "Push off your front foot to return to the starting standing position.",
            "Alternate with the other leg and repeat for the target reps.",
        ),
    ),
    "GLUTE_BRIDGE" to LocalizedExerciseCopy(
        name = "Glute Bridge",
        description = "Activates your hips, glutes, and lower back with minimal pressure on your knees.",
        steps = listOf(
            "Lie on your back with your knees bent and feet flat on the floor.",
            "Place both arms straight at your sides with palms facing down.",
            "Slowly lift your hips until your shoulders, hips, and knees form a straight line.",
            "Pause briefly at the top while squeezing your glutes and core.",
            "Lower your hips slowly back to the floor, then repeat for the target reps.",
        ),
    ),
    "MOUNTAIN_CLIMBER" to LocalizedExerciseCopy(
        name = "Mountain Climber",
        description = "Combines cardio and abs training to burn calories and improve agility.",
        steps = listOf(
            "Start in a straight plank position with both hands directly under your shoulders.",
            "Drive one knee toward your chest quickly while staying in control.",
            "Return that foot back while immediately driving the other knee toward your chest.",
            "Keep your hips steady and avoid lifting them too high while alternating.",
            "Maintain a steady rhythm until the timer finishes.",
        ),
    ),
)

private val GuidedDayFocusDescriptionsEn: Map<String, String> = mapOf(
    "Pengenalan latihan dasar otot perut, inti tubuh, dan kaki untuk pemula." to
        "Introduction to basic abs, core, and leg exercises for beginners.",
    "Kombinasi kardio ringan dan kekuatan kaki untuk meningkatkan daya tahan tubuh." to
        "A mix of light cardio and leg strength to boost stamina.",
    "Latihan tubuh bagian atas dan otot perut untuk membangun kekuatan inti." to
        "Upper body and abs training to build core strength.",
    "Fokus mobilitas kaki, pinggul, serta pembakaran kalori menyeluruh." to
        "Focused on leg and hip mobility along with full-body calorie burn.",
    "Latihan seluruh tubuh seimbang untuk menjaga konsistensi harian." to
        "Balanced full-body workout to build daily consistency.",
)

private fun defaultGuidedDayDescriptionEn(dayNumber: Int): String? {
    if (dayNumber !in (1..30)) return null
    return when {
        dayNumber == 1 ->
            "Introduction to basic abs, core, and leg exercises for beginners."
        dayNumber % 4 == 0 ->
            "A mix of light cardio and leg strength to boost stamina."
        dayNumber % 4 == 2 ->
            "Upper body and abs training to build core strength."
        dayNumber % 4 == 3 ->
            "Focused on leg and hip mobility along with full-body calorie burn."
        else ->
            "Balanced full-body workout to build daily consistency."
    }
}

fun localizedExerciseName(
    exerciseId: String,
    fallbackName: String,
    strings: AppStrings,
): String {
    if (strings.language == AppLanguage.ID) return fallbackName
    val normalizedId = exerciseId.trim().uppercase(Locale.ROOT)
    return StandardExercisesEn[normalizedId]?.name ?: fallbackName
}

fun localizedExerciseDescription(
    exerciseId: String,
    fallbackDescription: String,
    strings: AppStrings,
): String {
    if (strings.language == AppLanguage.ID) return fallbackDescription
    val normalizedId = exerciseId.trim().uppercase(Locale.ROOT)
    return StandardExercisesEn[normalizedId]?.description ?: fallbackDescription
}

fun localizedExerciseInstructions(
    exerciseId: String,
    fallbackInstructions: List<String>,
    strings: AppStrings,
): List<String> {
    if (strings.language == AppLanguage.ID) return fallbackInstructions
    val normalizedId = exerciseId.trim().uppercase(Locale.ROOT)
    return StandardExercisesEn[normalizedId]?.steps ?: fallbackInstructions
}

fun localizedGuidedDayTitle(
    dayNumber: Int,
    fallbackTitle: String,
    strings: AppStrings,
): String {
    val clean = fallbackTitle.trim()
    if (clean.isEmpty()) return strings.training.dayTitle(dayNumber)
    if (strings.language == AppLanguage.ID) return fallbackTitle
    return if (
        clean.equals("Hari $dayNumber", ignoreCase = true) ||
        clean.equals("Day $dayNumber", ignoreCase = true)
    ) {
        strings.training.dayTitle(dayNumber)
    } else {
        fallbackTitle
    }
}

fun localizedGuidedDayDescription(
    dayNumber: Int,
    fallbackDescription: String,
    strings: AppStrings,
): String {
    if (strings.language == AppLanguage.ID) return fallbackDescription
    val clean = fallbackDescription.trim()
    if (clean.isEmpty()) return defaultGuidedDayDescriptionEn(dayNumber) ?: fallbackDescription
    return GuidedDayFocusDescriptionsEn[clean] ?: fallbackDescription
}

/**
 * Kamus fitur Pengingat Minum: model, formatter jadwal, notifikasi, layar utama, dan editor alarm (ID ↔ EN).
 */
data class DrinkReminderStrings(
    // 1. Default kanonis, hari, countdown, interval & ringkasan pengulangan
    val defaultAlarmLabel: String,
    val defaultRingtoneTitle: String,
    val systemDefaultRingtoneLabel: String,
    val customRingtoneLabel: String,
    val silentRingtoneLabel: String,
    val noActiveAlarmText: String,
    val nextAlarmInTemplate: String,
    val volumeMlUnit: String,
    val hydrationProgressTemplate: String,
    val intervalHoursMinutesTemplate: String,
    val intervalHoursTemplate: String,
    val intervalMinutesTemplate: String,
    val repeatDaily: String,
    val repeatOnce: String,
    val repeatCustomDays: String,
    val weekdayShortLabels: List<String>,
    val scheduleModeInterval: String,
    val scheduleModeSpecificTime: String,

    // 2. Kanal & konten notifikasi (DrinkReminderScheduler & DrinkReminderReceivers)
    val channelNameBase: String,
    val channelNoVibrationSuffix: String,
    val channelDescription: String,
    val notificationProgressBodyTemplate: String,
    val notificationEncouragementLine: String,
    val notificationLogDrinkActionTemplate: String,

    // 3. Layar utama Pengingat Minum (DrinkReminderScreen)
    val screenTitle: String,
    val notificationPermissionTitle: String,
    val notificationPermissionMessage: String,
    val allowPermissionButton: String,
    val todayHydrationTitle: String,
    val targetBadgeTemplate: String,
    val editDailyTargetContentDescription: String,
    val dailyTargetReachedText: String,
    val remainingVolumeTemplate: String,
    val decreaseDrinkContentDescriptionTemplate: String,
    val drinkStepLabelTemplate: String,
    val drinkActionButtonTemplate: String,
    val yourAlarmsSectionTitle: String,
    val activeAlarmsCountTemplate: String,
    val addAlarmButton: String,
    val deleteAlarmContentDescription: String,
    val emptyAlarmsTitle: String,
    val emptyAlarmsDescription: String,
    val deleteAlarmDialogTitle: String,
    val deleteAlarmDialogMessageTemplate: String,
    val dailyTargetDialogTitle: String,
    val dailyTargetDialogPrompt: String,
    val dailyTargetCustomInputLabel: String,
    val dailyTargetErrorEmpty: String,
    val dailyTargetErrorDigitsOnly: String,
    val dailyTargetErrorMinTemplate: String,
    val dailyTargetErrorMaxTemplate: String,

    // 4. Layar editor alarm Pengingat Minum (DrinkAlarmEditorScreen)
    val addAlarmTitle: String,
    val editAlarmTitle: String,
    val saveAlarmButton: String,
    val saveChangesButton: String,
    val scheduleSummaryTitle: String,
    val frequencyTitle: String,
    val preset30Min: String,
    val preset1Hour: String,
    val preset2Hours: String,
    val customIntervalTitle: String,
    val hourUnitLabel: String,
    val minuteUnitLabel: String,
    val minIntervalHint: String,
    val activeHoursTitle: String,
    val activeHoursDescription: String,
    val activeStartCaption: String,
    val activeEndCaption: String,
    val activeStartPickerTitle: String,
    val activeEndPickerTitle: String,
    val changeTimeContentDescriptionTemplate: String,
    val pickReminderTimeTitle: String,
    val pickViaDigitalClockButton: String,
    val incrementUnitContentDescriptionTemplate: String,
    val decrementUnitContentDescriptionTemplate: String,
    val repeatSectionTitle: String,
    val minOneActiveDayHint: String,
    val reminderSettingsTitle: String,
    val reminderLabelFieldLabel: String,
    val ringtoneTitle: String,
    val pickRingtoneContentDescription: String,
    val pickRingtoneIntentTitle: String,
    val vibrateTitle: String,
    val vibrateDescription: String,
    val selectAction: String,
    val alarmUpdatedSuccessMessage: String,
    val alarmAddedSuccessMessage: String,
    val congratulationsTitle: String,
) {
    fun formatNextAlarmIn(formattedClock: String): String =
        String.format(Locale.ROOT, nextAlarmInTemplate, formattedClock)

    fun formatHydrationProgress(consumedFormatted: String, targetFormatted: String): String =
        String.format(Locale.ROOT, hydrationProgressTemplate, consumedFormatted, targetFormatted)

    fun formatIntervalDuration(hours: Int, minutes: Int): String = when {
        hours > 0 && minutes > 0 ->
            String.format(Locale.ROOT, intervalHoursMinutesTemplate, hours, minutes)
        hours > 0 ->
            String.format(Locale.ROOT, intervalHoursTemplate, hours)
        else ->
            String.format(Locale.ROOT, intervalMinutesTemplate, minutes)
    }

    fun dayShortLabel(isoDayOfWeek: Int): String =
        weekdayShortLabels.getOrNull(isoDayOfWeek - 1).orEmpty()

    fun formatNotificationProgressBody(progressText: String): String =
        String.format(Locale.ROOT, notificationProgressBodyTemplate, progressText)

    fun formatNotificationBigText(progressText: String): String =
        "${formatNotificationProgressBody(progressText)}\n$notificationEncouragementLine"

    fun formatNotificationLogDrinkAction(deltaMl: Int): String =
        String.format(Locale.ROOT, notificationLogDrinkActionTemplate, deltaMl)

    fun formatChannelName(ringtoneTitle: String?, vibrate: Boolean): String = buildString {
        append(channelNameBase)
        if (!ringtoneTitle.isNullOrBlank()) {
            append(" • ")
            append(ringtoneTitle.take(24))
        }
        if (!vibrate) {
            append(channelNoVibrationSuffix)
        }
    }

    fun formatTargetBadge(formattedTargetMl: String): String =
        String.format(Locale.ROOT, targetBadgeTemplate, formattedTargetMl)

    fun formatRemainingVolume(formattedRemainingMl: String): String =
        String.format(Locale.ROOT, remainingVolumeTemplate, formattedRemainingMl)

    fun formatDecreaseDrinkContentDescription(deltaMl: Int): String =
        String.format(Locale.ROOT, decreaseDrinkContentDescriptionTemplate, deltaMl)

    fun formatDrinkStepLabel(deltaMl: Int): String =
        String.format(Locale.ROOT, drinkStepLabelTemplate, deltaMl)

    fun formatDrinkActionButton(deltaMl: Int): String =
        String.format(Locale.ROOT, drinkActionButtonTemplate, deltaMl)

    fun formatActiveAlarmsCount(count: Int): String =
        String.format(Locale.ROOT, activeAlarmsCountTemplate, count)

    fun formatDeleteAlarmDialogMessage(alarmLabel: String, scheduleSummary: String): String =
        String.format(Locale.ROOT, deleteAlarmDialogMessageTemplate, alarmLabel, scheduleSummary)

    fun formatDailyTargetErrorMin(formattedMinMl: String): String =
        String.format(Locale.ROOT, dailyTargetErrorMinTemplate, formattedMinMl)

    fun formatDailyTargetErrorMax(formattedMaxMl: String): String =
        String.format(Locale.ROOT, dailyTargetErrorMaxTemplate, formattedMaxMl)

    fun formatChangeTimeContentDescription(caption: String): String =
        String.format(Locale.ROOT, changeTimeContentDescriptionTemplate, caption)

    fun formatIncrementUnitContentDescription(unitLabel: String): String =
        String.format(Locale.ROOT, incrementUnitContentDescriptionTemplate, unitLabel)

    fun formatDecrementUnitContentDescription(unitLabel: String): String =
        String.format(Locale.ROOT, decrementUnitContentDescriptionTemplate, unitLabel)
}

val DrinkReminderStringsId = DrinkReminderStrings(
    // 1. Default kanonis, hari, countdown, interval & ringkasan pengulangan
    defaultAlarmLabel = "Waktunya Minum Air!",
    defaultRingtoneTitle = "Default Notifikasi",
    systemDefaultRingtoneLabel = "Default Sistem",
    customRingtoneLabel = "Nada Kustom",
    silentRingtoneLabel = "Hening",
    noActiveAlarmText = "Belum ada alarm aktif",
    nextAlarmInTemplate = "Alarm selanjutnya dalam %s",
    volumeMlUnit = "ml",
    hydrationProgressTemplate = "%1\$s / %2\$s ml",
    intervalHoursMinutesTemplate = "%1\$d Jam %2\$d Menit sekali",
    intervalHoursTemplate = "%d Jam sekali",
    intervalMinutesTemplate = "%d Menit sekali",
    repeatDaily = "Harian",
    repeatOnce = "Sekali",
    repeatCustomDays = "Pilih Hari",
    weekdayShortLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
    scheduleModeInterval = "Interval",
    scheduleModeSpecificTime = "Jam Tertentu",

    // 2. Kanal & konten notifikasi
    channelNameBase = "Pengingat Minum",
    channelNoVibrationSuffix = " (Tanpa Getar)",
    channelDescription = "Notifikasi jadwal pengingat minum air OlahragaKuy",
    notificationProgressBodyTemplate = "Progres hari ini: %s",
    notificationEncouragementLine = "Yuk luangkan sejenak untuk minum segelas air.",
    notificationLogDrinkActionTemplate = "Sudah Minum (+%d ml)",

    // 3. Layar utama Pengingat Minum
    screenTitle = "Pengingat Minum",
    notificationPermissionTitle = "Izin notifikasi belum aktif",
    notificationPermissionMessage = "Aktifkan agar pengingat minum bisa muncul tepat waktu.",
    allowPermissionButton = "Izinkan",
    todayHydrationTitle = "Progres Hidrasi Hari Ini",
    targetBadgeTemplate = "Target %s ml",
    editDailyTargetContentDescription = "Ubah target harian",
    dailyTargetReachedText = "Target harian tercapai!",
    remainingVolumeTemplate = "Sisa %s ml lagi",
    decreaseDrinkContentDescriptionTemplate = "Kurangi %d ml",
    drinkStepLabelTemplate = "%d ml",
    drinkActionButtonTemplate = "Minum (+%d ml)",
    yourAlarmsSectionTitle = "Alarm minum anda",
    activeAlarmsCountTemplate = "%d aktif",
    addAlarmButton = "+ Tambah Alarm",
    deleteAlarmContentDescription = "Hapus alarm",
    emptyAlarmsTitle = "Belum ada alarm minum",
    emptyAlarmsDescription = "Tambahkan pengingat pertama dengan mode Interval atau Jam Tertentu agar tubuh tetap terhidrasi.",
    deleteAlarmDialogTitle = "Hapus Alarm?",
    deleteAlarmDialogMessageTemplate = "Pengingat \"%1\$s\" (%2\$s) akan dihapus dan tidak lagi berbunyi.",
    dailyTargetDialogTitle = "Target Minum Harian",
    dailyTargetDialogPrompt = "Pilih preset cepat atau masukkan target harian anda (ml):",
    dailyTargetCustomInputLabel = "Target custom (ml)",
    dailyTargetErrorEmpty = "Masukkan target minum harian",
    dailyTargetErrorDigitsOnly = "Gunakan angka saja",
    dailyTargetErrorMinTemplate = "Minimal %s ml",
    dailyTargetErrorMaxTemplate = "Maksimal %s ml",

    // 4. Layar editor alarm Pengingat Minum
    addAlarmTitle = "Tambah Alarm",
    editAlarmTitle = "Edit Alarm",
    saveAlarmButton = "Simpan Alarm",
    saveChangesButton = "Simpan Perubahan",
    scheduleSummaryTitle = "Ringkasan Jadwal",
    frequencyTitle = "Frekuensi Pengingat",
    preset30Min = "30 mnt",
    preset1Hour = "1 jam",
    preset2Hours = "2 jam",
    customIntervalTitle = "Atur Custom (Jam : Menit)",
    hourUnitLabel = "Jam",
    minuteUnitLabel = "Menit",
    minIntervalHint = "Minimal 1 menit untuk pengujian cepat",
    activeHoursTitle = "Jam Aktif",
    activeHoursDescription = "Pengingat hanya berbunyi pada rentang jam ini agar tidak mengganggu waktu tidur.",
    activeStartCaption = "Mulai",
    activeEndCaption = "Selesai",
    activeStartPickerTitle = "Jam Aktif Mulai",
    activeEndPickerTitle = "Jam Aktif Selesai",
    changeTimeContentDescriptionTemplate = "Ubah %s",
    pickReminderTimeTitle = "Pilih Jam Pengingat",
    pickViaDigitalClockButton = "Pilih lewat Jam Digital",
    incrementUnitContentDescriptionTemplate = "Tambah %s",
    decrementUnitContentDescriptionTemplate = "Kurangi %s",
    repeatSectionTitle = "Ulangi",
    minOneActiveDayHint = "Minimal pilih 1 hari aktif",
    reminderSettingsTitle = "Pengaturan Pengingat",
    reminderLabelFieldLabel = "Label pengingat",
    ringtoneTitle = "Nada Dering",
    pickRingtoneContentDescription = "Pilih Nada Dering",
    pickRingtoneIntentTitle = "Pilih Nada Pengingat Minum",
    vibrateTitle = "Getar",
    vibrateDescription = "Getarkan perangkat saat notifikasi muncul",
    selectAction = "Pilih",
    alarmUpdatedSuccessMessage = "Pengingat minum anda berhasil diperbarui",
    alarmAddedSuccessMessage = "Pengingat minum anda berhasil ditambahkan",
    congratulationsTitle = "Selamat",
)

val DrinkReminderStringsEn = DrinkReminderStrings(
    // 1. Canonical defaults, days, countdown, interval & repeat summaries
    defaultAlarmLabel = "Time to Drink Water!",
    defaultRingtoneTitle = "Default Notification",
    systemDefaultRingtoneLabel = "System Default",
    customRingtoneLabel = "Custom Tone",
    silentRingtoneLabel = "Silent",
    noActiveAlarmText = "No active alarms yet",
    nextAlarmInTemplate = "Next alarm in %s",
    volumeMlUnit = "ml",
    hydrationProgressTemplate = "%1\$s / %2\$s ml",
    intervalHoursMinutesTemplate = "Every %1\$d hr %2\$d min",
    intervalHoursTemplate = "Every %d hr",
    intervalMinutesTemplate = "Every %d min",
    repeatDaily = "Daily",
    repeatOnce = "Once",
    repeatCustomDays = "Custom Days",
    weekdayShortLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    scheduleModeInterval = "Interval",
    scheduleModeSpecificTime = "Specific Time",

    // 2. Notification channel & payload
    channelNameBase = "Drink Reminder",
    channelNoVibrationSuffix = " (No Vibration)",
    channelDescription = "OlahragaKuy water drink reminder notifications",
    notificationProgressBodyTemplate = "Today's progress: %s",
    notificationEncouragementLine = "Take a moment to drink a glass of water.",
    notificationLogDrinkActionTemplate = "Drank Water (+%d ml)",

    // 3. Drink Reminder main screen
    screenTitle = "Drink Reminder",
    notificationPermissionTitle = "Notification permission is off",
    notificationPermissionMessage = "Enable notifications so drink reminders arrive on time.",
    allowPermissionButton = "Allow",
    todayHydrationTitle = "Today's Hydration Progress",
    targetBadgeTemplate = "Target %s ml",
    editDailyTargetContentDescription = "Edit daily target",
    dailyTargetReachedText = "Daily target reached!",
    remainingVolumeTemplate = "%s ml left",
    decreaseDrinkContentDescriptionTemplate = "Decrease %d ml",
    drinkStepLabelTemplate = "%d ml",
    drinkActionButtonTemplate = "Drink (+%d ml)",
    yourAlarmsSectionTitle = "Your drink alarms",
    activeAlarmsCountTemplate = "%d active",
    addAlarmButton = "+ Add Alarm",
    deleteAlarmContentDescription = "Delete alarm",
    emptyAlarmsTitle = "No drink alarms yet",
    emptyAlarmsDescription = "Add your first reminder in Interval or Specific Time mode to stay hydrated.",
    deleteAlarmDialogTitle = "Delete Alarm?",
    deleteAlarmDialogMessageTemplate = "Reminder \"%1\$s\" (%2\$s) will be deleted and will no longer ring.",
    dailyTargetDialogTitle = "Daily Hydration Target",
    dailyTargetDialogPrompt = "Choose a quick preset or enter your daily target (ml):",
    dailyTargetCustomInputLabel = "Custom target (ml)",
    dailyTargetErrorEmpty = "Enter your daily hydration target",
    dailyTargetErrorDigitsOnly = "Use numbers only",
    dailyTargetErrorMinTemplate = "Minimum %s ml",
    dailyTargetErrorMaxTemplate = "Maximum %s ml",

    // 4. Drink Alarm Editor screen
    addAlarmTitle = "Add Alarm",
    editAlarmTitle = "Edit Alarm",
    saveAlarmButton = "Save Alarm",
    saveChangesButton = "Save Changes",
    scheduleSummaryTitle = "Schedule Summary",
    frequencyTitle = "Reminder Frequency",
    preset30Min = "30 min",
    preset1Hour = "1 hr",
    preset2Hours = "2 hr",
    customIntervalTitle = "Custom Interval (Hours : Minutes)",
    hourUnitLabel = "Hour",
    minuteUnitLabel = "Minute",
    minIntervalHint = "Minimum 1 minute for quick testing",
    activeHoursTitle = "Active Hours",
    activeHoursDescription = "Reminders only ring within these hours so they won't disturb your sleep.",
    activeStartCaption = "Start",
    activeEndCaption = "End",
    activeStartPickerTitle = "Active Hours Start",
    activeEndPickerTitle = "Active Hours End",
    changeTimeContentDescriptionTemplate = "Change %s",
    pickReminderTimeTitle = "Select Reminder Time",
    pickViaDigitalClockButton = "Pick with Digital Clock",
    incrementUnitContentDescriptionTemplate = "Increase %s",
    decrementUnitContentDescriptionTemplate = "Decrease %s",
    repeatSectionTitle = "Repeat",
    minOneActiveDayHint = "Select at least 1 active day",
    reminderSettingsTitle = "Reminder Settings",
    reminderLabelFieldLabel = "Reminder label",
    ringtoneTitle = "Ringtone",
    pickRingtoneContentDescription = "Choose Ringtone",
    pickRingtoneIntentTitle = "Select Drink Reminder Tone",
    vibrateTitle = "Vibrate",
    vibrateDescription = "Vibrate device when a notification appears",
    selectAction = "Select",
    alarmUpdatedSuccessMessage = "Your drink reminder has been updated",
    alarmAddedSuccessMessage = "Your drink reminder has been added",
    congratulationsTitle = "Congratulations",
)

val AppStrings.drinkReminder: DrinkReminderStrings
    get() = if (language == AppLanguage.EN) DrinkReminderStringsEn else DrinkReminderStringsId

/**
 * Kamus fitur Pelacak Langkah: ForegroundService & notifikasi, generator kartu share Canvas,
 * dialog/sheet overlay, layar peta utama, dan kontrol navigasi (ID ↔ EN).
 */
data class StepTrackerStrings(
    // 1. ForegroundService & Notifikasi (StepTrackerService)
    val channelName: String,
    val channelDescription: String,
    val statusCountingSteps: String,
    val statusPaused: String,
    val notificationTitlePaused: String,
    val stepsUnit: String,
    val pauseAction: String,
    val resumeAction: String,
    val stopAction: String,
    val notificationContentTemplate: String,

    // 2. Generator Kartu Share Canvas (StepShareCardGenerator)
    val shortMonths: List<String>,
    val canvasHeaderSubtitle: String,
    val canvasActiveFootprintsCaption: String,
    val canvasDistanceLabel: String,
    val canvasStepsLabel: String,
    val canvasTimeLabel: String,
    val canvasPaceLabel: String,
    val canvasCaloriesLabel: String,
    val paceUnitWithSlash: String,
    val paceUnitShort: String,
    val caloriesUnit: String,
    val shareCaptionPrefix: String,
    val shareClipLabel: String,
    val shareChooserTitle: String,

    // 3. Dialog & Sheet Overlay (StepTrackerOverlays)
    val exitDialogRunningTitle: String,
    val exitDialogFallbackTitle: String,
    val exitDialogRunningMessage: String,
    val exitDialogFallbackMessage: String,
    val continueInBackgroundButton: String,
    val stopAndSaveButton: String,
    val sessionSummaryTitle: String,
    val sourceGpsEstimate: String,
    val sourceStepSensor: String,
    val styleDarkCard: String,
    val styleTransparentSticker: String,
    val transparentStickerHint: String,
    val metricStepsLabel: String,
    val metricDistanceLabel: String,
    val metricTimeLabel: String,
    val metricPaceLabel: String,
    val metricCaloriesLabel: String,
    val shareActivityButton: String,
    val noBaseMapBadge: String,
    val todayStepsTitle: String,
    val todayStepsAndHistoryTitle: String,
    val sessionHistoryTitle: String,
    val savedSessionsSingular: String,
    val savedSessionsCountTemplate: String,
    val deleteSessionDialogTitle: String,
    val deleteSessionDialogMessage: String,
    val dailyTargetLabel: String,
    val editDailyTargetContentDescription: String,
    val editShortButton: String,
    val autoResetDailyHint: String,
    val deleteSessionContentDescription: String,
    val emptyHistoryTitle: String,
    val emptyHistoryDescription: String,
    val editTargetDialogTitle: String,
    val editTargetDialogPromptTemplate: String,
    val stepTargetInputLabel: String,
    val stepTargetRangeErrorTemplate: String,

    // 4. Layar Utama & Peta (StepTrackerScreen & StepTrackerMapView)
    val defaultUserNameFallback: String,
    val errorNoPedometerEnableLocation: String,
    val errorPermissionsDenied: String,
    val toastLocationRequiredToCenter: String,
    val toastLocationEnabledNextSession: String,
    val toastLocationStillOffPedometerActive: String,
    val toastShareFailed: String,
    val centerOnMyLocationContentDescription: String,
    val myLocationContentDescription: String,
    val todayTotalStepsContentDescription: String,
    val locationFallbackBannerText: String,
    val enableActionButton: String,
    val readyToStartTitle: String,
    val readyToStartDescription: String,
    val startTrackingButton: String,
    val currentLocationMarkerContentDescription: String,
    val centerOnCurrentLocationActionLabel: String,
) {
    fun shortMonthLabel(monthValue: Int): String =
        shortMonths.getOrElse(monthValue - 1) { shortMonths.firstOrNull().orEmpty() }

    fun formatNotificationContent(
        stepsFormatted: String,
        distanceText: String,
        durationText: String,
    ): String = String.format(
        Locale.ROOT,
        notificationContentTemplate,
        stepsFormatted,
        stepsUnit,
        distanceText,
        durationText,
    )

    fun formatStepsWithUnit(stepsFormatted: String): String = "$stepsFormatted $stepsUnit"

    fun formatShareCaption(
        stepsFormatted: String,
        distanceText: String,
        durationText: String,
    ): String = buildString {
        append(shareCaptionPrefix)
        append(stepsFormatted)
        append(' ')
        append(stepsUnit)
        append(" • ")
        append(distanceText)
        append(" • ")
        append(durationText)
    }

    fun formatSavedSessionsCount(count: Int): String =
        if (count == 1) {
            savedSessionsSingular
        } else {
            String.format(Locale.ROOT, savedSessionsCountTemplate, count)
        }

    fun formatEditTargetDialogPrompt(minFormatted: String, maxFormatted: String): String =
        String.format(Locale.ROOT, editTargetDialogPromptTemplate, minFormatted, maxFormatted)

    fun formatStepTargetRangeError(minFormatted: String, maxFormatted: String): String =
        String.format(Locale.ROOT, stepTargetRangeErrorTemplate, minFormatted, maxFormatted)

    fun formatCaloriesValue(caloriesKcal: Int): String = "$caloriesKcal $caloriesUnit"

    fun formatPaceWithUnit(formattedPace: String): String = "$formattedPace$paceUnitWithSlash"

    fun formatCanvasPaceWithUnit(formattedPace: String): String = "$formattedPace $paceUnitWithSlash"
}

val StepTrackerStringsId = StepTrackerStrings(
    // 1. ForegroundService & Notifikasi
    channelName = "Pelacak Langkah",
    channelDescription = "Menampilkan progres langkah, jarak, dan waktu secara langsung saat sesi aktif.",
    statusCountingSteps = "Menghitung Langkah",
    statusPaused = "Dijeda",
    notificationTitlePaused = "Pelacak Langkah • Dijeda",
    stepsUnit = "langkah",
    pauseAction = "Jeda",
    resumeAction = "Lanjut",
    stopAction = "Berhenti",
    notificationContentTemplate = "%1\$s %2\$s • %3\$s • %4\$s",

    // 2. Generator Kartu Share Canvas
    shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    ),
    canvasHeaderSubtitle = "PELACAK LANGKAH",
    canvasActiveFootprintsCaption = "Jejak Langkah Aktif",
    canvasDistanceLabel = "JARAK",
    canvasStepsLabel = "LANGKAH",
    canvasTimeLabel = "WAKTU",
    canvasPaceLabel = "PACE",
    canvasCaloriesLabel = "KALORI",
    paceUnitWithSlash = "/km",
    paceUnitShort = "min/km",
    caloriesUnit = "kkal",
    shareCaptionPrefix = "Aktivitas Pelacak Langkah di OlahragaKuy: ",
    shareClipLabel = "Aktivitas OlahragaKuy",
    shareChooserTitle = "Bagikan Aktivitas",

    // 3. Dialog & Sheet Overlay
    exitDialogRunningTitle = "Sesi Sedang Berjalan",
    exitDialogFallbackTitle = "Hentikan Sesi Langkah?",
    exitDialogRunningMessage = "Pelacakan langkah masih aktif di latar belakang. Kamu bisa keluar layar tanpa menghentikan sesi, atau hentikan dan simpan progres sekarang.",
    exitDialogFallbackMessage = "Pelacakan berjalan di layar tanpa izin lokasi. Keluar sekarang akan menghentikan sesi. Hentikan dan simpan progres kamu?",
    continueInBackgroundButton = "Lanjutkan di Latar Belakang",
    stopAndSaveButton = "Hentikan & Simpan",
    sessionSummaryTitle = "Ringkasan Aktivitas",
    sourceGpsEstimate = "Estimasi GPS",
    sourceStepSensor = "Sensor Langkah",
    styleDarkCard = "Kartu Gelap",
    styleTransparentSticker = "Stiker Transparan",
    transparentStickerHint = "Latar kotak-kotak hanya penanda area transparan — PNG hasil ekspor bebas latar dan siap ditempel di IG Story.",
    metricStepsLabel = "Langkah",
    metricDistanceLabel = "Jarak",
    metricTimeLabel = "Waktu",
    metricPaceLabel = "Pace",
    metricCaloriesLabel = "Kalori",
    shareActivityButton = "Bagikan Aktivitas",
    noBaseMapBadge = "Tanpa Peta Dasar",
    todayStepsTitle = "Langkah Hari Ini",
    todayStepsAndHistoryTitle = "Langkah Hari Ini & Riwayat",
    sessionHistoryTitle = "Riwayat Sesi",
    savedSessionsSingular = "1 sesi tersimpan",
    savedSessionsCountTemplate = "%d sesi tersimpan",
    deleteSessionDialogTitle = "Hapus Riwayat Sesi?",
    deleteSessionDialogMessage = "Riwayat sesi yang dihapus tidak dapat dikembalikan.",
    dailyTargetLabel = "Target Harian",
    editDailyTargetContentDescription = "Ubah target harian",
    editShortButton = "Ubah",
    autoResetDailyHint = "Otomatis di-reset setiap hari pukul 00:00",
    deleteSessionContentDescription = "Hapus riwayat sesi",
    emptyHistoryTitle = "Belum ada riwayat sesi",
    emptyHistoryDescription = "Tekan Mulai Langkah untuk mencatat perjalanan pertamamu.",
    editTargetDialogTitle = "Ubah Target Langkah Harian",
    editTargetDialogPromptTemplate = "Pilih preset cepat atau masukkan target antara %1\$s hingga %2\$s langkah.",
    stepTargetInputLabel = "Target langkah",
    stepTargetRangeErrorTemplate = "Masukkan angka %1\$s – %2\$s",

    // 4. Layar Utama & Peta
    defaultUserNameFallback = "Kamu",
    errorNoPedometerEnableLocation = "Perangkat tanpa sensor pedometer — aktifkan izin lokasi agar langkah dihitung lewat GPS.",
    errorPermissionsDenied = "Izin lokasi & aktivitas fisik ditolak — aktifkan salah satunya agar langkah dapat terhitung.",
    toastLocationRequiredToCenter = "Izin lokasi diperlukan untuk memusatkan peta ke posisimu.",
    toastLocationEnabledNextSession = "Izin lokasi aktif! Sesi berikutnya akan melacak rute GPS & latar belakang.",
    toastLocationStillOffPedometerActive = "Izin lokasi masih nonaktif. Sesi tetap berjalan dengan sensor langkah.",
    toastShareFailed = "Tidak dapat membuka menu bagikan di perangkat ini.",
    centerOnMyLocationContentDescription = "Pusatkan ke lokasi saya",
    myLocationContentDescription = "Lokasi saya",
    todayTotalStepsContentDescription = "Total langkah hari ini",
    locationFallbackBannerText = "Mode tanpa GPS • Rute peta & latar belakang nonaktif",
    enableActionButton = "Aktifkan",
    readyToStartTitle = "Siap Mulai Melangkah?",
    readyToStartDescription = "Catat langkah, jarak, pace, dan rute secara lokal tanpa tag lokasi publik.",
    startTrackingButton = "Mulai Langkah",
    currentLocationMarkerContentDescription = "Lokasi kamu saat ini",
    centerOnCurrentLocationActionLabel = "Pusatkan ke lokasi kamu",
)

val StepTrackerStringsEn = StepTrackerStrings(
    // 1. ForegroundService & Notification
    channelName = "Step Tracker",
    channelDescription = "Shows live step count, distance, and duration while a session is active.",
    statusCountingSteps = "Counting Steps",
    statusPaused = "Paused",
    notificationTitlePaused = "Step Tracker • Paused",
    stepsUnit = "steps",
    pauseAction = "Pause",
    resumeAction = "Resume",
    stopAction = "Stop",
    notificationContentTemplate = "%1\$s %2\$s • %3\$s • %4\$s",

    // 2. Share Card Canvas Generator
    shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    ),
    canvasHeaderSubtitle = "STEP TRACKER",
    canvasActiveFootprintsCaption = "Active Footprints",
    canvasDistanceLabel = "DISTANCE",
    canvasStepsLabel = "STEPS",
    canvasTimeLabel = "TIME",
    canvasPaceLabel = "PACE",
    canvasCaloriesLabel = "CALORIES",
    paceUnitWithSlash = "/km",
    paceUnitShort = "min/km",
    caloriesUnit = "kcal",
    shareCaptionPrefix = "OlahragaKuy Step Tracker Activity: ",
    shareClipLabel = "OlahragaKuy Activity",
    shareChooserTitle = "Share Activity",

    // 3. Dialog & Sheet Overlays
    exitDialogRunningTitle = "Session In Progress",
    exitDialogFallbackTitle = "Stop Step Session?",
    exitDialogRunningMessage = "Step tracking is still active in the background. You can leave this screen without stopping the session, or stop and save your progress now.",
    exitDialogFallbackMessage = "Tracking is running on screen without location permission. Leaving now will stop the session. Stop and save your progress?",
    continueInBackgroundButton = "Continue in Background",
    stopAndSaveButton = "Stop & Save",
    sessionSummaryTitle = "Activity Summary",
    sourceGpsEstimate = "GPS Estimate",
    sourceStepSensor = "Step Sensor",
    styleDarkCard = "Dark Card",
    styleTransparentSticker = "Transparent Sticker",
    transparentStickerHint = "The checkerboard pattern only indicates transparency — the exported PNG has no background and is ready to overlay on IG Story.",
    metricStepsLabel = "Steps",
    metricDistanceLabel = "Distance",
    metricTimeLabel = "Time",
    metricPaceLabel = "Pace",
    metricCaloriesLabel = "Calories",
    shareActivityButton = "Share Activity",
    noBaseMapBadge = "No Base Map",
    todayStepsTitle = "Today's Steps",
    todayStepsAndHistoryTitle = "Today's Steps & History",
    sessionHistoryTitle = "Session History",
    savedSessionsSingular = "1 saved session",
    savedSessionsCountTemplate = "%d saved sessions",
    deleteSessionDialogTitle = "Delete Session History?",
    deleteSessionDialogMessage = "Deleted session history cannot be restored.",
    dailyTargetLabel = "Daily Target",
    editDailyTargetContentDescription = "Edit daily target",
    editShortButton = "Edit",
    autoResetDailyHint = "Automatically resets daily at 00:00",
    deleteSessionContentDescription = "Delete session history",
    emptyHistoryTitle = "No session history yet",
    emptyHistoryDescription = "Tap Start Tracking to record your first walk.",
    editTargetDialogTitle = "Edit Daily Step Target",
    editTargetDialogPromptTemplate = "Choose a quick preset or enter a target between %1\$s and %2\$s steps.",
    stepTargetInputLabel = "Step target",
    stepTargetRangeErrorTemplate = "Enter a number between %1\$s – %2\$s",

    // 4. Main Screen & Map
    defaultUserNameFallback = "You",
    errorNoPedometerEnableLocation = "No pedometer sensor detected — enable location permission to estimate steps via GPS.",
    errorPermissionsDenied = "Location & physical activity permissions denied — enable at least one to track steps.",
    toastLocationRequiredToCenter = "Location permission is required to center the map on your position.",
    toastLocationEnabledNextSession = "Location enabled! Your next session will track GPS route & background updates.",
    toastLocationStillOffPedometerActive = "Location is still off. Session continues using the step sensor.",
    toastShareFailed = "Unable to open the share menu on this device.",
    centerOnMyLocationContentDescription = "Center on my location",
    myLocationContentDescription = "My location",
    todayTotalStepsContentDescription = "Today's total steps",
    locationFallbackBannerText = "No-GPS mode • Map route & background tracking off",
    enableActionButton = "Enable",
    readyToStartTitle = "Ready to Start Stepping?",
    readyToStartDescription = "Track steps, distance, pace, and route locally with no public location tags.",
    startTrackingButton = "Start Tracking",
    currentLocationMarkerContentDescription = "Your current location",
    centerOnCurrentLocationActionLabel = "Center on your location",
)

val AppStrings.stepTracker: StepTrackerStrings
    get() = if (language == AppLanguage.EN) StepTrackerStringsEn else StepTrackerStringsId
