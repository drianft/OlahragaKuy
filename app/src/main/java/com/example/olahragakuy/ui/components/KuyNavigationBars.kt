package com.example.olahragakuy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.posts.formatBadgeCount
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.nav
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.KuyBlue
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val UnreadBadgeRed = Color(0xFFEF4444)
private val MutedNavIconColor = Color(0xFF8EA4BD)
private val NavDividerColor = Color.White.copy(alpha = 0.12f)
private val TopBarOpticalEdgeInset = 16.dp
private val TopBarTouchTargetSize = 40.dp
private val TopBarAvatarSize = 30.dp
private val TopBarNotifIconSize = 24.dp
private val TopBarAvatarStartInset =
    TopBarOpticalEdgeInset - (TopBarTouchTargetSize - TopBarAvatarSize) / 2
private val TopBarDefaultNotifEndInset =
    TopBarOpticalEdgeInset - (TopBarTouchTargetSize - TopBarNotifIconSize) / 2

/** Tinggi konten Bottom Navigation Bar (di luar inset `navigationBarsPadding`). */
val KuyBottomNavHeight = 54.dp

/** Tinggi konten Top Bar Home (di luar inset `statusBarsPadding`). */
val KuyHomeTopBarHeight = 54.dp

/** Tingkat transparansi seragam untuk seluruh permukaan *dark frosted* saat melayang di atas feed. */
const val KuyFrostedSurfaceAlpha: Float = 0.85f

/** Garis pembatas *hairline* tipis pada tepi paling luar permukaan *dark frosted*. */
val KuyFrostedHairlineColor: Color = Color.White.copy(alpha = 0.14f)

/**
 * Mengembalikan warna latar *dark frosted* flat seragam (`HomeNavy` solid 100% di puncak scroll
 * bertransisi halus `200ms` ke `HomeNavy.copy(alpha = 0.85f)` saat melayang di atas konten).
 */
@Composable
fun rememberKuyFrostedSurfaceColor(isScrolledOverFeed: Boolean): Color {
    val alpha by animateFloatAsState(
        targetValue = if (isScrolledOverFeed) KuyFrostedSurfaceAlpha else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "kuy_frosted_surface_alpha",
    )
    return HomeNavy.copy(alpha = alpha)
}

/** Tombol kembali gaya 1: ikon panah kiri bersih tanpa pil, area sentuh nyaman 40.dp. */
@Composable
fun KuyBackIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = LocalAppStrings.current.nav.backDesc,
    tint: Color = Color.White,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.45f),
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Header sub-layar standar gaya 1: ikon panah kiri bersih + judul Poppins SemiBold 18.sp + slot aksi kanan. */
@Composable
fun KuySubScreenTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = HomeNavy,
    showDivider: Boolean = false,
    applyStatusBarsPadding: Boolean = true,
    backEnabled: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
            .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KuyBackIconButton(
                onClick = onBackClick,
                enabled = backEnabled,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            actions()
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = HomeBlue.copy(alpha = 0.6f),
            )
        }
    }
}

/** Tombol kembali mengambang bulat gelap semi-transparan khusus di atas peta. */
@Composable
fun KuyFloatingMapBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = LocalAppStrings.current.nav.backDesc,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = HomeNavy.copy(alpha = 0.88f),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        shadowElevation = 4.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = contentDescription,
                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

enum class HomeNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    @param:DrawableRes val iconRes: Int,
) {
    HOME(
        label = "Beranda",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        iconRes = R.drawable.ic_nav_community,
    ),
    SEARCH(
        label = "Cari",
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search,
        iconRes = R.drawable.ic_baseline_search,
    ),
    TRAINING(
        label = "Latihan",
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        iconRes = R.drawable.ic_nav_workout,
    ),
    VENUE(
        label = "Lokasi",
        selectedIcon = Icons.Filled.LocationOn,
        unselectedIcon = Icons.Outlined.LocationOn,
        iconRes = R.drawable.ic_nav_location,
    ),
    CHAT(
        label = "Pesan",
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        iconRes = R.drawable.ic_mingcute_message_3_fill,
    ),
    ;

    companion object {
        /** 5 tab resmi yang dirender pada Bottom Navigation Bar. */
        val primaryTabs: List<HomeNavTab> = listOf(HOME, SEARCH, TRAINING, VENUE, CHAT)

        // Alias backward-compatible sementara hingga seluruh layar selesai diperbarui di Kloter 6–9.
        val KOMUNITAS: HomeNavTab = HOME
        val LOKASI: HomeNavTab = VENUE
        val LATIHAN: HomeNavTab = TRAINING
        val PROFIL: HomeNavTab? = null
    }
}

