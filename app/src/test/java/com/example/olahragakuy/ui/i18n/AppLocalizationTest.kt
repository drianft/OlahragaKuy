package com.example.olahragakuy.ui.i18n

import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_ADMIN
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_BUSINESS
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_MEMBER
import com.example.olahragakuy.pages.business.ADMIN_DIRECT_EDIT_HISTORY_NOTE
import com.example.olahragakuy.pages.business.BusinessVenueFormInput
import com.example.olahragakuy.pages.business.VenueHistoryAction
import com.example.olahragakuy.pages.business.VenueHistoryStatusFilter
import com.example.olahragakuy.pages.business.formatIndonesianDate
import com.example.olahragakuy.pages.business.historyBadgeStyleFor
import com.example.olahragakuy.pages.business.localizedLabel
import com.example.olahragakuy.pages.business.localizedVenueHistoryNote
import com.example.olahragakuy.pages.business.normalizeAccountRole
import com.example.olahragakuy.pages.business.validateBusinessVenueForm
import com.example.olahragakuy.pages.business.validateVenueClaimInput
import com.example.olahragakuy.pages.drinkreminder.DEFAULT_ALARM_LABEL
import com.example.olahragakuy.pages.drinkreminder.DEFAULT_RINGTONE_TITLE
import com.example.olahragakuy.pages.drinkreminder.DrinkAlarm
import com.example.olahragakuy.pages.drinkreminder.DrinkRepeatMode
import com.example.olahragakuy.pages.drinkreminder.NextAlarmInfo
import com.example.olahragakuy.pages.drinkreminder.formatCountdownText
import com.example.olahragakuy.pages.drinkreminder.formatIntervalDuration
import com.example.olahragakuy.pages.drinkreminder.formatRepeatSummary
import com.example.olahragakuy.pages.drinkreminder.formatVolumeMl
import com.example.olahragakuy.pages.drinkreminder.formatWaterMl
import com.example.olahragakuy.pages.drinkreminder.resolveDisplayAlarmLabel
import com.example.olahragakuy.pages.drinkreminder.resolveDisplayRingtoneTitle
import com.example.olahragakuy.pages.posts.CommunityMemberRole
import com.example.olahragakuy.pages.posts.NotificationType
import com.example.olahragakuy.pages.posts.buildChatNotificationContent
import com.example.olahragakuy.pages.posts.buildSocialNotificationContent
import com.example.olahragakuy.pages.posts.formatCompactPostTime
import com.example.olahragakuy.pages.posts.formatCommunityMemberCountLabel
import com.example.olahragakuy.pages.posts.formatDirectChatPresenceLabel
import com.example.olahragakuy.pages.posts.formatTaggedFriendsSummary
import com.example.olahragakuy.pages.posts.localizedLabel
import com.example.olahragakuy.pages.posts.validateCommunityRename
import com.example.olahragakuy.pages.profile.admin.AdminReportType
import com.example.olahragakuy.pages.profile.admin.REPORT_STATUS_IGNORED
import com.example.olahragakuy.pages.profile.admin.REPORT_STATUS_RESOLVED_DELETED
import com.example.olahragakuy.pages.profile.admin.REPORT_STATUS_RESOLVED_WARNED
import com.example.olahragakuy.pages.profile.admin.formatAdminActionLabel
import com.example.olahragakuy.pages.profile.admin.formatReportDateIndonesian
import com.example.olahragakuy.pages.profile.user.validateDisplayName
import com.example.olahragakuy.pages.profile.user.validateUsername
import com.example.olahragakuy.pages.steptracker.formatDistance as formatStepDistance
import com.example.olahragakuy.pages.steptracker.formatStepCount
import com.example.olahragakuy.pages.training.ExerciseType
import com.example.olahragakuy.pages.training.WorkoutTarget
import com.example.olahragakuy.pages.training.localizedWorkoutDifficultyLabel
import com.example.olahragakuy.pages.training.streak.DailyStreakActivity
import com.example.olahragakuy.pages.training.streak.StreakSummary
import com.example.olahragakuy.pages.training.streak.buildCurrentWeekStreakDays
import com.example.olahragakuy.pages.training.streak.buildStreakSubtitle
import com.example.olahragakuy.pages.venuefinder.formatDistance as formatVenueDistance
import com.example.olahragakuy.pages.venuefinder.formatDuration as formatVenueDuration
import com.example.olahragakuy.pages.venuefinder.is24HoursOperatingHours
import com.example.olahragakuy.pages.venuefinder.localizedOperatingHoursLabel
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit JUnit 4 (murni JVM) untuk fondasi lokalisasi ID ↔ EN OlahragaKuy
 * dan seluruh helper/formatter pure Kotlin lintas domain (Fase 3.0).
 */
class AppLocalizationTest {

    // =========================================================================
    // 1. Fondasi Bahasa & Kamus (AppLanguage, AppStringsProvider, 17 Ekstensi)
    // =========================================================================

