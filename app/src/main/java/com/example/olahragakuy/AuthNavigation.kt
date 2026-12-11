package com.example.olahragakuy

import android.Manifest
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.navigation.NavType
import com.example.olahragakuy.ui.components.RefreshRegistry
import com.example.olahragakuy.ui.components.KuyRefreshHost
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.olahragakuy.pages.HomeScreen
import com.example.olahragakuy.pages.LoginScreen
import com.example.olahragakuy.pages.OpeningScreen
import com.example.olahragakuy.pages.RegisterScreen
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_MEMBER
import com.example.olahragakuy.pages.business.AdminBusinessNameModerationScreen
import com.example.olahragakuy.pages.business.BusinessVenueSettingsScreen
import com.example.olahragakuy.pages.business.isAdminRole
import com.example.olahragakuy.pages.business.isBusinessRole
import com.example.olahragakuy.pages.business.normalizeAccountRole
import com.example.olahragakuy.pages.clearGoogleCredentialState
import com.example.olahragakuy.pages.posts.ChatScreen
import com.example.olahragakuy.pages.posts.CreatePostScreen
import com.example.olahragakuy.pages.posts.NotificationScreen
import com.example.olahragakuy.pages.posts.RealtimeBadgePrefs
import com.example.olahragakuy.pages.posts.RealtimeBadgeStore
import com.example.olahragakuy.pages.posts.EditPostBridge
import com.example.olahragakuy.pages.posts.EditPostScreen
import com.example.olahragakuy.pages.posts.EditPostTarget
import com.example.olahragakuy.pages.posts.PostDetailScreen
import com.example.olahragakuy.pages.posts.RealtimeSystemNotifier
import com.example.olahragakuy.pages.posts.SearchPostScreen
import com.example.olahragakuy.pages.posts.UserPresenceManager
import com.example.olahragakuy.pages.posts.clearLocalChatSessionCache
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.ensureDirectChatRoom
import com.example.olahragakuy.pages.posts.observeRealtimeBadges
import com.example.olahragakuy.pages.posts.resolveDisplayName
import com.example.olahragakuy.pages.drinkreminder.DrinkReminderScreen
import com.example.olahragakuy.pages.profile.admin.AdminDashboardReportScreen
import com.example.olahragakuy.pages.profile.user.ChangeEmailScreen
import com.example.olahragakuy.pages.profile.user.ChangePasswordScreen
import com.example.olahragakuy.pages.profile.user.EmailSyncResult
import com.example.olahragakuy.pages.profile.user.FollowListScreen
import com.example.olahragakuy.pages.profile.user.FollowListTab
import com.example.olahragakuy.pages.profile.user.LoggedInProfileScreen
import com.example.olahragakuy.pages.profile.user.OtherUserProfileScreen
import com.example.olahragakuy.pages.profile.user.parseFollowListTab
import com.example.olahragakuy.pages.profile.user.reloadAndSyncAccountEmail
import com.example.olahragakuy.pages.steptracker.StepTrackerScreen
import com.example.olahragakuy.pages.training.CreateCustomWorkoutScreen
import com.example.olahragakuy.pages.training.CustomWorkoutDetailScreen
import com.example.olahragakuy.pages.training.CustomWorkoutListScreen
import com.example.olahragakuy.pages.training.CustomWorkoutStore
import com.example.olahragakuy.pages.training.ExerciseDetailScreen
import com.example.olahragakuy.pages.training.GuidedWorkoutDaysScreen
import com.example.olahragakuy.pages.training.GuidedWorkoutDetailScreen
import com.example.olahragakuy.pages.training.GuidedWorkoutProgressStore
import com.example.olahragakuy.pages.training.HomeWorkoutScreen
import com.example.olahragakuy.pages.training.TrainingHomeScreen
import com.example.olahragakuy.pages.training.WorkoutFirestoreStore
import com.example.olahragakuy.pages.training.WorkoutSessionScreen
import com.example.olahragakuy.pages.training.completeGuidedWorkoutDayForUser
import com.example.olahragakuy.pages.training.deleteCustomWorkoutFromFirestore
import com.example.olahragakuy.pages.training.observeUserCustomWorkouts
import com.example.olahragakuy.pages.training.observeUserGuidedProgress
import com.example.olahragakuy.pages.training.observeWorkoutFirestoreData
import com.example.olahragakuy.pages.training.saveCustomWorkoutToFirestore
import com.example.olahragakuy.pages.training.streak.TrainingStreakStore
import com.example.olahragakuy.pages.training.streak.buildStreakSubtitle
import com.example.olahragakuy.pages.training.streak.observeUserStreak
import com.example.olahragakuy.pages.training.streak.recordWorkoutCompletedForStreak
import com.example.olahragakuy.pages.venuefinder.VenueChatBridge
import com.example.olahragakuy.pages.venuefinder.VenueChatTarget
import com.example.olahragakuy.pages.venuefinder.VenueFinderScreen
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.theme.KuyNavy
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

// Figma: Login -> Home uses Dissolve, Ease Out, 300ms.
private const val HOME_DISSOLVE_MS = 300