/** Label tab terlokalisasi (`ID` ↔ `EN`) tanpa mengubah properti kanonis [HomeNavTab.label]. */
fun HomeNavTab.localizedLabel(strings: AppStrings): String = when (this) {
    HomeNavTab.HOME -> strings.nav.tabHome
    HomeNavTab.SEARCH -> strings.nav.tabSearch
    HomeNavTab.TRAINING -> strings.nav.tabTraining
    HomeNavTab.VENUE -> strings.nav.tabVenue
    HomeNavTab.CHAT -> strings.nav.tabChat
}

@Composable
fun KuyHomeTopBar(
    modifier: Modifier = Modifier,
    userAvatarUrl: String? = null,
    userDisplayName: String = "",
    streakCount: Int = 0,
    unreadNotificationCount: Int = 0,
    isScrolledOverFeed: Boolean = false,
    showStreak: Boolean = true,
    showBottomDivider: Boolean = true,
    applyStatusBarsPadding: Boolean = true,
    expandCenterContent: Boolean = false,
    centerContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    onProfileClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onSearchClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onChatClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") unreadChatCount: Int = 0,
) {
    val safeStreakCount = streakCount.coerceAtLeast(0)
    val streakActive = safeStreakCount >= 1
    val notifBadgeText = formatBadgeCount(unreadNotificationCount)
    val trailingEndInset = if (trailingContent == null) {
        TopBarDefaultNotifEndInset
    } else {
        TopBarOpticalEdgeInset
    }
    val topBarContainerColor = rememberKuyFrostedSurfaceColor(isScrolledOverFeed)
    val frostedProgress by animateFloatAsState(
        targetValue = if (isScrolledOverFeed) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "kuyHomeTopBarDividerProgress",
    )
    val bottomDividerColor = lerp(
        start = HomeBlue.copy(alpha = 0.7f),
        stop = KuyFrostedHairlineColor,
        fraction = frostedProgress,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(topBarContainerColor)
            .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier),
    ) {
        if (expandCenterContent) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KuyHomeTopBarHeight)
                    .padding(start = TopBarAvatarStartInset, end = trailingEndInset),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KuyTopBarProfileAvatarButton(
                    userDisplayName = userDisplayName,
                    userAvatarUrl = userAvatarUrl,
                    onProfileClick = onProfileClick,
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (centerContent != null) {
                        centerContent()
                    } else {
                        KuyTopBarDefaultLogo()
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (trailingContent != null) {
                        trailingContent()
                    } else {
                        KuyTopBarDefaultTrailing(
                            showStreak = showStreak,
                            safeStreakCount = safeStreakCount,
                            streakActive = streakActive,
                            notifBadgeText = notifBadgeText,
                            onStreakClick = onStreakClick,
                            onNotificationClick = onNotificationClick,
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KuyHomeTopBarHeight),
            ) {
                // Kiri: inset 11.dp agar tepi optik Avatar (30.dp di dalam 40.dp) presisi 16.dp.
                KuyTopBarProfileAvatarButton(
                    userDisplayName = userDisplayName,
                    userAvatarUrl = userAvatarUrl,
                    onProfileClick = onProfileClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = TopBarAvatarStartInset),
                )

                // Tengah absolut layar tanpa tergeser oleh selisih inset kiri dan kanan.
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center,
                ) {
                    if (centerContent != null) {
                        centerContent()
                    } else {
                        KuyTopBarDefaultLogo()
                    }
                }

                // Kanan: 8.dp untuk ikon default (optik 16.dp) atau 16.dp untuk custom trailing.
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = trailingEndInset),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (trailingContent != null) {
                        trailingContent()
                    } else {
                        KuyTopBarDefaultTrailing(
                            showStreak = showStreak,
                            safeStreakCount = safeStreakCount,
                            streakActive = streakActive,
                            notifBadgeText = notifBadgeText,
                            onStreakClick = onStreakClick,
                            onNotificationClick = onNotificationClick,
                        )
                    }
                }
            }
        }
        if (showBottomDivider) {
            HorizontalDivider(thickness = 0.8.dp, color = bottomDividerColor)
        }
    }
}

