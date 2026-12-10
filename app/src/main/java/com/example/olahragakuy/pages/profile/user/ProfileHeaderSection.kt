package com.example.olahragakuy.pages.profile.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.business.BusinessAccountBadge
import com.example.olahragakuy.pages.business.BusinessDashboardStrip
import com.example.olahragakuy.pages.business.BusinessVenueSummary
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private val AdminBadgeRed = Color(0xFFEF4444)
private val ProfileHandleMutedColor = Color(0xFF8FA6C0)
private val ProfileActionDarkBg = Color(0xFF162C46)
private val ProfileActionBorderColor = Color.White.copy(alpha = 0.14f)
private val ProfileHairlineColor = Color.White.copy(alpha = 0.10f)
private val ProfileStatLabelColor = Color.White.copy(alpha = 0.72f)
private val ProfileTabInactiveTint = Color.White.copy(alpha = 0.48f)

@Composable
internal fun ProfileHeaderSection(
    username: String,
    postsCount: Int,
    followers: Int,
    following: Int,
    bio: String,
    selectedTab: ProfileContentTab,
    onTabSelected: (ProfileContentTab) -> Unit,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    onEditProfile: () -> Unit,
    onShareProfile: () -> Unit,
    modifier: Modifier = Modifier,
    displayName: String = username,
    photoUrl: String? = null,
    showBackButton: Boolean = false,
    showMenu: Boolean = true,
    showAdminDashboard: Boolean = false,
    onAdminDashboardClick: () -> Unit = {},
    showAdminBusinessNameButton: Boolean = false,
    pendingBusinessNameRequestCount: Int = 0,
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
    primaryActionLabel: String = LocalAppStrings.current.profile.editProfileButton,
    secondaryActionLabel: String = LocalAppStrings.current.profile.shareProfileButton,
    primaryActionSelected: Boolean = false,
    primaryActionEnabled: Boolean = true,
    isBusinessAccount: Boolean = false,
    businessName: String = "",
    businessSummary: BusinessVenueSummary? = null,
    isLoadingBusinessSummary: Boolean = false,
    onOpenVenueSettings: (() -> Unit)? = null,
    applyTopBarStatusBarsPadding: Boolean = false,
    onFollowersClick: (() -> Unit)? = null,
    onFollowingClick: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val resolvedDisplayName = normalizeDisplayName(displayName)
        .ifEmpty { normalizeDisplayName(username).ifEmpty { profileStrings.defaultUserName } }
    val resolvedHandle = formatUsernameHandle(
        rawUsername = username,
        fallbackDisplayName = resolvedDisplayName,
    )
    val isPrimaryFollowCta = !primaryActionSelected && primaryActionLabel == profileStrings.followButton
    val actionButtonShape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HomeNavy),
    ) {
        if (showBackButton) {
            KuySubScreenTopBar(
                title = resolvedDisplayName,
                onBackClick = onBack,
                containerColor = Color.Transparent,
                showDivider = false,
                applyStatusBarsPadding = applyTopBarStatusBarsPadding,
                actions = {
                    ProfileTopBarActions(
                        onMenu = onMenu,
                        showMenu = showMenu,
                        showAdminDashboard = showAdminDashboard,
                        onAdminDashboardClick = onAdminDashboardClick,
                        showAdminBusinessNameButton = showAdminBusinessNameButton,
                        pendingBusinessNameRequestCount = pendingBusinessNameRequestCount,
                        onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
                    )
                },
            )
        } else {
            TopBar(
                title = resolvedDisplayName,
                onMenu = onMenu,
                showMenu = showMenu,
                showAdminDashboard = showAdminDashboard,
                onAdminDashboardClick = onAdminDashboardClick,
                showAdminBusinessNameButton = showAdminBusinessNameButton,
                pendingBusinessNameRequestCount = pendingBusinessNameRequestCount,
                onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Spacer(Modifier.height(if (showBackButton) 6.dp else 10.dp))

            // 1. Baris Atas Header ala Instagram: Avatar 80.dp kiri + 3 statistik putih bold kanan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    KuyUserAvatar(
                        name = resolvedDisplayName,
                        size = 76.dp,
                        fontSize = 28.sp,
                        photoUrl = photoUrl?.takeIf { it.isNotBlank() },
                    )
                }

                Spacer(Modifier.width(16.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatItem(
                        value = postsCount.toString(),
                        label = profileStrings.statPostsLabel,
                        modifier = Modifier.weight(1f),
                    )
                    StatItem(
                        value = followers.toString(),
                        label = profileStrings.statFollowersLabel,
                        onClick = onFollowersClick,
                        modifier = Modifier.weight(1f),
                    )
                    StatItem(
                        value = following.toString(),
                        label = profileStrings.statFollowingLabel,
                        onClick = onFollowingClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2. Identitas & Bio rata kiri
            Text(
                text = resolvedDisplayName,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = resolvedHandle,
                color = ProfileHandleMutedColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (isBusinessAccount) {
                Spacer(Modifier.height(6.dp))
                BusinessAccountBadge()
                val cleanBusinessName = businessName.trim()
                if (cleanBusinessName.isNotEmpty() &&
                    !cleanBusinessName.equals(resolvedDisplayName, ignoreCase = true)
                ) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = cleanBusinessName,
                        color = TextWhite.copy(alpha = 0.80f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (bio.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bio,
                    color = TextWhite.copy(alpha = 0.92f),
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Start,
                )
            }

            // 3. Strip Akun Bisnis kompak (khusus akun bisnis)
            if (isBusinessAccount) {
                Spacer(Modifier.height(10.dp))
                BusinessDashboardStrip(
                    summary = businessSummary ?: BusinessVenueSummary(),
                    isLoading = isLoadingBusinessSummary,
                    onOpenVenueSettings = { onOpenVenueSettings?.invoke() },
                )
            }

            Spacer(Modifier.height(12.dp))

            // 4. 2 Tombol Aksi Ramping ala IG (RoundedCornerShape 8.dp, tinggi 38.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onEditProfile,
                    enabled = primaryActionEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = actionButtonShape,
                    border = if (isPrimaryFollowCta) null else BorderStroke(1.dp, ProfileActionBorderColor),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPrimaryFollowCta) HomeOrange else ProfileActionDarkBg,
                        contentColor = Color.White,
                        disabledContainerColor = if (isPrimaryFollowCta) {
                            HomeOrange.copy(alpha = 0.45f)
                        } else {
                            ProfileActionDarkBg.copy(alpha = 0.55f)
                        },
                        disabledContentColor = Color.White.copy(alpha = 0.6f),
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = primaryActionLabel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = onShareProfile,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = actionButtonShape,
                    border = BorderStroke(1.dp, ProfileActionBorderColor),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileActionDarkBg,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = secondaryActionLabel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        // 5. 3 Tab Ikon Penuh ala IG (Urutan: Foto | Feed | Tag) dengan garis indikator aktif
        HorizontalDivider(thickness = 0.5.dp, color = ProfileHairlineColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            ProfileTab(
                icon = Icons.Outlined.GridOn,
                contentDescription = ProfileContentTab.GRID.localizedLabel(strings),
                selected = selectedTab == ProfileContentTab.GRID,
                modifier = Modifier.weight(1f),
                onClick = { onTabSelected(ProfileContentTab.GRID) },
            )
            ProfileTab(
                icon = Icons.AutoMirrored.Outlined.ViewList,
                contentDescription = ProfileContentTab.FEED.localizedLabel(strings),
                selected = selectedTab == ProfileContentTab.FEED,
                modifier = Modifier.weight(1f),
                onClick = { onTabSelected(ProfileContentTab.FEED) },
            )
            ProfileTab(
                icon = Icons.Outlined.AccountBox,
                contentDescription = ProfileContentTab.TAGGED.localizedLabel(strings),
                selected = selectedTab == ProfileContentTab.TAGGED,
                modifier = Modifier.weight(1f),
                onClick = { onTabSelected(ProfileContentTab.TAGGED) },
            )
        }
        HorizontalDivider(thickness = 0.5.dp, color = ProfileHairlineColor)
    }
}

@Composable
private fun TopBar(
    title: String,
    onMenu: () -> Unit,
    showMenu: Boolean = true,
    showAdminDashboard: Boolean = false,
    onAdminDashboardClick: () -> Unit = {},
    showAdminBusinessNameButton: Boolean = false,
    pendingBusinessNameRequestCount: Int = 0,
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        ProfileTopBarActions(
            onMenu = onMenu,
            showMenu = showMenu,
            showAdminDashboard = showAdminDashboard,
            onAdminDashboardClick = onAdminDashboardClick,
            showAdminBusinessNameButton = showAdminBusinessNameButton,
            pendingBusinessNameRequestCount = pendingBusinessNameRequestCount,
            onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
        )
    }
}

@Composable
private fun ProfileTopBarActions(
    onMenu: () -> Unit,
    showMenu: Boolean = true,
    showAdminDashboard: Boolean = false,
    onAdminDashboardClick: () -> Unit = {},
    showAdminBusinessNameButton: Boolean = false,
    pendingBusinessNameRequestCount: Int = 0,
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
) {
    val profileStrings = LocalAppStrings.current.profile
    if (showAdminBusinessNameButton && onOpenAdminBusinessNameRequests != null) {
        Box(
            modifier = Modifier
                .clickable(onClick = onOpenAdminBusinessNameRequests)
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = profileStrings.adminBusinessNameRequestsDesc,
                tint = TextWhite,
                modifier = Modifier.size(26.dp),
            )
            if (pendingBusinessNameRequestCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-5).dp)
                        .defaultMinSize(minWidth = 17.dp, minHeight = 17.dp)
                        .clip(CircleShape)
                        .background(AdminBadgeRed)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (pendingBusinessNameRequestCount > 99) {
                            "99+"
                        } else {
                            pendingBusinessNameRequestCount.toString()
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (showAdminDashboard || showMenu) {
            Spacer(Modifier.width(12.dp))
        }
    }
    if (showAdminDashboard) {
        Icon(
            painter = painterResource(id = R.drawable.ic_admin_dashboard_report),
            contentDescription = profileStrings.adminDashboardDesc,
            tint = TextWhite,
            modifier = Modifier
                .size(28.dp)
                .clickable(onClick = onAdminDashboardClick),
        )
        if (showMenu) {
            Spacer(Modifier.width(14.dp))
        }
    }
    if (showMenu) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = profileStrings.menuDesc,
            tint = TextWhite,
            modifier = Modifier
                .size(30.dp)
                .clickable(onClick = onMenu),
        )
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            maxLines = 1,
        )
        Text(
            text = label,
            color = ProfileStatLabelColor,
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileTab(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) Color.White else ProfileTabInactiveTint,
            modifier = Modifier.size(24.dp),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White),
            )
        }
    }
}