@Composable
fun AuthNavigation(
    modifier: Modifier = Modifier,
    onExit: () -> Unit = {},
    openDrinkReminder: Boolean = false,
    onConsumeOpenDrinkReminder: () -> Unit = {},
    openStepTracker: Boolean = false,
    onConsumeOpenStepTracker: () -> Unit = {},
    openChatFromNotification: Boolean = false,
    openChatRoomId: String? = null,
    onConsumeOpenChatFromNotification: () -> Unit = {},
    openNotificationsFromNotification: Boolean = false,
    openNotificationPostId: String? = null,
    onConsumeOpenNotificationsFromNotification: () -> Unit = {},
) {
    val navController = rememberNavController()
    val refreshRegistry = remember { RefreshRegistry() }
    val currentEntry by navController.currentBackStackEntryAsState()
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    var currentUserRole by rememberSaveable { mutableStateOf(ACCOUNT_ROLE_MEMBER) }
    var currentUserBusinessName by remember { mutableStateOf("") }
    var prefilledEmail by rememberSaveable { mutableStateOf("") }
    var isLoggingOut by remember { mutableStateOf(false) }
    val auth = remember { FirebaseAuth.getInstance() }
    var currentUserUid by remember { mutableStateOf(auth.currentUser?.uid) }
    val startDestination = remember {
        if (auth.currentUser != null) "home" else "opening"
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    LaunchedEffect(currentUserUid, currentEntry?.destination?.route) {
        val route = currentEntry?.destination?.route
        val isAuthRoute = route == null || route == "opening" || route == "login" || route == "register"
        if (currentUserUid != null &&
            !isAuthRoute &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !RealtimeSystemNotifier.hasNotificationPermission(context) &&
            !RealtimeBadgePrefs.hasRequestedNotificationPermission(context)
        ) {
            RealtimeBadgePrefs.markNotificationPermissionRequested(context)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserUid = firebaseAuth.currentUser?.uid
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(currentUserUid) {
        val uid = currentUserUid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            clearLocalChatSessionCache()
            VenueChatBridge.setPendingTarget(null)
        }
        val catalogRegistration = if (uid != null) {
            observeWorkoutFirestoreData(autoSeedIfEmpty = true, refreshRegistry = refreshRegistry)
        } else {
            WorkoutFirestoreStore.clear()
            null
        }
        val guidedProgressRegistration = if (uid != null) {
            observeUserGuidedProgress(userId = uid, refreshRegistry = refreshRegistry)
        } else {
            GuidedWorkoutProgressStore.reset()
            null
        }
        val customWorkoutRegistration = if (uid != null) {
            observeUserCustomWorkouts(userId = uid, refreshRegistry = refreshRegistry)
        } else {
            CustomWorkoutStore.clear()
            null
        }
        val streakRegistration = if (uid != null) {
            observeUserStreak(userId = uid, refreshRegistry = refreshRegistry)
        } else {
            TrainingStreakStore.reset()
            null
        }
        val badgeRegistration = if (uid != null) {
            val displayName = auth.currentUser.resolveDisplayName("")
            observeRealtimeBadges(
                context = context,
                userId = uid,
                userDisplayName = displayName,
                refreshRegistry = refreshRegistry,
            )
        } else {
            RealtimeBadgeStore.reset()
            null
        }
        val userRoleRegistration = if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .addRefreshableSnapshotListener(refreshRegistry) { doc, error ->
                    if (error == null && doc != null && doc.exists()) {
                        currentUserRole = normalizeAccountRole(doc.getString("role"))
                        currentUserBusinessName = doc.getString("businessName").orEmpty().trim()
                    }
                }
        } else {
            currentUserRole = ACCOUNT_ROLE_MEMBER
            currentUserBusinessName = ""
            null
        }
        onDispose {
            clearLocalChatSessionCache()
            VenueChatBridge.setPendingTarget(null)
            catalogRegistration?.remove()
            guidedProgressRegistration?.remove()
            customWorkoutRegistration?.remove()
            streakRegistration?.remove()
            badgeRegistration?.remove()
            userRoleRegistration?.remove()
        }
    }

    LaunchedEffect(openDrinkReminder, currentUserRole) {
        if (!openDrinkReminder) return@LaunchedEffect
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentRoute = navController.currentDestination?.route
        val isOnAuthScreen = currentRoute == "opening" || currentRoute == "login" || currentRoute == "register"
        if (currentUser == null || isOnAuthScreen) {
            onConsumeOpenDrinkReminder()
            return@LaunchedEffect
        }
        val isVerifiedOrAdmin = currentUser.isEmailVerified || isAdminRole(currentUserRole)
        if (isVerifiedOrAdmin) {
            onConsumeOpenDrinkReminder()
            if (currentRoute != "drink_reminder") {
                navController.navigate("drink_reminder") {
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(openStepTracker, currentUserRole) {
        if (!openStepTracker) return@LaunchedEffect
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentRoute = navController.currentDestination?.route
        val isOnAuthScreen = currentRoute == "opening" || currentRoute == "login" || currentRoute == "register"
        if (currentUser == null || isOnAuthScreen) {
            onConsumeOpenStepTracker()
            return@LaunchedEffect
        }
        val isVerifiedOrAdmin = currentUser.isEmailVerified || isAdminRole(currentUserRole)
        if (isVerifiedOrAdmin) {
            onConsumeOpenStepTracker()
            if (currentRoute != "step_tracker") {
                navController.navigate("step_tracker") {
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(openChatFromNotification, openChatRoomId, currentUserRole) {
        if (!openChatFromNotification) return@LaunchedEffect
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentRoute = navController.currentDestination?.route
        val isOnAuthScreen = currentRoute == "opening" || currentRoute == "login" || currentRoute == "register"
        if (currentUser == null || isOnAuthScreen) {
            onConsumeOpenChatFromNotification()
            return@LaunchedEffect
        }
        val isVerifiedOrAdmin = currentUser.isEmailVerified || isAdminRole(currentUserRole)
        if (isVerifiedOrAdmin) {
            val targetRoomId = openChatRoomId?.trim().orEmpty()
            onConsumeOpenChatFromNotification()
            VenueChatBridge.setPendingTarget(null)
            val route = if (targetRoomId.isNotEmpty()) {
                "chat?returnDirectlyOnBack=false&roomId=${Uri.encode(targetRoomId)}"
            } else {
                "chat?returnDirectlyOnBack=false"
            }
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(openNotificationsFromNotification, openNotificationPostId, currentUserRole) {
        if (!openNotificationsFromNotification) return@LaunchedEffect
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentRoute = navController.currentDestination?.route
        val isOnAuthScreen = currentRoute == "opening" || currentRoute == "login" || currentRoute == "register"
        if (currentUser == null || isOnAuthScreen) {
            onConsumeOpenNotificationsFromNotification()
            return@LaunchedEffect
        }
        val isVerifiedOrAdmin = currentUser.isEmailVerified || isAdminRole(currentUserRole)
        if (isVerifiedOrAdmin) {
            val targetPostId = openNotificationPostId?.trim().orEmpty()
            onConsumeOpenNotificationsFromNotification()
            val route = if (targetPostId.isNotEmpty()) {
                "notifications?postId=${Uri.encode(targetPostId)}"
            } else {
                "notifications"
            }
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val performSessionResetAndNavigate: (String?, Boolean, String) -> Unit = { uid, clearGoogleCreds, targetRoute ->
        if (!isLoggingOut) {
            isLoggingOut = true
            val logoutUid = uid?.trim()?.takeIf { it.isNotEmpty() }
                ?: if (auth.currentUser != null) (currentUserUid ?: auth.currentUser?.uid) else null
            UserPresenceManager.markOfflineForLogout(logoutUid) {
                currentUserRole = ACCOUNT_ROLE_MEMBER
                currentUserBusinessName = ""
                GuidedWorkoutProgressStore.reset()
                CustomWorkoutStore.clear()
                TrainingStreakStore.reset()
                RealtimeBadgeStore.reset()
                clearLocalChatSessionCache()
                VenueChatBridge.setPendingTarget(null)
                FirebaseAuth.getInstance().signOut()
                if (clearGoogleCreds) {
                    coroutineScope.launch { clearGoogleCredentialState(context) }
                }
                isLoggingOut = false
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val performLogout: (String?, Boolean) -> Unit = { uid, clearGoogleCreds ->
        performSessionResetAndNavigate(uid, clearGoogleCreds, "opening")
    }

    val handleSessionExpiredReLogin: (String, String) -> Unit = { newPrefilledEmail, message ->
        val cleanPrefilled = newPrefilledEmail.trim()
        if (cleanPrefilled.isNotEmpty()) {
            prefilledEmail = cleanPrefilled
        }
        if (!isPreview && message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
        val activeUidForPresence = if (auth.currentUser != null) {
            currentUserUid ?: auth.currentUser?.uid
        } else {
            null
        }
        performSessionResetAndNavigate(activeUidForPresence, false, "login")
    }

    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect
        if (auth.currentUser == null) return@LaunchedEffect
        when (
            val syncResult = reloadAndSyncAccountEmail(
                context = context,
                auth = auth,
                signOutOnSessionRevoked = false,
            )
        ) {
            is EmailSyncResult.Verified -> {
                if (syncResult.message.isNotBlank()) {
                    Toast.makeText(context, syncResult.message, Toast.LENGTH_SHORT).show()
                }
            }

            is EmailSyncResult.Synced,
            is EmailSyncResult.StillPending,
            -> Unit

            is EmailSyncResult.SessionExpiredReLoginRequired -> {
                handleSessionExpiredReLogin(syncResult.prefilledEmail, syncResult.message)
                return@LaunchedEffect
            }

            is EmailSyncResult.Error -> {
                return@LaunchedEffect
            }
        }

        val reloadedUser = auth.currentUser ?: return@LaunchedEffect
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(reloadedUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                val role = normalizeAccountRole(doc.getString("role"))
                if (!isAdminRole(role) && !reloadedUser.isEmailVerified) {
                    performLogout(reloadedUser.uid, false)
                } else {
                    currentUserRole = role
                    currentUserBusinessName = doc.getString("businessName").orEmpty().trim()
                }
            }
            .addOnFailureListener {
                if (!reloadedUser.isEmailVerified) {
                    performLogout(reloadedUser.uid, false)
                }
            }
    }

    val navigateToLogin: () -> Unit = {
        navController.navigate("login") {
            popUpTo("register") { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToOwnProfile: () -> Unit = {
        if (navController.currentDestination?.route != "profile") {
            navController.navigate("profile") {
                popUpTo("home") {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    val navigateToTab: (HomeNavTab) -> Unit = { tab ->
        val targetRoute = when (tab) {
            HomeNavTab.HOME -> "home"
            HomeNavTab.SEARCH -> "search_posts"
            HomeNavTab.TRAINING -> "latihan"
            HomeNavTab.VENUE -> "lokasi"
            HomeNavTab.CHAT -> "chat?returnDirectlyOnBack=false"
        }
        val currentBaseRoute = navController.currentDestination?.route?.substringBefore("?")
        val targetBaseRoute = targetRoute.substringBefore("?")
        if (tab == HomeNavTab.CHAT) {
            VenueChatBridge.setPendingTarget(null)
        }
        if (currentBaseRoute != targetBaseRoute) {
            navController.navigate(targetRoute) {
                popUpTo("home") {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    val navigateToUserProfile: (String, String) -> Unit = { userId, displayName ->
        val cleanUid = userId.trim()
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentUid = currentUser?.uid
        val currentDisplayName = currentUser.resolveDisplayName("").trim()
        val isOwnProfile = (cleanUid.isNotEmpty() && cleanUid == currentUid) ||
            (cleanUid.isEmpty() && currentDisplayName.isNotEmpty() && displayName.trim().equals(currentDisplayName, ignoreCase = true))
        if (isOwnProfile) {
            navigateToOwnProfile()
        } else {
            val encodedUid = Uri.encode(cleanUid)
            val encodedName = Uri.encode(displayName.trim().ifEmpty { strings.commonDefaultUserName })
            navController.navigate("user_profile?userId=$encodedUid&name=$encodedName") {
                launchSingleTop = false
            }
        }
    }

    val navigateToProfileFromChat: (String, String) -> Unit = { userId, displayName ->
        val cleanUid = userId.trim()
        val currentUser = FirebaseAuth.getInstance().currentUser
        val activeUid = currentUserUid ?: currentUser?.uid
        val currentDisplayName = currentUser.resolveDisplayName("").trim()
        val isOwnProfile = (cleanUid.isNotEmpty() && cleanUid == activeUid) ||
            (cleanUid.isEmpty() && currentDisplayName.isNotEmpty() && displayName.trim().equals(currentDisplayName, ignoreCase = true))
        if (isOwnProfile) {
            // Push "profile" TANPA popUpTo("home") agar backstack Chat/GroupInfo tetap utuh saat Back ditekan
            navController.navigate("profile") {
                launchSingleTop = true
            }
        } else if (cleanUid.isNotEmpty()) {
            val encodedUid = Uri.encode(cleanUid)
            val encodedName = Uri.encode(displayName.trim().ifEmpty { strings.commonDefaultUserName })
            navController.navigate("user_profile?userId=$encodedUid&name=$encodedName") {
                launchSingleTop = true
            }
        }
    }

    val navigateToFollowList: (String, String, String, FollowListTab) -> Unit =
        { targetUserId, displayName, username, initialTab ->
            val cleanUid = targetUserId.trim()
            if (cleanUid.isNotEmpty()) {
                val encodedUid = Uri.encode(cleanUid)
                val encodedName = Uri.encode(displayName.trim().ifEmpty { strings.commonDefaultUserName })
                val encodedUsername = Uri.encode(username.trim())
                val encodedTab = Uri.encode(initialTab.routeArg)
                // Push biasa tanpa popUpTo agar posisi scroll & tab profil tetap terjaga saat Back
                navController.navigate(
                    "follow_list?userId=$encodedUid&name=$encodedName&username=$encodedUsername&initialTab=$encodedTab",
                ) {
                    launchSingleTop = false
                }
            }
        }

    val navigateToDirectChat: (String, String) -> Unit = { targetUid, targetName ->
        val encodedUid = Uri.encode(targetUid.trim())
        val encodedName = Uri.encode(targetName.trim().ifEmpty { "Teman" })
        navController.navigate("chat_direct?userId=$encodedUid&name=$encodedName") {
            launchSingleTop = true
        }
    }

    val navigateToVenueFinder: (String) -> Unit = { venueName ->
        val encodedVenueName = Uri.encode(venueName.trim())
        navController.navigate("venue_finder?venueName=$encodedVenueName") {
            launchSingleTop = true
        }
    }

    val navigateToVenueInviteChat: (VenueChatTarget) -> Unit = { target ->
        VenueChatBridge.setPendingTarget(target)
        navController.navigate("chat?returnDirectlyOnBack=true") {
            launchSingleTop = true
        }
    }

    val navigateToEditPost: (EditPostTarget) -> Unit = { target ->
        EditPostBridge.setPendingTarget(target)
        navController.navigate("edit_post") {
            launchSingleTop = true
        }
    }

    val navigateToPostDetail: (String) -> Unit = { postId ->
        val cleanPostId = postId.trim()
        if (cleanPostId.isNotEmpty()) {
            // Push TANPA popUpTo agar NavBackStackEntry layar Profil tetap hidup dan posisi scroll/tab pulih saat kembali
            navController.navigate("post_detail/${Uri.encode(cleanPostId)}") {
                launchSingleTop = true
            }
        }
    }

    val navigateToBusinessVenueSettings: () -> Unit = {
        navController.navigate("business_venue_settings") {
            launchSingleTop = true
        }
    }

    val mainTabRoutes = remember {
        setOf(
            "home",
            "search_posts",
            "latihan",
            "lokasi",
            "chat?returnDirectlyOnBack={returnDirectlyOnBack}&roomId={roomId}",
            "profile",
        )
    }

    KuyRefreshHost(
        registry = refreshRegistry,
        pageKey = currentEntry?.id,
        mapPage = currentEntry?.destination?.route?.let {
            it == "lokasi" || it.startsWith("venue_finder")
        } == true,
        modifier = modifier,
    ) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize().background(KuyNavy),
        // Keep both screens opaque so the window never shows through a crossfade.
        enterTransition = {
            if (initialState.destination.route in mainTabRoutes && targetState.destination.route in mainTabRoutes) {
                fadeIn(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            } else {
                slideInHorizontally(
                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                    initialOffsetX = { it },
                )
            }
        },
        exitTransition = {
            if (targetState.destination.route in mainTabRoutes) {
                fadeOut(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            } else {
                slideOutHorizontally(
                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                    targetOffsetX = { -it },
                )
            }
        },
        popEnterTransition = {
            if (initialState.destination.route in mainTabRoutes && targetState.destination.route in mainTabRoutes) {
                fadeIn(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            } else {
                slideInHorizontally(
                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                    initialOffsetX = { -it },
                )
            }
        },
        popExitTransition = {
            if (initialState.destination.route in mainTabRoutes && targetState.destination.route in mainTabRoutes) {
                fadeOut(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            } else {
                slideOutHorizontally(
                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                    targetOffsetX = { it },
                )
            }
        },
    ) {
        composable("opening") {
            // Opening stays in the back stack so Back from Login/Register returns to onboarding.
            OpeningScreen(
                onLoginClick = {
                    if (FirebaseAuth.getInstance().currentUser != null) {
                        navController.navigate("home") {
                            popUpTo("opening") { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate("login") { launchSingleTop = true }
                    }
                },
                onRegisterClick = { navController.navigate("register") { launchSingleTop = true } },
            )
        }
        composable("login") {
            LoginScreen(
                initialEmail = prefilledEmail,
                onBack = { if (!navController.popBackStack()) onExit() },
                onRegistered = { navController.navigate("register") { launchSingleTop = true } },
                onLoggedIn = { role ->
                    currentUserRole = normalizeAccountRole(role)
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable("register") {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = navigateToLogin,
                onLogin = navigateToLogin,
                onRegisteredWithEmail = { prefilledEmail = it },
                onGoogleSignedIn = { role ->
                    currentUserRole = normalizeAccountRole(role)
                    navController.navigate("home") {
                        popUpTo("opening") { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = "home",
            enterTransition = {
                fadeIn(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(HOME_DISSOLVE_MS, easing = FastOutSlowInEasing))
            },
        ) {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val streakSummary = TrainingStreakStore.summaryFor(activeUid)
            val unreadNotifCount = RealtimeBadgeStore.unreadNotificationTotalFor(activeUid)
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            HomeScreen(
                streakDaysCount = streakSummary.currentStreakDays,
                unreadNotificationCount = unreadNotifCount,
                unreadChatCount = unreadChatCount,
                onStreakClick = { navigateToTab(HomeNavTab.TRAINING) },
                onCreatePost = {
                    navController.navigate("create_post") { launchSingleTop = true }
                },
                onEditPost = navigateToEditPost,
                onSearchClick = {
                    navController.navigate("search_posts") { launchSingleTop = true }
                },
                onNotificationClick = {
                    navController.navigate("notifications") { launchSingleTop = true }
                },
                onChatClick = {
                    VenueChatBridge.setPendingTarget(null)
                    navController.navigate("chat?returnDirectlyOnBack=false") { launchSingleTop = true }
                },
                onTabSelected = navigateToTab,
                onUserProfileClick = navigateToUserProfile,
                onProfileClick = navigateToOwnProfile,
                onOpenPostDetail = navigateToPostDetail,
            )
        }
        composable("lokasi") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            VenueFinderScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.HOME)
                    }
                },
                isAdmin = isAdminRole(currentUserRole),
                onTabSelected = navigateToTab,
                onNavigateToChat = navigateToVenueInviteChat,
                isBusinessAccount = isBusinessRole(currentUserRole),
                onOpenBusinessSettings = navigateToBusinessVenueSettings,
                returnDirectlyOnDetailBack = false,
                currentUserBusinessName = currentUserBusinessName,
                unreadChatCount = unreadChatCount,
            )
        }
        composable(
            route = "venue_finder?venueName={venueName}",
            arguments = listOf(
                navArgument("venueName") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val venueName = entry.arguments?.getString("venueName").orEmpty().ifBlank { null }
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            VenueFinderScreen(
                onBack = { navController.popBackStack() },
                initialFocusedVenueName = venueName,
                isAdmin = isAdminRole(currentUserRole),
                onTabSelected = navigateToTab,
                onNavigateToChat = navigateToVenueInviteChat,
                isBusinessAccount = isBusinessRole(currentUserRole),
                onOpenBusinessSettings = navigateToBusinessVenueSettings,
                returnDirectlyOnDetailBack = true,
                currentUserBusinessName = currentUserBusinessName,
                unreadChatCount = unreadChatCount,
            )
        }
        composable("business_venue_settings") {
            BusinessVenueSettingsScreen(
                isAdmin = isAdminRole(currentUserRole),
                onBack = { navController.popBackStack() },
            )
        }
        composable("latihan") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val streakSummary = TrainingStreakStore.summaryFor(activeUid)
            val unreadNotifCount = RealtimeBadgeStore.unreadNotificationTotalFor(activeUid)
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            TrainingHomeScreen(
                streakDaysCount = streakSummary.currentStreakDays,
                streakDays = streakSummary.weekDays,
                streakSubtitle = buildStreakSubtitle(streakSummary),
                onTabSelected = navigateToTab,
                onHomeWorkoutClick = {
                    navController.navigate("workout_rumahan") {
                        launchSingleTop = true
                    }
                },
                onStepTrackerClick = {
                    navController.navigate("step_tracker") {
                        launchSingleTop = true
                    }
                },
                onWaterReminderClick = {
                    navController.navigate("drink_reminder") {
                        launchSingleTop = true
                    }
                },
                unreadChatCount = unreadChatCount,
                unreadNotificationCount = unreadNotifCount,
                onProfileClick = navigateToOwnProfile,
                onNotificationClick = {
                    navController.navigate("notifications") { launchSingleTop = true }
                },
            )
        }
        composable("workout_rumahan") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            HomeWorkoutScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.TRAINING)
                    }
                },
                onTabSelected = navigateToTab,
                onGuidedWorkoutClick = {
                    navController.navigate("guided_workout_days") {
                        launchSingleTop = true
                    }
                },
                onCustomWorkoutClick = {
                    navController.navigate("custom_workout_list") {
                        launchSingleTop = true
                    }
                },
                unreadChatCount = unreadChatCount,
            )
        }
        composable("custom_workout_list") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            CustomWorkoutListScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.TRAINING)
                    }
                },
                onTabSelected = navigateToTab,
                onWorkoutClick = { workoutId ->
                    navController.navigate("custom_workout_detail/${Uri.encode(workoutId)}") {
                        launchSingleTop = true
                    }
                },
                onAddWorkoutClick = {
                    navController.navigate("custom_workout_create") {
                        launchSingleTop = true
                    }
                },
                unreadChatCount = unreadChatCount,
            )
        }
        composable("custom_workout_create") {
            CreateCustomWorkoutScreen(
                onBack = { navController.popBackStack() },
                onSaveWorkout = { name, selectedExercises, onResult ->
                    val uid = currentUserUid ?: auth.currentUser?.uid.orEmpty()
                    saveCustomWorkoutToFirestore(
                        userId = uid,
                        name = name,
                        selectedExercises = selectedExercises,
                        onResult = onResult,
                    )
                },
                onCreatedContinue = {
                    if (!navController.popBackStack("custom_workout_list", inclusive = false)) {
                        navController.popBackStack()
                    }
                },
            )
        }
        composable(
            route = "custom_workout_detail/{workoutId}",
            arguments = listOf(
                navArgument("workoutId") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val workoutId = entry.arguments?.getString("workoutId").orEmpty()
            CustomWorkoutDetailScreen(
                workoutId = workoutId,
                onBack = { navController.popBackStack() },
                onExerciseClick = { exerciseKey ->
                    navController.navigate("exercise_detail/${Uri.encode(exerciseKey)}") {
                        launchSingleTop = true
                    }
                },
                onStartWorkoutClick = {
                    navController.navigate("custom_workout_session/${Uri.encode(workoutId)}") {
                        launchSingleTop = true
                    }
                },
                onDeleteWorkoutClick = { targetId ->
                    val uid = currentUserUid ?: auth.currentUser?.uid.orEmpty()
                    deleteCustomWorkoutFromFirestore(
                        userId = uid,
                        workoutId = targetId,
                        onResult = { success, _ ->
                            if (success) {
                                navController.popBackStack()
                            }
                        },
                    )
                },
            )
        }
        composable(
            route = "custom_workout_session/{workoutId}",
            arguments = listOf(
                navArgument("workoutId") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val workoutId = entry.arguments?.getString("workoutId").orEmpty()
            val customPlan = CustomWorkoutStore.workoutById(workoutId)
            WorkoutSessionScreen(
                exercises = customPlan?.exercises.orEmpty(),
                onQuitConfirmed = { navController.popBackStack() },
                onWorkoutCompleted = {
                    val uid = currentUserUid ?: auth.currentUser?.uid.orEmpty()
                    recordWorkoutCompletedForStreak(userId = uid)
                },
                onCompletedContinue = {
                    if (!navController.popBackStack("custom_workout_list", inclusive = false)) {
                        navController.popBackStack()
                    }
                },
            )
        }
        composable("guided_workout_days") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val syncedForCurrentUser = activeUid != null && GuidedWorkoutProgressStore.activeUserId == activeUid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            GuidedWorkoutDaysScreen(
                currentUserId = activeUid,
                isLoadingProgress = !syncedForCurrentUser || GuidedWorkoutProgressStore.isLoading,
                highestUnlockedDay = if (syncedForCurrentUser) GuidedWorkoutProgressStore.highestUnlockedDay else 1,
                completedDays = if (syncedForCurrentUser) GuidedWorkoutProgressStore.completedDays else emptySet(),
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.TRAINING)
                    }
                },
                onTabSelected = navigateToTab,
                onDayClick = { dayNumber ->
                    navController.navigate("guided_workout_detail/$dayNumber") {
                        launchSingleTop = true
                    }
                },
                unreadChatCount = unreadChatCount,
            )
        }
        composable(
            route = "guided_workout_detail/{dayNumber}",
            arguments = listOf(
                navArgument("dayNumber") { type = NavType.IntType; defaultValue = 1 },
            ),
        ) { entry ->
            val dayNumber = entry.arguments?.getInt("dayNumber") ?: 1
            GuidedWorkoutDetailScreen(
                dayNumber = dayNumber,
                onBack = { navController.popBackStack() },
                onExerciseClick = { exerciseKey ->
                    navController.navigate("exercise_detail/${Uri.encode(exerciseKey)}") {
                        launchSingleTop = true
                    }
                },
                onStartWorkoutClick = {
                    navController.navigate("guided_workout_session/$dayNumber") {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(
            route = "guided_workout_session/{dayNumber}",
            arguments = listOf(
                navArgument("dayNumber") { type = NavType.IntType; defaultValue = 1 },
            ),
        ) { entry ->
            val dayNumber = entry.arguments?.getInt("dayNumber") ?: 1
            val dayPlan = WorkoutFirestoreStore.dayPlanOrNull(dayNumber)
            WorkoutSessionScreen(
                exercises = dayPlan?.exercises.orEmpty(),
                onQuitConfirmed = { navController.popBackStack() },
                onWorkoutCompleted = {
                    val uid = currentUserUid ?: auth.currentUser?.uid.orEmpty()
                    completeGuidedWorkoutDayForUser(
                        userId = uid,
                        dayNumber = dayNumber,
                    )
                    recordWorkoutCompletedForStreak(userId = uid)
                },
                onCompletedContinue = {
                    if (!navController.popBackStack("guided_workout_days", inclusive = false)) {
                        navController.popBackStack()
                    }
                },
            )
        }
        composable(
            route = "exercise_detail/{exerciseKey}",
            arguments = listOf(
                navArgument("exerciseKey") { type = NavType.StringType; defaultValue = "SIT_UP" },
            ),
        ) { entry ->
            val exerciseKey = entry.arguments?.getString("exerciseKey").orEmpty().ifBlank { "SIT_UP" }
            ExerciseDetailScreen(
                exerciseKey = exerciseKey,
                onBack = { navController.popBackStack() },
            )
        }
        composable("drink_reminder") {
            DrinkReminderScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.TRAINING)
                    }
                },
            )
        }
        composable("step_tracker") {
            StepTrackerScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.TRAINING)
                    }
                },
            )
        }
        composable("profile") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            LoggedInProfileScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.HOME)
                    }
                },
                onHomeClick = { navigateToTab(HomeNavTab.HOME) },
                onTabSelected = navigateToTab,
                onEditPostRequest = navigateToEditPost,
                initialRole = currentUserRole,
                onOpenAdminDashboard = {
                    navController.navigate("admin_dashboard_report") {
                        launchSingleTop = true
                    }
                },
                onOpenAdminBusinessNameRequests = {
                    navController.navigate("admin_business_name_requests") {
                        launchSingleTop = true
                    }
                },
                onOpenVenueSettings = navigateToBusinessVenueSettings,
                onRoleChanged = { newRole ->
                    currentUserRole = normalizeAccountRole(newRole)
                },
                unreadChatCount = unreadChatCount,
                onTaggedFriendClick = navigateToUserProfile,
                onOpenPostDetail = navigateToPostDetail,
                onOpenFollowList = navigateToFollowList,
                onChangeEmail = {
                    navController.navigate("account_change_email") {
                        launchSingleTop = true
                    }
                },
                onChangePassword = {
                    navController.navigate("account_change_password") {
                        launchSingleTop = true
                    }
                },
                onSessionExpiredReLogin = handleSessionExpiredReLogin,
                onLogout = {
                    performLogout(activeUid, true)
                },
            )
        }
        composable("account_change_email") {
            ChangeEmailScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToOwnProfile()
                    }
                },
                onSessionExpiredReLogin = handleSessionExpiredReLogin,
            )
        }
        composable("account_change_password") {
            ChangePasswordScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToOwnProfile()
                    }
                },
                onSessionExpiredReLogin = handleSessionExpiredReLogin,
            )
        }
        composable("admin_dashboard_report") {
            AdminDashboardReportScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable("admin_business_name_requests") {
            AdminBusinessNameModerationScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable("create_post") {
            CreatePostScreen(
                onBack = { navController.popBackStack() },
                onPosted = { navController.popBackStack() },
            )
        }
        composable("edit_post") { entry ->
            val target = remember(entry.id) { EditPostBridge.peekTarget() }
            val closeEditPost: () -> Unit = {
                if (navController.currentBackStackEntry?.id == entry.id) {
                    navController.popBackStack()
                }
            }
            DisposableEffect(entry.id) {
                onDispose {
                    if (EditPostBridge.peekTarget() == target) {
                        EditPostBridge.clear()
                    }
                }
            }
            EditPostScreen(
                target = target,
                onBack = closeEditPost,
                onSaved = closeEditPost,
            )
        }
        composable("search_posts") {
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            val unreadNotifCount = RealtimeBadgeStore.unreadNotificationTotalFor(activeUid)
            SearchPostScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.HOME)
                    }
                },
                onUserProfileClick = navigateToUserProfile,
                onOpenAccountProfile = navigateToUserProfile,
                onTabSelected = navigateToTab,
                showBackButton = false,
                unreadChatCount = unreadChatCount,
                unreadNotificationCount = unreadNotifCount,
                onProfileClick = navigateToOwnProfile,
                onNotificationClick = {
                    navController.navigate("notifications") { launchSingleTop = true }
                },
                onCreatePost = {
                    navController.navigate("create_post") { launchSingleTop = true }
                },
                onOpenPostDetail = navigateToPostDetail,
            )
        }
        composable(
            route = "notifications?postId={postId}",
            arguments = listOf(
                navArgument("postId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val postId = entry.arguments?.getString("postId").orEmpty().ifBlank { null }
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            NotificationScreen(
                onBack = { navController.popBackStack() },
                initialSelectedPostId = postId,
                onEditPost = navigateToEditPost,
                onUserProfileClick = navigateToUserProfile,
                onTabSelected = navigateToTab,
                unreadChatCount = unreadChatCount,
            )
        }
        composable(
            route = "chat?returnDirectlyOnBack={returnDirectlyOnBack}&roomId={roomId}",
            arguments = listOf(
                navArgument("returnDirectlyOnBack") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("roomId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val returnDirectlyOnBack = entry.arguments?.getBoolean("returnDirectlyOnBack") ?: false
            val roomId = entry.arguments?.getString("roomId").orEmpty().ifBlank { null }
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            val openedFromBottomNav = !returnDirectlyOnBack
            ChatScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navigateToTab(HomeNavTab.HOME)
                    }
                },
                initialSelectedRoomId = roomId,
                returnDirectlyOnBack = returnDirectlyOnBack,
                onOpenVenueFinder = navigateToVenueFinder,
                showBottomBar = openedFromBottomNav,
                showBackButton = !openedFromBottomNav,
                unreadChatCount = unreadChatCount,
                onSelectTab = navigateToTab,
                onProfileClick = navigateToOwnProfile,
                onUserProfileClick = navigateToProfileFromChat,
            )
        }
        composable(
            route = "user_profile?userId={userId}&name={name}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType; defaultValue = "" },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val targetUserId = entry.arguments?.getString("userId").orEmpty()
            val targetName = entry.arguments?.getString("name").orEmpty().ifBlank { strings.commonDefaultUserName }
            val activeUid = currentUserUid ?: auth.currentUser?.uid
            val unreadChatCount = RealtimeBadgeStore.unreadChatTotalFor(activeUid)
            OtherUserProfileScreen(
                targetUserId = targetUserId,
                initialDisplayName = targetName,
                onBack = { navController.popBackStack() },
                onMessageClick = navigateToDirectChat,
                onTabSelected = navigateToTab,
                onHomeClick = { navigateToTab(HomeNavTab.HOME) },
                unreadChatCount = unreadChatCount,
                onTaggedFriendClick = navigateToUserProfile,
                onOpenPostDetail = navigateToPostDetail,
                onOpenFollowList = navigateToFollowList,
            )
        }
        composable(
            route = "follow_list?userId={userId}&name={name}&username={username}&initialTab={initialTab}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType; defaultValue = "" },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
                navArgument("username") { type = NavType.StringType; defaultValue = "" },
                navArgument("initialTab") {
                    type = NavType.StringType
                    defaultValue = FollowListTab.FOLLOWERS.routeArg
                },
            ),
        ) { entry ->
            val targetUserId = entry.arguments?.getString("userId").orEmpty().trim()
            val targetName = entry.arguments?.getString("name").orEmpty()
                .ifBlank { strings.commonDefaultUserName }
            val targetUsername = entry.arguments?.getString("username").orEmpty()
            val initialTab = parseFollowListTab(entry.arguments?.getString("initialTab"))
            FollowListScreen(
                targetUserId = targetUserId,
                profileDisplayName = targetName,
                profileUsername = targetUsername,
                initialTab = initialTab,
                onBack = { navController.popBackStack() },
                onUserClick = { clickedUid, clickedDisplayName ->
                    val cleanClickedUid = clickedUid.trim()
                    if (cleanClickedUid.isNotEmpty()) {
                        val activeUid = (currentUserUid ?: auth.currentUser?.uid)?.trim().orEmpty()
                        val isSelf = activeUid.isNotEmpty() && cleanClickedUid == activeUid
                        if (isSelf) {
                            if (targetUserId == activeUid) {
                                navController.popBackStack()
                            } else {
                                // Push "profile" tanpa popUpTo("home") agar riwayat eksplorasi tetap utuh
                                navController.navigate("profile") {
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            val encodedUid = Uri.encode(cleanClickedUid)
                            val encodedName = Uri.encode(
                                clickedDisplayName.trim().ifEmpty { strings.commonDefaultUserName },
                            )
                            navController.navigate("user_profile?userId=$encodedUid&name=$encodedName") {
                                launchSingleTop = false
                            }
                        }
                    }
                },
            )
        }
        composable(
            route = "post_detail/{postId}",
            arguments = listOf(
                navArgument("postId") { type = NavType.StringType },
            ),
        ) { entry ->
            val decodedPostId = Uri.decode(entry.arguments?.getString("postId").orEmpty())
            PostDetailScreen(
                postId = decodedPostId,
                onBack = { navController.popBackStack() },
                onUserProfileClick = navigateToProfileFromChat,
                onEditPost = navigateToEditPost,
            )
        }
        composable(
            route = "chat_direct?userId={userId}&name={name}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType; defaultValue = "" },
                navArgument("name") { type = NavType.StringType; defaultValue = "Teman" },
            ),
        ) { entry ->
            val targetUserId = entry.arguments?.getString("userId").orEmpty()
            val targetName = entry.arguments?.getString("name").orEmpty().ifBlank { "Teman" }
            val currentUser = remember { currentUserOrNull() }
            val currentUserId = currentUser?.uid ?: "me"
            val currentUserName = remember(currentUser) { currentUser.resolveDisplayName("Anda") }
            val directRoom = remember(currentUserId, currentUserName, targetUserId, targetName) {
                ensureDirectChatRoom(
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    targetUid = targetUserId,
                    targetName = targetName,
                )
            }
            ChatScreen(
                onBack = { navController.popBackStack() },
                initialSelectedRoomId = directRoom.id,
                initialDirectRoom = directRoom,
                exitOnDetailBack = true,
                onOpenVenueFinder = navigateToVenueFinder,
                showBottomBar = false,
                showBackButton = true,
                onUserProfileClick = navigateToProfileFromChat,
            )
        }
    }
    }
}