@Composable
private fun KuyTopBarProfileAvatarButton(
    userDisplayName: String,
    userAvatarUrl: String?,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier
            .size(TopBarTouchTargetSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onProfileClick)
            .semantics { contentDescription = strings.nav.profileDesc },
        contentAlignment = Alignment.Center,
    ) {
        KuyUserAvatar(
            name = userDisplayName.trim().ifEmpty { strings.commonDefaultUserName.take(1) },
            size = TopBarAvatarSize,
            fontSize = 13.sp,
            photoUrl = userAvatarUrl,
        )
    }
}

@Composable
private fun KuyTopBarDefaultLogo(
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Image(
        painter = painterResource(R.drawable.logo_olahragakuy_1),
        contentDescription = strings.nav.brandLogoDesc,
        modifier = modifier.height(32.dp),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun KuyTopBarDefaultTrailing(
    showStreak: Boolean,
    safeStreakCount: Int,
    streakActive: Boolean,
    notifBadgeText: String?,
    onStreakClick: () -> Unit,
    onNotificationClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    if (showStreak) {
        Surface(
            onClick = onStreakClick,
            shape = RoundedCornerShape(999.dp),
            color = if (streakActive) HomeBlue.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.06f),
            border = BorderStroke(
                width = 0.8.dp,
                color = if (streakActive) HomeOrange.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f),
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = strings.nav.streakDaysDesc(safeStreakCount),
                    tint = if (streakActive) HomeOrange else MutedNavIconColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = safeStreakCount.toString(),
                    color = if (streakActive) Color.White else MutedNavIconColor,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }

    Box(
        modifier = Modifier.size(TopBarTouchTargetSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onNotificationClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = if (notifBadgeText != null) {
                    strings.nav.withUnreadBadge(strings.nav.notificationsDesc, notifBadgeText)
                } else {
                    strings.nav.notificationsDesc
                },
                tint = Color.White,
                modifier = Modifier.size(TopBarNotifIconSize),
            )
        }
        if (notifBadgeText != null) {
            UnreadCountBadge(
                text = notifBadgeText,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 2.dp),
            )
        }
    }
}