@Preview(name = "Header Profil Sendiri (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderOwnPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileHeaderSection(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            postsCount = 8,
            followers = 42,
            following = 19,
            bio = "Pelan-pelan yang penting konsisten!",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            onFollowersClick = {},
            onFollowingClick = {},
        )
    }
}

@Preview(name = "Own Profile Header (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderOwnEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileHeaderSection(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            postsCount = 8,
            followers = 42,
            following = 19,
            bio = "Slow and steady, consistency is key!",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            onFollowersClick = {},
            onFollowingClick = {},
        )
    }
}

@Preview(name = "Header Profil Orang Lain (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderOtherUserPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val profileStrings = LocalAppStrings.current.profile
        ProfileHeaderSection(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            postsCount = 15,
            followers = 128,
            following = 64,
            bio = "Jogging pagi tiap akhir pekan.",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = true,
            showMenu = false,
            primaryActionLabel = profileStrings.followButton,
            secondaryActionLabel = profileStrings.messageButton,
        )
    }
}

@Preview(name = "Other User Profile Header (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderOtherUserEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val profileStrings = LocalAppStrings.current.profile
        ProfileHeaderSection(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            postsCount = 15,
            followers = 128,
            following = 64,
            bio = "Morning jogging every weekend.",
            selectedTab = ProfileContentTab.FEED,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = true,
            showMenu = false,
            primaryActionLabel = profileStrings.followButton,
            secondaryActionLabel = profileStrings.messageButton,
        )
    }
}