    @Test
    fun appLanguage_localeAndCodeParsing_behaveConsistently() {
        assertEquals(Locale.forLanguageTag("id-ID"), AppLanguage.ID.toLocale())
        assertEquals(Locale.US, AppLanguage.EN.toLocale())

        assertEquals(AppLanguage.ID, AppLanguage.fromCodeOrNull("id"))
        assertEquals(AppLanguage.ID, AppLanguage.fromCodeOrNull("  ID "))
        assertEquals(AppLanguage.EN, AppLanguage.fromCodeOrNull("en"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCodeOrNull("EN"))

        assertNull(AppLanguage.fromCodeOrNull(null))
        assertNull(AppLanguage.fromCodeOrNull(""))
        assertNull(AppLanguage.fromCodeOrNull("   "))
        assertNull(AppLanguage.fromCodeOrNull("fr"))
        assertNull(AppLanguage.fromCodeOrNull("en-US"))
    }

    @Test
    fun resolveSystemDefaultLanguage_mapsEnglishToEnAndOthersToId() {
        assertEquals(AppLanguage.EN, resolveSystemDefaultLanguage("en"))
        assertEquals(AppLanguage.EN, resolveSystemDefaultLanguage("en-US"))
        assertEquals(AppLanguage.EN, resolveSystemDefaultLanguage("EN_GB"))

        assertEquals(AppLanguage.ID, resolveSystemDefaultLanguage("id"))
        assertEquals(AppLanguage.ID, resolveSystemDefaultLanguage("id-ID"))
        assertEquals(AppLanguage.ID, resolveSystemDefaultLanguage("ja"))
        assertEquals(AppLanguage.ID, resolveSystemDefaultLanguage(""))
        assertEquals(AppLanguage.ID, resolveSystemDefaultLanguage(null))
    }

    @Test
    fun resolveEffectiveLanguage_persistedOverridesSystemAndInvalidFallsBack() {
        // Pilihan manual selalu menang atas bahasa sistem HP
        assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persistedCode = "id", systemLanguageCode = "en-US"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(persistedCode = "en", systemLanguageCode = "id-ID"))

        // Persisted kosong atau tidak valid -> fallback ke bahasa sistem
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(persistedCode = null, systemLanguageCode = "en-GB"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(persistedCode = "unknown", systemLanguageCode = "en"))
        assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persistedCode = "", systemLanguageCode = "id"))
        assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persistedCode = "de", systemLanguageCode = "fr"))
    }

    @Test
    fun appStringsProvider_instantiatesAll17DomainExtensionsAndDiffersBetweenIdAndEn() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertEquals(AppLanguage.ID, idStrings.language)
        assertEquals(AppLanguage.EN, enStrings.language)
        assertNotEquals(idStrings.languageSectionTitle, enStrings.languageSectionTitle)
        assertNotEquals(idStrings.commonCancel, enStrings.commonCancel)

        // Pastikan seluruh 17 ekstensi domain terinstansiasi & memiliki terjemahan ID != EN
        val representativePairs: List<Pair<String, String>> = listOf(
            idStrings.common.save to enStrings.common.save,
            idStrings.nav.tabHome to enStrings.nav.tabHome,
            idStrings.auth.loginButton to enStrings.auth.loginButton,
            idStrings.feed.timeJustNow to enStrings.feed.timeJustNow,
            idStrings.search.placeholder to enStrings.search.placeholder,
            idStrings.notification.socialLikeTitle to enStrings.notification.socialLikeTitle,
            idStrings.chat.roleMember to enStrings.chat.roleMember,
            idStrings.profile.errorDisplayNameEmpty to enStrings.profile.errorDisplayNameEmpty,
            idStrings.admin.adminSettingsTitle to enStrings.admin.adminSettingsTitle,
            idStrings.adminReport.actionWarningSent to enStrings.adminReport.actionWarningSent,
            idStrings.training.homeWorkoutTitle to enStrings.training.homeWorkoutTitle,
            idStrings.drinkReminder.noActiveAlarmText to enStrings.drinkReminder.noActiveAlarmText,
            idStrings.stepTracker.statusCountingSteps to enStrings.stepTracker.statusCountingSteps,
            idStrings.venue.searchPlaceholder to enStrings.venue.searchPlaceholder,
            idStrings.business.errVenueNameRequired to enStrings.business.errVenueNameRequired,
            idStrings.businessVenueUi.addLocationButton to enStrings.businessVenueUi.addLocationButton,
            idStrings.businessClaimModeration.claimDialogTitle to enStrings.businessClaimModeration.claimDialogTitle,
        )

        assertEquals(17, representativePairs.size)
        representativePairs.forEach { (idVal, enVal) ->
            assertTrue("String ID tidak boleh kosong", idVal.isNotBlank())
            assertTrue("String EN tidak boleh kosong", enVal.isNotBlank())
            assertNotEquals("Terjemahan ID dan EN harus berbeda ($idVal)", idVal, enVal)
        }
    }

    // =========================================================================
    // 2. Domain Fitness (Streak, Workout, Drink Reminder, Step Tracker)
    // =========================================================================

    @Test
    fun streak_weekDayLabelsAndSubtitles_localizeCleanly() {
        val today = LocalDate.of(2026, 8, 19) // Rabu
        val activities = mapOf(
            "2026-08-19" to DailyStreakActivity(
                dateKey = "2026-08-19",
                workoutCompleted = true,
            ),
        )

        val idDays = buildCurrentWeekStreakDays(activities, today = today, language = AppLanguage.ID)
        val enDays = buildCurrentWeekStreakDays(activities, today = today, language = AppLanguage.EN)

        assertEquals(listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"), idDays.map { it.label })
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), enDays.map { it.label })
        assertTrue(idDays[2].completed)
        assertTrue(enDays[2].completed)

        val completedSummary = StreakSummary(currentStreakDays = 3, longestStreakDays = 5, completedToday = true)
        val continueSummary = StreakSummary(currentStreakDays = 2, longestStreakDays = 5, completedToday = false)
        val emptySummary = StreakSummary(currentStreakDays = 0, longestStreakDays = 0, completedToday = false)

        assertNotEquals(
            buildStreakSubtitle(completedSummary, AppLanguage.ID),
            buildStreakSubtitle(completedSummary, AppLanguage.EN),
        )
        assertNotEquals(
            buildStreakSubtitle(continueSummary, AppLanguage.ID),
            buildStreakSubtitle(continueSummary, AppLanguage.EN),
        )
        assertNotEquals(
            buildStreakSubtitle(emptySummary, AppLanguage.ID),
            buildStreakSubtitle(emptySummary, AppLanguage.EN),
        )
    }

    @Test
    fun workout_targetsDifficultiesDayTitlesAndExercises_localizeAndPreserveCustomValues() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        // Target repetisi & durasi
        val reps = WorkoutTarget.Repetitions(12)
        val shortDur = WorkoutTarget.Duration(30)
        val longDur = WorkoutTarget.Duration(90)

        assertTrue(reps.listLabel(AppLanguage.ID).contains("kali"))
        assertTrue(reps.listLabel(AppLanguage.EN).contains("reps"))
        assertTrue(shortDur.listLabel(AppLanguage.ID).contains("detik"))
        assertTrue(shortDur.listLabel(AppLanguage.EN).contains("sec"))
        assertTrue(longDur.listLabel(AppLanguage.ID).contains("menit"))
        assertTrue(longDur.listLabel(AppLanguage.EN).contains("min"))

        // Tingkat kesulitan kanonis
        assertEquals("Mudah", localizedWorkoutDifficultyLabel("Mudah", idStrings))
        assertEquals("Easy", localizedWorkoutDifficultyLabel("Mudah", enStrings))
        assertEquals("Custom", localizedWorkoutDifficultyLabel("Kostumisasi", enStrings))
        assertEquals("Beginner Flow", localizedWorkoutDifficultyLabel("Beginner Flow", enStrings))

        // Judul hari terarah: standar diterjemahkan, kustom tetap utuh
        assertEquals("Hari 1", localizedGuidedDayTitle(1, "Hari 1", idStrings))
        assertEquals("Day 1", localizedGuidedDayTitle(1, "Hari 1", enStrings))
        assertEquals("Core Booster", localizedGuidedDayTitle(1, "Core Booster", enStrings))

        // Semua 8 gerakan standar punya nama & instruksi EN, sementara ID kustom fallback aman
        ExerciseType.entries.forEach { type ->
            val enName = localizedExerciseName(type.name, "Fallback ID", enStrings)
            val enSteps = localizedExerciseInstructions(type.name, listOf("Langkah 1"), enStrings)
            assertNotEquals("Gerakan standar ${type.name} harus punya nama EN", "Fallback ID", enName)
            assertTrue("Instruksi EN ${type.name} tidak boleh kosong", enSteps.isNotEmpty())
            assertNotEquals(listOf("Langkah 1"), enSteps)
        }

        assertEquals(
            "Plank Lurus",
            localizedExerciseName("PLANK_LURUS", "Plank Lurus", idStrings),
        )
        assertEquals(
            "Peregangan Pagi",
            localizedExerciseName("CUSTOM_MORNING_STRETCH", "Peregangan Pagi", enStrings),
        )
        assertEquals(
            listOf("Tarik napas dalam"),
            localizedExerciseInstructions("CUSTOM_MORNING_STRETCH", listOf("Tarik napas dalam"), enStrings),
        )
    }

    @Test
    fun drinkReminder_formattersAndCanonicalDefaults_localizeWhilePreservingCustomInput() {
        // Format angka & volume ml
        assertEquals("2.000", formatVolumeMl(2000, AppLanguage.ID))
        assertEquals("2,000", formatVolumeMl(2000, AppLanguage.EN))
        assertEquals("2.000 ml", formatWaterMl(2000, AppLanguage.ID))
        assertEquals("2,000 ml", formatWaterMl(2000, AppLanguage.EN))

        // Countdown teks (null dan aktif)
        val noAlarmId = formatCountdownText(null, AppLanguage.ID)
        val noAlarmEn = formatCountdownText(null, AppLanguage.EN)
        assertNotEquals(noAlarmId, noAlarmEn)

        val nextAlarm = NextAlarmInfo(
            alarm = DrinkAlarm(id = "a1"),
            triggerAtMillis = 1_795_000_000_000L,
            remainingMinutes = 75L,
        )
        val activeCountdownId = formatCountdownText(nextAlarm, AppLanguage.ID)
        val activeCountdownEn = formatCountdownText(nextAlarm, AppLanguage.EN)
        assertTrue(activeCountdownId.contains("01:15"))
        assertTrue(activeCountdownEn.contains("01:15"))
        assertNotEquals(activeCountdownId, activeCountdownEn)

        // Durasi interval & ringkasan pengulangan
        assertNotEquals(
            formatIntervalDuration(90, AppLanguage.ID),
            formatIntervalDuration(90, AppLanguage.EN),
        )
        assertNotEquals(
            formatRepeatSummary(DrinkRepeatMode.DAILY, emptySet(), AppLanguage.ID),
            formatRepeatSummary(DrinkRepeatMode.DAILY, emptySet(), AppLanguage.EN),
        )
        assertNotEquals(
            formatRepeatSummary(DrinkRepeatMode.ONCE, emptySet(), AppLanguage.ID),
            formatRepeatSummary(DrinkRepeatMode.ONCE, emptySet(), AppLanguage.EN),
        )
        assertEquals("Sen, Rab, Jum", formatRepeatSummary(DrinkRepeatMode.CUSTOM_DAYS, setOf(1, 3, 5), AppLanguage.ID))
        assertEquals("Mon, Wed, Fri", formatRepeatSummary(DrinkRepeatMode.CUSTOM_DAYS, setOf(1, 3, 5), AppLanguage.EN))

        // Label alarm & ringtone default kanonis diterjemahkan, input kustom tetap utuh
        assertEquals(DrinkReminderStringsId.defaultAlarmLabel, resolveDisplayAlarmLabel(DEFAULT_ALARM_LABEL, AppLanguage.ID))
        assertEquals(DrinkReminderStringsEn.defaultAlarmLabel, resolveDisplayAlarmLabel(DEFAULT_ALARM_LABEL, AppLanguage.EN))
        assertEquals("Minum pas habis lari", resolveDisplayAlarmLabel("Minum pas habis lari", AppLanguage.EN))

        assertEquals(DrinkReminderStringsId.defaultRingtoneTitle, resolveDisplayRingtoneTitle(DEFAULT_RINGTONE_TITLE, AppLanguage.ID))
        assertEquals(DrinkReminderStringsEn.defaultRingtoneTitle, resolveDisplayRingtoneTitle(DEFAULT_RINGTONE_TITLE, AppLanguage.EN))
        assertEquals("Argon", resolveDisplayRingtoneTitle("Argon", AppLanguage.EN))
    }

    @Test
    fun stepTracker_distanceAndStepCount_formatByLocale() {
        assertEquals("450 m", formatStepDistance(450.0, AppLanguage.ID))
        assertEquals("450 m", formatStepDistance(450.0, AppLanguage.EN))
        assertEquals("1,25 km", formatStepDistance(1250.0, AppLanguage.ID))
        assertEquals("1.25 km", formatStepDistance(1250.0, AppLanguage.EN))

        assertEquals("6.000", formatStepCount(6000, AppLanguage.ID))
        assertEquals("6,000", formatStepCount(6000, AppLanguage.EN))
    }

    // =========================================================================
    // 3. Domain Venue Finder, Business Account & Admin Moderation
    // =========================================================================

    @Test
    fun venueFinder_formattersCategoriesAndOperatingHours_localizeSafely() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertEquals("1,5 km", formatVenueDistance(1500.0, AppLanguage.ID))
        assertEquals("1.5 km", formatVenueDistance(1500.0, AppLanguage.EN))
        assertEquals("1 jam 15 menit", formatVenueDuration(75, AppLanguage.ID))
        assertEquals("1 hr 15 min", formatVenueDuration(75, AppLanguage.EN))

        assertEquals("Sepak Bola", localizedVenueCategoryLabel("Sepak Bola", idStrings))
        assertEquals("Football", localizedVenueCategoryLabel("Sepak Bola", enStrings))
        assertEquals("Running & Athletics", localizedVenueCategoryLabel("Lari & Atletik", enStrings))
        assertEquals("Panahan", localizedVenueCategoryLabel("Panahan", enStrings))

        assertEquals("24 Jam", localizedOperatingHoursLabel("24 Jam", idStrings))
        assertEquals("24 Hours", localizedOperatingHoursLabel("24 Jam", enStrings))
        assertEquals("24 Jam", localizedOperatingHoursLabel("24 Hours", idStrings))
        assertEquals("06:00 - 22:00", localizedOperatingHoursLabel("06:00 - 22:00", enStrings))

        assertTrue(is24HoursOperatingHours("24 Jam"))
        assertTrue(is24HoursOperatingHours("24 Hours"))
        assertFalse(is24HoursOperatingHours("06:00 - 22:00"))
    }

    @Test
    fun business_validationDatesHistoryNotesAndBadges_localizeAndPreserveCanonicalRoles() {
        // 3 peran kanonis Firestore tidak boleh berubah
        assertEquals("member", ACCOUNT_ROLE_MEMBER)
        assertEquals("business", ACCOUNT_ROLE_BUSINESS)
        assertEquals("admin", ACCOUNT_ROLE_ADMIN)
        assertEquals("member", normalizeAccountRole(null))
        assertEquals("business", normalizeAccountRole("BUSINESS"))
        assertEquals("admin", normalizeAccountRole("admin"))

        // Validasi form lokasi bisnis ID vs EN
        val emptyForm = BusinessVenueFormInput()
        val idResult = validateBusinessVenueForm(emptyForm, language = AppLanguage.ID)
        val enResult = validateBusinessVenueForm(emptyForm, language = AppLanguage.EN)

        assertFalse(idResult.isValid)
        assertFalse(enResult.isValid)
        assertNotNull(idResult.nameError)
        assertNotNull(enResult.nameError)
        assertNotEquals(idResult.nameError, enResult.nameError)
        assertNotEquals(idResult.categoryError, enResult.categoryError)
        assertNotEquals(idResult.operatingHoursError, enResult.operatingHoursError)
        assertNotEquals(idResult.coordinateError, enResult.coordinateError)
        assertNotEquals(idResult.photoError, enResult.photoError)

        // Validasi klaim lokasi ID vs EN
        val claimId = validateVenueClaimInput(proofNote = "abc", proofImageUrl = "invalid-url", language = AppLanguage.ID)
        val claimEn = validateVenueClaimInput(proofNote = "abc", proofImageUrl = "invalid-url", language = AppLanguage.EN)
        assertFalse(claimId.isValid)
        assertFalse(claimEn.isValid)
        assertNotEquals(claimId.proofNoteError, claimEn.proofNoteError)
        assertNotEquals(claimId.proofImageUrlError, claimEn.proofImageUrlError)

        // Tanggal deterministik UTC
        val aug17Millis = LocalDate.of(2026, 8, 17).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        assertEquals("17 Agustus 2026", formatIndonesianDate(aug17Millis, zoneId = ZoneId.of("UTC"), language = AppLanguage.ID))
        assertEquals("17 August 2026", formatIndonesianDate(aug17Millis, zoneId = ZoneId.of("UTC"), language = AppLanguage.EN))

        // Catatan riwayat sistem diterjemahkan, catatan kustom tetap utuh
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)
        val localizedSystemNoteEn = localizedVenueHistoryNote(ADMIN_DIRECT_EDIT_HISTORY_NOTE, enStrings)
        assertNotEquals(ADMIN_DIRECT_EDIT_HISTORY_NOTE, localizedSystemNoteEn)
        assertEquals(ADMIN_DIRECT_EDIT_HISTORY_NOTE, localizedVenueHistoryNote(ADMIN_DIRECT_EDIT_HISTORY_NOTE, idStrings))
        assertEquals(
            "Foto plang kurang jelas, mohon unggah ulang.",
            localizedVenueHistoryNote("Foto plang kurang jelas, mohon unggah ulang.", enStrings),
        )

        // Badge history & filter label untuk seluruh VenueHistoryAction
        VenueHistoryAction.entries.forEach { action ->
            val badgeId = historyBadgeStyleFor(action, AppLanguage.ID)
            val badgeEn = historyBadgeStyleFor(action, AppLanguage.EN)
            assertTrue(badgeId.label.isNotBlank())
            assertTrue(badgeEn.label.isNotBlank())
            assertNotEquals("Badge ${action.name} harus berbeda antara ID dan EN", badgeId.label, badgeEn.label)
        }
        assertNotEquals(
            VenueHistoryStatusFilter.PENDING_ACC.localizedLabel(idStrings),
            VenueHistoryStatusFilter.PENDING_ACC.localizedLabel(enStrings),
        )
    }

    @Test
    fun adminReport_datesActionLabelsAndCategories_localizeWithBackwardCompatibility() {
        // Midday UTC agar aman terhadap timezone mesin penguji (UTC-11 .. UTC+12)
        val aug17MiddayUtc = LocalDate.of(2026, 8, 17).atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        assertEquals("17 Agustus 2026", formatReportDateIndonesian(aug17MiddayUtc, AppLanguage.ID))
        assertEquals("17 August 2026", formatReportDateIndonesian(aug17MiddayUtc, AppLanguage.EN))
        assertEquals("-", formatReportDateIndonesian(0L, AppLanguage.EN))

        // Backward-compatibility default (language = null) tetap mengembalikan label kanonis historis
        assertEquals("Removed Post", formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.POST))
        assertEquals("Warning sent", formatAdminActionLabel(REPORT_STATUS_RESOLVED_WARNED, AdminReportType.POST))
        assertEquals("Ignored Report", formatAdminActionLabel(REPORT_STATUS_IGNORED, AdminReportType.POST))

        // Label aksi terlokalisasi ID vs EN
        assertNotEquals(
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.POST, AppLanguage.ID),
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.POST, AppLanguage.EN),
        )
        assertNotEquals(
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.COMMENT, AppLanguage.ID),
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.COMMENT, AppLanguage.EN),
        )
        assertNotEquals(
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.LOCATION, AppLanguage.ID),
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.LOCATION, AppLanguage.EN),
        )
        assertNotEquals(
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_WARNED, AdminReportType.POST, AppLanguage.ID),
            formatAdminActionLabel(REPORT_STATUS_RESOLVED_WARNED, AdminReportType.POST, AppLanguage.EN),
        )
        assertNotEquals(
            formatAdminActionLabel(REPORT_STATUS_IGNORED, AdminReportType.ACCOUNT, AppLanguage.ID),
            formatAdminActionLabel(REPORT_STATUS_IGNORED, AdminReportType.ACCOUNT, AppLanguage.EN),
        )

        // Lokalisasi kategori laporan kanonis & fallback kustom
        val idReport = AppStringsProvider.get(AppLanguage.ID).adminReport
        val enReport = AppStringsProvider.get(AppLanguage.EN).adminReport
        val canonicalFraud = "Penipuan, penggelapan atau spam"
        assertEquals(canonicalFraud, idReport.localizeReportCategory(canonicalFraud))
        assertNotEquals(canonicalFraud, enReport.localizeReportCategory(canonicalFraud))
        assertEquals("Laporan Kustom", enReport.localizeReportCategory("Laporan Kustom"))
    }

    // =========================================================================
    // 4. Domain Sosial, Chat, Grup, Presence & Notifikasi Sistem
    // =========================================================================

    @Test
    fun profile_displayNameAndUsernameValidation_localizeCleanly() {
        assertNull(validateDisplayName("Budi Santoso", AppLanguage.ID))
        assertNull(validateDisplayName("Budi Santoso", AppLanguage.EN))
        assertNotEquals(
            validateDisplayName("   ", AppLanguage.ID),
            validateDisplayName("   ", AppLanguage.EN),
        )

        assertNull(validateUsername("budi_run.26", AppLanguage.ID))
        assertNull(validateUsername("budi_run.26", AppLanguage.EN))
        assertNotEquals(validateUsername("", AppLanguage.ID), validateUsername("", AppLanguage.EN))
        assertNotEquals(validateUsername("ab", AppLanguage.ID), validateUsername("ab", AppLanguage.EN))
        assertNotEquals(validateUsername("budi!@", AppLanguage.ID), validateUsername("budi!@", AppLanguage.EN))
        assertNotEquals(validateUsername(".budi", AppLanguage.ID), validateUsername(".budi", AppLanguage.EN))
        assertNotEquals(validateUsername("bu..di", AppLanguage.ID), validateUsername("bu..di", AppLanguage.EN))
    }

    @Test
    fun posts_compactTimeAndTaggedFriendsSummary_localizeCleanly() {
        val utc = TimeZone.getTimeZone("UTC")
        val nowMillis = LocalDate.of(2026, 12, 20).atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

        // < 1 menit
        assertEquals("Baru", formatCompactPostTime(nowMillis - 20_000L, nowMillis, utc, AppLanguage.ID))
        assertEquals("Just now", formatCompactPostTime(nowMillis - 20_000L, nowMillis, utc, AppLanguage.EN))

        // 2 jam lalu
        assertEquals("2j", formatCompactPostTime(nowMillis - (2 * 3_600_000L), nowMillis, utc, AppLanguage.ID))
        assertEquals("2h", formatCompactPostTime(nowMillis - (2 * 3_600_000L), nowMillis, utc, AppLanguage.EN))

        // 3 hari lalu
        assertEquals("3h", formatCompactPostTime(nowMillis - (3 * 86_400_000L), nowMillis, utc, AppLanguage.ID))
        assertEquals("3d", formatCompactPostTime(nowMillis - (3 * 86_400_000L), nowMillis, utc, AppLanguage.EN))

        // Tahun sama (2 Desember 2026)
        val dec2SameYear = LocalDate.of(2026, 12, 2).atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        assertEquals("2 Des", formatCompactPostTime(dec2SameYear, nowMillis, utc, AppLanguage.ID))
        assertEquals("2 Dec", formatCompactPostTime(dec2SameYear, nowMillis, utc, AppLanguage.EN))

        // Tahun berbeda (2 Desember 2025)
        val dec2PrevYear = LocalDate.of(2025, 12, 2).atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        assertEquals("2 Des 25", formatCompactPostTime(dec2PrevYear, nowMillis, utc, AppLanguage.ID))
        assertEquals("2 Dec 25", formatCompactPostTime(dec2PrevYear, nowMillis, utc, AppLanguage.EN))

        // Ringkasan teman yang ditandai
        assertEquals("", formatTaggedFriendsSummary(emptyList(), AppLanguage.EN))
        assertEquals("Evan", formatTaggedFriendsSummary(listOf("Evan"), AppLanguage.EN))
        assertEquals("Evan & Farel", formatTaggedFriendsSummary(listOf("Evan", "Farel"), AppLanguage.EN))
        assertEquals(
            "Evan, Farel & 2 lainnya",
            formatTaggedFriendsSummary(listOf("Evan", "Farel", "Dina", "Raka"), AppLanguage.ID),
        )
        assertEquals(
            "Evan, Farel & 2 others",
            formatTaggedFriendsSummary(listOf("Evan", "Farel", "Dina", "Raka"), AppLanguage.EN),
        )
    }

    @Test
    fun groupManagement_rolesRenameValidationAndMemberCount_localizeCleanly() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertTrue(CommunityMemberRole.CREATOR.localizedLabel(idStrings).isNotBlank())
        assertTrue(CommunityMemberRole.CREATOR.localizedLabel(enStrings).isNotBlank())
        assertNotEquals(
            CommunityMemberRole.MEMBER.localizedLabel(idStrings),
            CommunityMemberRole.MEMBER.localizedLabel(enStrings),
        )

        assertNull(validateCommunityRename("Lari Pagi Medan", AppLanguage.ID))
        assertNull(validateCommunityRename("Lari Pagi Medan", AppLanguage.EN))
        assertNotEquals(
            validateCommunityRename("   ", AppLanguage.ID),
            validateCommunityRename("   ", AppLanguage.EN),
        )
        assertNotEquals(
            validateCommunityRename("a".repeat(200), AppLanguage.ID),
            validateCommunityRename("a".repeat(200), AppLanguage.EN),
        )

        val countId = formatCommunityMemberCountLabel(12, AppLanguage.ID)
        val countEn = formatCommunityMemberCountLabel(12, AppLanguage.EN)
        assertTrue(countId.contains("12"))
        assertTrue(countEn.contains("12"))
        assertNotEquals(countId, countEn)
    }

    @Test
    fun presenceAndSystemNotifications_buildPureJvmLocalizedContent() {
        assertEquals("Online", formatDirectChatPresenceLabel(isOnline = true, language = AppLanguage.ID))
        assertEquals("Online", formatDirectChatPresenceLabel(isOnline = true, language = AppLanguage.EN))
        assertEquals("Offline", formatDirectChatPresenceLabel(isOnline = false, language = AppLanguage.ID))
        assertEquals("Offline", formatDirectChatPresenceLabel(isOnline = false, language = AppLanguage.EN))

        // Chat notification: venue invite & fallback kosong
        val inviteId = buildChatNotificationContent(
            roomName = "Grup Lari",
            isGroup = true,
            senderName = "Raka",
            messageText = "",
            venueInviteTitle = "Stadion Mini USU",
            language = AppLanguage.ID,
        )
        val inviteEn = buildChatNotificationContent(
            roomName = "Grup Lari",
            isGroup = true,
            senderName = "Raka",
            messageText = "",
            venueInviteTitle = "Stadion Mini USU",
            language = AppLanguage.EN,
        )
        assertEquals("Grup Lari", inviteId.title)
        assertEquals("Grup Lari", inviteEn.title)
        assertTrue(inviteId.body.contains("Stadion Mini USU"))
        assertTrue(inviteEn.body.contains("Stadion Mini USU"))
        assertNotEquals(inviteId.body, inviteEn.body)

        val emptyFallbackId = buildChatNotificationContent(
            roomName = "",
            isGroup = false,
            senderName = "",
            messageText = "",
            language = AppLanguage.ID,
        )
        val emptyFallbackEn = buildChatNotificationContent(
            roomName = "",
            isGroup = false,
            senderName = "",
            messageText = "",
            language = AppLanguage.EN,
        )
        assertNotEquals(emptyFallbackId.title, emptyFallbackEn.title)
        assertNotEquals(emptyFallbackId.body, emptyFallbackEn.body)

        // Social notifications untuk seluruh NotificationType
        NotificationType.entries.forEach { type ->
            val contentId = buildSocialNotificationContent(actorName = "Dina", type = type, language = AppLanguage.ID)
            val contentEn = buildSocialNotificationContent(actorName = "Dina", type = type, language = AppLanguage.EN)
            assertTrue(contentId.title.isNotBlank() && contentId.body.isNotBlank())
            assertTrue(contentEn.title.isNotBlank() && contentEn.body.isNotBlank())
            assertNotEquals("Judul notifikasi ${type.name} harus berbeda ID vs EN", contentId.title, contentEn.title)
            assertNotEquals("Isi notifikasi ${type.name} harus berbeda ID vs EN", contentId.body, contentEn.body)
        }
    }

    // =========================================================================
    // 5. Fase 3.1: Auth ala X, Profile ala IG, PostDetailScreen & ImageViewer
    // =========================================================================

    @Test
    fun phase31_authProfilePostDetailAndImageViewerStrings_localizeCleanly() {
        val id = AppStringsProvider.get(AppLanguage.ID)
        val en = AppStringsProvider.get(AppLanguage.EN)

        // AuthStrings
        assertEquals("atau", id.auth.orDivider)
        assertEquals("or", en.auth.orDivider)
        assertTrue(id.auth.continueWithGoogle.isNotBlank() && en.auth.continueWithGoogle.isNotBlank())
        assertNotEquals(id.auth.continueWithGoogle, en.auth.continueWithGoogle)
        assertEquals("Kembali", id.auth.authBackDesc)
        assertEquals("Back", en.auth.authBackDesc)

        // ProfileStrings: 3 tab baru, Business Dashboard strip & Share Profile
        assertEquals("Foto", id.profile.tabPhotosLabel)
        assertEquals("Photos", en.profile.tabPhotosLabel)
        assertEquals("Feed", id.profile.tabFeedLabel)
        assertEquals("Feed", en.profile.tabFeedLabel)
        assertEquals("Ditandai", id.profile.tabTagLabel)
        assertEquals("Tagged", en.profile.tabTagLabel)

        assertEquals("Dashboard Bisnis", id.profile.businessDashboardTitle)
        assertEquals("Business Dashboard", en.profile.businessDashboardTitle)
        assertEquals("Kelola lokasi bisnismu", id.profile.businessDashboardVenueSummary(0))
        assertEquals("Manage your business venues", en.profile.businessDashboardVenueSummary(0))
        assertEquals("1 lokasi dikelola", id.profile.businessDashboardVenueSummary(1))
        assertEquals("1 managed venue", en.profile.businessDashboardVenueSummary(1))
        assertEquals("3 lokasi dikelola", id.profile.businessDashboardVenueSummary(3))
        assertEquals("3 managed venues", en.profile.businessDashboardVenueSummary(3))

        assertEquals("Bagikan Profil", id.profile.shareProfileChooserTitle)
        assertEquals("Share Profile", en.profile.shareProfileChooserTitle)
        assertEquals(
            "Lihat profil Bibi Olahraga (@bibi.olahraga) di OlahragaKuy!",
            id.profile.shareProfileText("Bibi Olahraga", "@bibi.olahraga"),
        )
        assertEquals(
            "Check out Bibi Olahraga (@bibi.olahraga) on OlahragaKuy!",
            en.profile.shareProfileText("Bibi Olahraga", "bibi.olahraga"),
        )

        // FeedStrings: PostDetailScreen
        assertEquals("Postingan", id.feed.postDetailTitle)
        assertEquals("Post", en.feed.postDetailTitle)
        assertEquals("Komentar", id.feed.postDetailCommentsHeader)
        assertEquals("Comments", en.feed.postDetailCommentsHeader)
        assertEquals("Komentar (5)", id.feed.postDetailCommentsCount(5))
        assertEquals("Comments (5)", en.feed.postDetailCommentsCount(5))
        assertEquals("Komentar (0)", id.feed.postDetailCommentsCount(-2))
        assertEquals("Comments (0)", en.feed.postDetailCommentsCount(-2))
        assertTrue(id.feed.postDetailNotFoundTitle.isNotBlank() && en.feed.postDetailNotFoundTitle.isNotBlank())
        assertNotEquals(id.feed.postDetailNotFoundTitle, en.feed.postDetailNotFoundTitle)
        assertTrue(id.feed.postDetailNotFoundSubtitle.isNotBlank() && en.feed.postDetailNotFoundSubtitle.isNotBlank())
        assertNotEquals(id.feed.postDetailNotFoundSubtitle, en.feed.postDetailNotFoundSubtitle)
        assertTrue(id.feed.postDetailLoadError.isNotBlank() && en.feed.postDetailLoadError.isNotBlank())
        assertNotEquals(id.feed.postDetailLoadError, en.feed.postDetailLoadError)
        assertEquals("Kembali", id.feed.postDetailBackButton)
        assertEquals("Go Back", en.feed.postDetailBackButton)
        assertEquals("Postingan berhasil dihapus", id.feed.postDetailDeletedMessage)
        assertEquals("Post deleted", en.feed.postDetailDeletedMessage)

        // FeedStrings: KuyFullscreenImageViewer
        assertEquals("Tutup tampilan gambar", id.feed.imageViewerCloseDesc)
        assertEquals("Close image viewer", en.feed.imageViewerCloseDesc)
        assertEquals("Foto postingan layar penuh", id.feed.imageViewerImageDesc)
        assertEquals("Fullscreen post image", en.feed.imageViewerImageDesc)
        assertEquals("Suka", id.feed.imageViewerLikeDesc)
        assertEquals("Like", en.feed.imageViewerLikeDesc)
        assertEquals("Batal suka", id.feed.imageViewerUnlikeDesc)
        assertEquals("Unlike", en.feed.imageViewerUnlikeDesc)
        assertEquals("Komentar", id.feed.imageViewerCommentDesc)
        assertEquals("Comment", en.feed.imageViewerCommentDesc)
        assertEquals("Bagikan", id.feed.imageViewerShareDesc)
        assertEquals("Share", en.feed.imageViewerShareDesc)
    }

    // =========================================================================
    // 6. Fase 3.2: Caption 3 Baris, Batas 500 Karakter, & Reply Composer Ala X
    // =========================================================================

    @Test
    fun phase32_captionLimitShowMoreAndReplyComposerStrings_localizeCleanly() {
        val id = AppStringsProvider.get(AppLanguage.ID)
        val en = AppStringsProvider.get(AppLanguage.EN)

        // Caption 3 baris + Show more
        assertEquals("Lihat selengkapnya", id.feed.captionShowMore)
        assertEquals("Show more", en.feed.captionShowMore)

        // Batas caption 500 karakter
        assertEquals("Caption maksimal 500 karakter", id.feed.formatPostCaptionTooLong())
        assertEquals("Caption can be at most 500 characters", en.feed.formatPostCaptionTooLong())
        assertEquals("Caption maksimal 280 karakter", id.feed.formatPostCaptionTooLong(280))
        assertEquals("Caption can be at most 280 characters", en.feed.formatPostCaptionTooLong(280))

        // Reply Composer Ala X
        assertEquals("Tulis balasan...", id.feed.postDetailReplyTriggerPlaceholder)
        assertEquals("Post your reply", en.feed.postDetailReplyTriggerPlaceholder)
        assertEquals("Balas", id.feed.replyComposerSubmitLabel)
        assertEquals("Reply", en.feed.replyComposerSubmitLabel)
        assertEquals("Mengirim...", id.feed.replyComposerSubmittingLabel)
        assertEquals("Replying...", en.feed.replyComposerSubmittingLabel)
        assertEquals("Membalas @budi_lari", id.feed.formatReplyingTo("budi_lari"))
        assertEquals("Membalas @budi_lari", id.feed.formatReplyingTo("@budi_lari"))
        assertEquals("Replying to @budi_lari", en.feed.formatReplyingTo("budi_lari"))
        assertEquals("Replying to @budi_lari", en.feed.formatReplyingTo(" @budi_lari "))
        assertEquals("Tutup balasan", id.feed.replyComposerCloseDesc)
        assertEquals("Close reply", en.feed.replyComposerCloseDesc)
        assertEquals("Postingan foto", id.feed.replyComposerPhotoOnlyFallback)
        assertEquals("Photo post", en.feed.replyComposerPhotoOnlyFallback)
    }

    // =========================================================================
    // 7. Fase 3.2: Dialog Chat Ringkas Ala WhatsApp
    // =========================================================================

    @Test
    fun phase32_chatDialogStrings_areShortWhatsAppStyleInIdAndEn() {
        val id = AppStringsProvider.get(AppLanguage.ID)
        val en = AppStringsProvider.get(AppLanguage.EN)

        // Hapus 1 DM
        assertEquals("Hapus chat dengan \"Budi\"?", id.chat.deleteDmTitle("Budi"))
        assertEquals("Delete chat with \"Budi\"?", en.chat.deleteDmTitle("Budi"))

        // Hapus 1 komunitas arsip
        assertEquals("Hapus \"Lari Pagi\"?", id.chat.batchDeleteSingleTitle("Lari Pagi"))
        assertEquals("Delete \"Lari Pagi\"?", en.chat.batchDeleteSingleTitle("Lari Pagi"))

        // Hapus N chat (multi-select DM/arsip) dan judul campuran memakai template yang sama
        assertEquals("Hapus 3 chat?", id.chat.batchDeleteMultiChatsTitle(3))
        assertEquals("Delete 3 chats?", en.chat.batchDeleteMultiChatsTitle(3))
        assertEquals("Hapus 4 chat?", id.chat.batchMixedTitle(4))
        assertEquals("Delete 4 chats?", en.chat.batchMixedTitle(4))

        // Keluar 1 / N komunitas aktif
        assertEquals("Keluar dari \"Lari Pagi\"?", id.chat.batchExitSingleCommunityTitle("Lari Pagi"))
        assertEquals("Leave \"Lari Pagi\"?", en.chat.batchExitSingleCommunityTitle("Lari Pagi"))
        assertEquals("Keluar dari 2 komunitas?", id.chat.batchExitMultiCommunitiesTitle(2))
        assertEquals("Leave 2 communities?", en.chat.batchExitMultiCommunitiesTitle(2))

        // Body 1 kalimat singkat (campuran & anggota terakhir)
        assertEquals("Kamu juga akan keluar dari komunitas aktif.", id.chat.batchMixedBody)
        assertEquals("You'll also leave active communities.", en.chat.batchMixedBody)
        assertEquals(
            "Komunitas akan dihapus karena kamu anggota terakhir.",
            id.chat.exitCommunityLastMemberBody,
        )
        assertEquals(
            "This community will be deleted since you're the last member.",
            en.chat.exitCommunityLastMemberBody,
        )

        // Label tombol aksi
        assertEquals("Keluar", id.chat.exitConfirmButton)
        assertEquals("Leave", en.chat.exitConfirmButton)
        assertEquals("Keluar & hapus", id.chat.actionExitAndDeleteFromChat)
        assertEquals("Leave & delete", en.chat.actionExitAndDeleteFromChat)
        assertEquals("Hapus", id.common.delete)
        assertEquals("Delete", en.common.delete)
        assertEquals("Batal", id.common.cancel)
        assertEquals("Cancel", en.common.cancel)

        // Body dialog harus 1 kalimat pendek (tanpa paragraf panjang)
        listOf(
            id.chat.batchMixedBody,
            en.chat.batchMixedBody,
            id.chat.exitCommunityLastMemberBody,
            en.chat.exitCommunityLastMemberBody,
        ).forEach { body ->
            assertTrue("Body dialog terlalu panjang: $body", body.length <= 70)
            assertFalse("Body dialog harus 1 kalimat: $body", body.trimEnd('.').contains(". "))
        }
    }

    // =========================================================================
    // 8. Fase 3.3: Multi-Foto pada Postingan (Maksimal 5 Foto)
    // =========================================================================

    @Test
    fun phase33_multiImagePostStrings_localizeCleanly() {
        val id = AppStringsProvider.get(AppLanguage.ID)
        val en = AppStringsProvider.get(AppLanguage.EN)

        // 1. Pilih foto (CreatePostScreen & sheet Galeri/Kamera)
        assertEquals("Foto (2/5)", id.feed.formatAddPhotoWithCount(2, 5))
        assertEquals("Photos (2/5)", en.feed.formatAddPhotoWithCount(2, 5))
        assertEquals("Pilih dari Galeri", id.feed.createPostPhotoSheetGallery)
        assertEquals("Choose from Gallery", en.feed.createPostPhotoSheetGallery)
        assertEquals("Ambil Foto", id.feed.createPostPhotoSheetCamera)
        assertEquals("Take Photo", en.feed.createPostPhotoSheetCamera)
        assertEquals("Tambah foto", id.feed.createPostAddPhotoStripDesc)
        assertEquals("Add photo", en.feed.createPostAddPhotoStripDesc)
        assertEquals("Hapus foto 3", id.feed.formatRemovePhotoDesc(3))
        assertEquals("Remove photo 3", en.feed.formatRemovePhotoDesc(3))

        // 2. Peringatan batas & error kamera/upload
        assertEquals("Maksimal 5 foto per postingan", id.feed.formatMaxPhotosReached(5))
        assertEquals("Up to 5 photos per post", en.feed.formatMaxPhotosReached(5))
        assertEquals("Hanya 5 foto pertama yang dipilih", id.feed.formatPhotosTrimmedToLimit(5))
        assertEquals("Only the first 5 photos were kept", en.feed.formatPhotosTrimmedToLimit(5))
        assertEquals("Gagal membuka kamera", id.feed.createPostCameraOpenError)
        assertEquals("Unable to open camera", en.feed.createPostCameraOpenError)
        assertEquals("Mengunggah foto 2/5...", id.feed.formatUploadingPhotoProgress(2, 5))
        assertEquals("Uploading photo 2/5...", en.feed.formatUploadingPhotoProgress(2, 5))

        // 3. Carousel feed, grid profil IG, fullscreen viewer, & edit post terkunci
        assertEquals("Foto 2 dari 5", id.feed.formatPhotoPosition(2, 5))
        assertEquals("Photo 2 of 5", en.feed.formatPhotoPosition(2, 5))
        assertEquals("Postingan dengan 4 foto", id.feed.formatMultiPhotoBadgeDesc(4))
        assertEquals("Post with 4 photos", en.feed.formatMultiPhotoBadgeDesc(4))
        assertEquals("Foto Postingan (3) · Tidak dapat diubah", id.feed.formatLockedPhotosCount(3))
        assertEquals("Post Photos (3) · Locked", en.feed.formatLockedPhotosCount(3))
    }

    // =========================================================================
    // 9. Fase 3.5: Keamanan Akun (AccountSecurityStrings - ID ↔ EN)
    // =========================================================================

    @Test
    fun phase35_accountSecurityStrings_allKeysNonBlankAndDistinctBetweenIdAndEn() {
        val id = AppStringsProvider.get(AppLanguage.ID).accountSecurity
        val en = AppStringsProvider.get(AppLanguage.EN).accountSecurity

        val allPairs: List<Pair<String, Pair<String, String>>> = listOf(
            // 1. Seksi & baris pengaturan
            "sectionAccountSecurity" to (id.sectionAccountSecurity to en.sectionAccountSecurity),
            "sectionPreferences" to (id.sectionPreferences to en.sectionPreferences),
            "sectionBusinessAccount" to (id.sectionBusinessAccount to en.sectionBusinessAccount),
            "sectionModeration" to (id.sectionModeration to en.sectionModeration),
            "sectionSession" to (id.sectionSession to en.sectionSession),
            "activeEmailLabel" to (id.activeEmailLabel to en.activeEmailLabel),
            "emailNotAvailable" to (id.emailNotAvailable to en.emailNotAvailable),
            "signInMethodEmailPassword" to (id.signInMethodEmailPassword to en.signInMethodEmailPassword),
            "signInMethodGoogle" to (id.signInMethodGoogle to en.signInMethodGoogle),
            "signInMethodGoogleAndPassword" to (id.signInMethodGoogleAndPassword to en.signInMethodGoogleAndPassword),
            "changeEmailRowSubtitleDefault" to (id.changeEmailRowSubtitleDefault to en.changeEmailRowSubtitleDefault),
            "changeEmailRowSubtitlePendingTemplate" to (id.changeEmailRowSubtitlePendingTemplate to en.changeEmailRowSubtitlePendingTemplate),
            "changePasswordRowSubtitleDefault" to (id.changePasswordRowSubtitleDefault to en.changePasswordRowSubtitleDefault),
            "managedByGoogleSubtitle" to (id.managedByGoogleSubtitle to en.managedByGoogleSubtitle),
            "businessNameRowTitle" to (id.businessNameRowTitle to en.businessNameRowTitle),
            "businessNameNotRegistered" to (id.businessNameNotRegistered to en.businessNameNotRegistered),
            "businessNamePendingBadgeTemplate" to (id.businessNamePendingBadgeTemplate to en.businessNamePendingBadgeTemplate),
            "businessNameRejectedBadgeTemplate" to (id.businessNameRejectedBadgeTemplate to en.businessNameRejectedBadgeTemplate),
            "switchToBusinessSubtitle" to (id.switchToBusinessSubtitle to en.switchToBusinessSubtitle),
            "switchToRegularSubtitle" to (id.switchToRegularSubtitle to en.switchToRegularSubtitle),
            "historyActionSubtitle" to (id.historyActionSubtitle to en.historyActionSubtitle),
            "logoutRowSubtitle" to (id.logoutRowSubtitle to en.logoutRowSubtitle),

            // 2. Layar Ganti Email
            "changeEmailScreenSubtitle" to (id.changeEmailScreenSubtitle to en.changeEmailScreenSubtitle),
            "currentEmailLabel" to (id.currentEmailLabel to en.currentEmailLabel),
            "newEmailLabel" to (id.newEmailLabel to en.newEmailLabel),
            "newEmailPlaceholder" to (id.newEmailPlaceholder to en.newEmailPlaceholder),
            "currentPasswordLabel" to (id.currentPasswordLabel to en.currentPasswordLabel),
            "sendVerificationLinkButton" to (id.sendVerificationLinkButton to en.sendVerificationLinkButton),
            "verificationSentTitle" to (id.verificationSentTitle to en.verificationSentTitle),
            "verificationSentMessageTemplate" to (id.verificationSentMessageTemplate to en.verificationSentMessageTemplate),
            "checkVerificationStatusButton" to (id.checkVerificationStatusButton to en.checkVerificationStatusButton),
            "emailSyncVerifiedMessageTemplate" to (id.emailSyncVerifiedMessageTemplate to en.emailSyncVerifiedMessageTemplate),
            "emailSyncStillPendingMessage" to (id.emailSyncStillPendingMessage to en.emailSyncStillPendingMessage),
            "googleEmailManagedTitle" to (id.googleEmailManagedTitle to en.googleEmailManagedTitle),
            "googleEmailManagedDescription" to (id.googleEmailManagedDescription to en.googleEmailManagedDescription),

            // 3. Layar Ganti Kata Sandi
            "changePasswordScreenSubtitle" to (id.changePasswordScreenSubtitle to en.changePasswordScreenSubtitle),
            "newPasswordLabel" to (id.newPasswordLabel to en.newPasswordLabel),
            "confirmNewPasswordLabel" to (id.confirmNewPasswordLabel to en.confirmNewPasswordLabel),
            "saveNewPasswordButton" to (id.saveNewPasswordButton to en.saveNewPasswordButton),
            "passwordUpdatedTitle" to (id.passwordUpdatedTitle to en.passwordUpdatedTitle),
            "passwordUpdatedMessage" to (id.passwordUpdatedMessage to en.passwordUpdatedMessage),
            "googlePasswordManagedTitle" to (id.googlePasswordManagedTitle to en.googlePasswordManagedTitle),
            "googlePasswordManagedDescription" to (id.googlePasswordManagedDescription to en.googlePasswordManagedDescription),

            // 4. Error validasi & Firebase Auth
            "errorNewEmailSameAsCurrent" to (id.errorNewEmailSameAsCurrent to en.errorNewEmailSameAsCurrent),
            "errorCurrentPasswordEmpty" to (id.errorCurrentPasswordEmpty to en.errorCurrentPasswordEmpty),
            "errorCurrentPasswordWrong" to (id.errorCurrentPasswordWrong to en.errorCurrentPasswordWrong),
            "errorNewPasswordSameAsCurrent" to (id.errorNewPasswordSameAsCurrent to en.errorNewPasswordSameAsCurrent),
            "errorRequiresRecentLogin" to (id.errorRequiresRecentLogin to en.errorRequiresRecentLogin),
            "errorSessionExpiredReLogin" to (id.errorSessionExpiredReLogin to en.errorSessionExpiredReLogin),
            "errorChangeEmailFailedGeneric" to (id.errorChangeEmailFailedGeneric to en.errorChangeEmailFailedGeneric),
            "errorChangePasswordFailedGeneric" to (id.errorChangePasswordFailedGeneric to en.errorChangePasswordFailedGeneric),
            "errorEmailChangeNotAllowed" to (id.errorEmailChangeNotAllowed to en.errorEmailChangeNotAllowed),
            "errorReloadEmailStatusFailed" to (id.errorReloadEmailStatusFailed to en.errorReloadEmailStatusFailed),
        )

        assertEquals(53, allPairs.size)
        allPairs.forEach { (keyName, pair) ->
            val (idVal, enVal) = pair
            assertTrue("Key ID '$keyName' tidak boleh kosong", idVal.isNotBlank())
            assertTrue("Key EN '$keyName' tidak boleh kosong", enVal.isNotBlank())
            assertNotEquals("Key '$keyName' harus berbeda antara ID dan EN", idVal, enVal)
        }
    }

    @Test
    fun phase35_accountSecurityFormatHelpers_replacePlaceholdersCleanly() {
        val id = AppStringsProvider.get(AppLanguage.ID).accountSecurity
        val en = AppStringsProvider.get(AppLanguage.EN).accountSecurity

        val pendingEmailId = id.changeEmailRowSubtitlePending("  baru@olahragakuy.id  ")
        val pendingEmailEn = en.changeEmailRowSubtitlePending("  baru@olahragakuy.id  ")
        assertEquals("Menunggu verifikasi ke baru@olahragakuy.id", pendingEmailId)
        assertEquals("Awaiting verification for baru@olahragakuy.id", pendingEmailEn)

        val pendingBizId = id.businessNamePendingBadge("  Arena Sehat Medan  ")
        val pendingBizEn = en.businessNamePendingBadge("  Arena Sehat Medan  ")
        assertEquals("Menunggu ACC Admin: Arena Sehat Medan", pendingBizId)
        assertEquals("Pending Admin approval: Arena Sehat Medan", pendingBizEn)

        val rejectedBizId = id.businessNameRejectedBadge("  Dokumen kurang jelas  ")
        val rejectedBizEn = en.businessNameRejectedBadge("  Document is unclear  ")
        assertEquals("Pengajuan ditolak: Dokumen kurang jelas", rejectedBizId)
        assertEquals("Request rejected: Document is unclear", rejectedBizEn)

        val verificationSentId = id.verificationSentMessage("  new@example.com  ")
        val verificationSentEn = en.verificationSentMessage("  new@example.com  ")
        assertTrue(verificationSentId.contains("new@example.com"))
        assertTrue(verificationSentEn.contains("new@example.com"))
        assertNotEquals(verificationSentId, verificationSentEn)

        val verifiedSyncId = id.emailSyncVerifiedMessage("  aktif@example.com  ")
        val verifiedSyncEn = en.emailSyncVerifiedMessage("  aktif@example.com  ")
        assertTrue(verifiedSyncId.contains("aktif@example.com"))
        assertTrue(verifiedSyncEn.contains("aktif@example.com"))
        assertNotEquals(verifiedSyncId, verifiedSyncEn)

        val allFormatted = listOf(
            pendingEmailId,
            pendingEmailEn,
            pendingBizId,
            pendingBizEn,
            rejectedBizId,
            rejectedBizEn,
            verificationSentId,
            verificationSentEn,
            verifiedSyncId,
            verifiedSyncEn,
        )
        val positionalPlaceholder = "%1" + "$" + "s"
        allFormatted.forEach { formatted ->
            assertTrue("Hasil format tidak boleh kosong", formatted.isNotBlank())
            assertFalse("Masih ada placeholder %s yang belum terganti: $formatted", formatted.contains("%s"))
            assertFalse(
                "Masih ada placeholder positional yang belum terganti: $formatted",
                formatted.contains(positionalPlaceholder),
            )
        }
    }

    // =========================================================================
    // 10. Fase 3.6: Admin Suite (BusinessClaimModerationStrings - ID ↔ EN)
    // =========================================================================

    @Test
    fun phase36_adminBusinessNameModerationKeys_nonBlankAndDistinctBetweenIdAndEn() {
        val id = AppStringsProvider.get(AppLanguage.ID).businessClaimModeration
        val en = AppStringsProvider.get(AppLanguage.EN).businessClaimModeration

        val pairs: List<Pair<String, Pair<String, String>>> = listOf(
            "adminBusinessNameSearchPlaceholder" to (id.adminBusinessNameSearchPlaceholder to en.adminBusinessNameSearchPlaceholder),
            "adminBusinessNameFilteredEmptyTitle" to (id.adminBusinessNameFilteredEmptyTitle to en.adminBusinessNameFilteredEmptyTitle),
            "adminBusinessNameFilteredEmptyBody" to (id.adminBusinessNameFilteredEmptyBody to en.adminBusinessNameFilteredEmptyBody),
            "adminBusinessNameDetailTitle" to (id.adminBusinessNameDetailTitle to en.adminBusinessNameDetailTitle),
            "adminBusinessNameReviewedByTemplate" to (id.adminBusinessNameReviewedByTemplate to en.adminBusinessNameReviewedByTemplate),
        )

        assertEquals(5, pairs.size)
        pairs.forEach { (keyName, pair) ->
            val (idVal, enVal) = pair
            assertTrue("Key ID '$keyName' tidak boleh kosong", idVal.isNotBlank())
            assertTrue("Key EN '$keyName' tidak boleh kosong", enVal.isNotBlank())
            assertNotEquals("Key '$keyName' harus berbeda antara ID dan EN", idVal, enVal)
        }

        val reviewedId = id.formatAdminBusinessNameReviewedBy("Admin OlahragaKuy")
        val reviewedEn = en.formatAdminBusinessNameReviewedBy("Admin OlahragaKuy")
        assertEquals("Ditinjau oleh Admin OlahragaKuy", reviewedId)
        assertEquals("Reviewed by Admin OlahragaKuy", reviewedEn)
        assertFalse(reviewedId.contains("%s"))
        assertFalse(reviewedEn.contains("%s"))
    }

    // =========================================================================
    // 11. Fase 3.7: Venue Management Minimalis & Top Bar Pill (ID ↔ EN)
    // =========================================================================

    @Test
    fun phase37_businessVenueUiMinimalKeys_nonBlankAndDistinctBetweenIdAndEn() {
        val id = AppStringsProvider.get(AppLanguage.ID).businessVenueUi
        val en = AppStringsProvider.get(AppLanguage.EN).businessVenueUi

        val pairs: List<Pair<String, Pair<String, String>>> = listOf(
            "addLocationShortButton" to (id.addLocationShortButton to en.addLocationShortButton),
            "hubManageAndAddVenuesSubtitle" to (id.hubManageAndAddVenuesSubtitle to en.hubManageAndAddVenuesSubtitle),
            "hubAdminRequestsSubtitle" to (id.hubAdminRequestsSubtitle to en.hubAdminRequestsSubtitle),
            "hubModerationHistorySubtitle" to (id.hubModerationHistorySubtitle to en.hubModerationHistorySubtitle),
            "hubManageVenuesSubtitle" to (id.hubManageVenuesSubtitle to en.hubManageVenuesSubtitle),
            "hubSubmissionsSubtitle" to (id.hubSubmissionsSubtitle to en.hubSubmissionsSubtitle),
            "hubSubmissionHistorySubtitle" to (id.hubSubmissionHistorySubtitle to en.hubSubmissionHistorySubtitle),
        )

        assertEquals(7, pairs.size)
        pairs.forEach { (keyName, pair) ->
            val (idVal, enVal) = pair
            assertTrue("Key ID '$keyName' tidak boleh kosong", idVal.isNotBlank())
            assertTrue("Key EN '$keyName' tidak boleh kosong", enVal.isNotBlank())
            assertNotEquals("Key '$keyName' harus berbeda antara ID dan EN", idVal, enVal)
        }
    }
}