@Composable
fun KuyBottomNavBar(
    selectedTab: HomeNavTab?,
    onSelectTab: (HomeNavTab) -> Unit,
    modifier: Modifier = Modifier,
    unreadChatCount: Int = 0,
    isScrolledOverFeed: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val chatBadgeText = formatBadgeCount(unreadChatCount)
    val bottomBarContainerColor = rememberKuyFrostedSurfaceColor(isScrolledOverFeed)
    val frostedProgress by animateFloatAsState(
        targetValue = if (isScrolledOverFeed) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "kuyBottomNavBarDividerProgress",
    )
    val topDividerColor = lerp(
        start = NavDividerColor,
        stop = KuyFrostedHairlineColor,
        fraction = frostedProgress,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bottomBarContainerColor),
    ) {
        HorizontalDivider(thickness = 0.8.dp, color = topDividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(KuyBottomNavHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeNavTab.primaryTabs.forEach { tab ->
                val selected = tab == selectedTab
                val iconTint = if (selected) Color.White else MutedNavIconColor
                val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                val iconSize = if (tab == HomeNavTab.SEARCH && selected) 26.dp else 24.dp
                val localizedTabLabel = tab.localizedLabel(strings)
                val description = if (tab == HomeNavTab.CHAT && chatBadgeText != null) {
                    strings.nav.withUnreadBadge(localizedTabLabel, chatBadgeText)
                } else {
                    localizedTabLabel
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(role = Role.Tab) { onSelectTab(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = description,
                            tint = iconTint,
                            modifier = Modifier.size(iconSize),
                        )
                        if (tab == HomeNavTab.CHAT && chatBadgeText != null) {
                            UnreadCountBadge(
                                text = chatBadgeText,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 1.dp, end = 0.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Overload backward-compatible sementara untuk layar yang masih memanggil parameter `onTabSelected`. */
@Composable
fun KuyBottomNavBar(
    onTabSelected: (HomeNavTab) -> Unit,
    modifier: Modifier = Modifier,
    selectedTab: HomeNavTab? = HomeNavTab.HOME,
    unreadChatCount: Int = 0,
    isScrolledOverFeed: Boolean = false,
) {
    KuyBottomNavBar(
        selectedTab = selectedTab,
        onSelectTab = onTabSelected,
        modifier = modifier,
        unreadChatCount = unreadChatCount,
        isScrolledOverFeed = isScrolledOverFeed,
    )
}

@Composable
private fun UnreadCountBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(HomeNavy)
            .padding(1.5.dp)
            .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(UnreadBadgeRed)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
fun HomeLogoButton(
    label: String,
    @DrawableRes iconRes: Int? = null,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val badgeText = formatBadgeCount(badgeCount)
    if (iconRes != null) {
        Box(
            modifier = Modifier.size(width = 44.dp, height = 44.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = if (badgeText != null) {
                        strings.nav.withUnreadBadge(label, badgeText)
                    } else {
                        label
                    },
                    tint = KuyBlue,
                    modifier = Modifier.size(30.dp),
                )
            }
            if (badgeText != null) {
                UnreadCountBadge(
                    text = badgeText,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 1.dp),
                )
            }
        }
    } else {
        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(2.dp),
            modifier = Modifier.width(48.dp).heightIn(min = 48.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (strings.language == AppLanguage.EN) "Logo" else "Isi logo",
                    color = Color(0xFF5094D5),
                    fontSize = 9.sp,
                )
                Text(label, color = Color(0xFF5094D5), fontSize = 9.sp)
            }
        }
    }
}

@Preview(name = "Top Bar Streak Aktif + Badge (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarActivePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        KuyHomeTopBar(
            userDisplayName = "Budi Siregar",
            streakCount = 5,
            unreadNotificationCount = 3,
        )
    }
}

@Preview(name = "Top Bar Streak Active + Badge (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarActiveEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        KuyHomeTopBar(
            userDisplayName = "Alex Runner",
            streakCount = 5,
            unreadNotificationCount = 3,
        )
    }
}