@Preview(name = "Header Admin TopBar + Badge (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderAdminTopBarPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileHeaderSection(
            username = "admin.olahragakuy",
            displayName = "Admin OlahragaKuy",
            postsCount = 12,
            followers = 250,
            following = 14,
            bio = "Pengelola komunitas OlahragaKuy",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            showAdminDashboard = true,
            onAdminDashboardClick = {},
            showAdminBusinessNameButton = true,
            pendingBusinessNameRequestCount = 3,
            onOpenAdminBusinessNameRequests = {},
        )
    }
}

@Preview(name = "Admin Profile Header + Badge (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderAdminTopBarEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileHeaderSection(
            username = "admin.olahragakuy",
            displayName = "Admin OlahragaKuy",
            postsCount = 12,
            followers = 250,
            following = 14,
            bio = "OlahragaKuy community manager",
            selectedTab = ProfileContentTab.TAGGED,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            showAdminDashboard = true,
            onAdminDashboardClick = {},
            showAdminBusinessNameButton = true,
            pendingBusinessNameRequestCount = 3,
            onOpenAdminBusinessNameRequests = {},
        )
    }
}

@Preview(name = "Header Profil Bisnis (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderBusinessPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileHeaderSection(
            username = "bolakuy.arena",
            displayName = "BolaKuy Sport Club",
            postsCount = 24,
            followers = 510,
            following = 32,
            bio = "Lapangan futsal & badminton ramah pemula.",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            isBusinessAccount = true,
            businessName = "BolaKuy Sport Club",
            businessSummary = BusinessVenueSummary(activeCount = 2, pendingCount = 1),
            onOpenVenueSettings = {},
        )
    }
}

@Preview(name = "Business Profile Header (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun ProfileHeaderBusinessEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileHeaderSection(
            username = "bolakuy.arena",
            displayName = "BolaKuy Sport Club",
            postsCount = 24,
            followers = 510,
            following = 32,
            bio = "Beginner-friendly futsal & badminton courts.",
            selectedTab = ProfileContentTab.GRID,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
            isBusinessAccount = true,
            businessName = "BolaKuy Sport Club",
            businessSummary = BusinessVenueSummary(activeCount = 2, pendingCount = 1),
            onOpenVenueSettings = {},
        )
    }
}