@Preview(name = "Top Bar Streak 0", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarZeroStreakPreview() {
    OlahragaKuyTheme {
        KuyHomeTopBar(
            userDisplayName = "Siti",
            streakCount = 0,
            unreadNotificationCount = 0,
        )
    }
}

@Preview(name = "Top Bar Training (Tanpa Streak)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarWithoutStreakPreview() {
    OlahragaKuyTheme {
        KuyHomeTopBar(
            userDisplayName = "Budi Siregar",
            unreadNotificationCount = 4,
            showStreak = false,
        )
    }
}

@Preview(name = "Top Bar Search (Pill Tengah)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarSearchPreview() {
    OlahragaKuyTheme {
        KuyHomeTopBar(
            userDisplayName = "Budi Siregar",
            unreadNotificationCount = 2,
            showStreak = false,
            showBottomDivider = false,
            expandCenterContent = true,
            centerContent = {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = HomeBlue.copy(alpha = 0.42f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MutedNavIconColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Cari postingan, topik, @akun",
                            color = MutedNavIconColor,
                            fontFamily = Poppins,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
        )
    }
}

@Preview(name = "Top Bar Pesan (Dropdown Kanan)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyHomeTopBarChatPreview() {
    OlahragaKuyTheme {
        KuyHomeTopBar(
            userDisplayName = "Budi Siregar",
            centerContent = {
                Text(
                    text = "Pesan",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            },
            trailingContent = {
                Surface(
                    onClick = {},
                    shape = RoundedCornerShape(999.dp),
                    color = HomeBlue.copy(alpha = 0.45f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Semua",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Filter kategori pesan",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
        )
    }
}

@Preview(name = "Bottom Nav 5 Tab + Badge Chat (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyBottomNavBarPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        KuyBottomNavBar(
            selectedTab = HomeNavTab.HOME,
            onSelectTab = {},
            unreadChatCount = 12,
        )
    }
}

@Preview(name = "Bottom Nav 5 Tabs + Chat Badge (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyBottomNavBarEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        KuyBottomNavBar(
            selectedTab = HomeNavTab.HOME,
            onSelectTab = {},
            unreadChatCount = 12,
        )
    }
}

@Preview(name = "Sub Screen Top Bar (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuySubScreenTopBarEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val strings = LocalAppStrings.current
        KuySubScreenTopBar(
            title = "Account Settings",
            onBackClick = {},
            showDivider = true,
            applyStatusBarsPadding = false,
            actions = {
                TextButton(onClick = {}) {
                    Text(
                        text = strings.common.save,
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            },
        )
    }
}

@Preview(name = "Top Bar Frosted Glass (Scroll)", showBackground = true, backgroundColor = 0xFF203F60)
@Composable
private fun KuyHomeTopBarFrostedPreview() {
    OlahragaKuyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF28507A), Color(0xFF3E6C99), Color(0xFF1A3757)),
                    ),
                ),
        ) {
            KuyHomeTopBar(
                userDisplayName = "Budi Siregar",
                streakCount = 5,
                unreadNotificationCount = 2,
                isScrolledOverFeed = true,
            )
        }
    }
}

@Preview(name = "Sub Screen Top Bar Gaya 1", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuySubScreenTopBarPreview() {
    OlahragaKuyTheme {
        KuySubScreenTopBar(
            title = "Pengaturan Akun",
            onBackClick = {},
            showDivider = true,
            applyStatusBarsPadding = false,
            actions = {
                TextButton(onClick = {}) {
                    Text(
                        text = "Simpan",
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            },
        )
    }
}

@Preview(name = "Floating Map Back Button", showBackground = true, backgroundColor = 0xFF3B6B4C)
@Composable
private fun KuyFloatingMapBackButtonPreview() {
    OlahragaKuyTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            KuyFloatingMapBackButton(onClick = {})
        }
    }
}

@Preview(name = "Bottom Nav Profil (Tanpa Tab Aktif)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun KuyBottomNavBarUnselectedPreview() {
    OlahragaKuyTheme {
        KuyBottomNavBar(
            selectedTab = null,
            onSelectTab = {},
            unreadChatCount = 120,
        )
    }
}

@Preview(
    name = "Bottom Nav Solid vs Frosted",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
)
@Composable
private fun KuyBottomNavBarSolidVsFrostedPreview() {
    OlahragaKuyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeNavy)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Solid (Puncak Scroll / Tab Lain)",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .background(HomeNavy),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(HomeOrange),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Lari pagi 5K bareng komunitas",
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Konten feed tertutup penuh oleh BottomBar solid 100%",
                                color = Color(0xFF93C5FD),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    KuyBottomNavBar(
                        selectedTab = HomeNavTab.HOME,
                        onSelectTab = {},
                        unreadChatCount = 4,
                        isScrolledOverFeed = false,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dark Frosted Translucent (Scroll di Atas Feed)",
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF1D4ED8),
                                    Color(0xFFEA580C),
                                    Color(0xFF0EA5E9),
                                ),
                            ),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.90f)),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Sesi basket sore GOR Cikal",
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Konten feed tampak samar di balik BottomBar frosted",
                                color = Color.White.copy(alpha = 0.92f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    KuyBottomNavBar(
                        selectedTab = HomeNavTab.HOME,
                        onSelectTab = {},
                        unreadChatCount = 4,
                        isScrolledOverFeed = true,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}
