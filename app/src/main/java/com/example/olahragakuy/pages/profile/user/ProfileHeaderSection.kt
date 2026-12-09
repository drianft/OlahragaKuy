package com.example.olahragakuy.pages.profile.user

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.olahragakuy.pages.business.BusinessVenueSummary
import com.example.olahragakuy.pages.business.BusinessVenueSummaryCard
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private val AdminBadgeRed = Color(0xFFEF4444)
private val ProfileHandleMutedColor = Color(0xFF9EB3C8)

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
) {
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val resolvedDisplayName = normalizeDisplayName(displayName)
        .ifEmpty { normalizeDisplayName(username).ifEmpty { profileStrings.defaultUserName } }
    val resolvedHandle = formatUsernameHandle(
        rawUsername = username,
        fallbackDisplayName = resolvedDisplayName,
    )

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
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showBackButton) {
                Spacer(Modifier.height(12.dp))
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
                Spacer(Modifier.height(16.dp))
            }

            ProfileAvatar(size = 140.dp, photoUrl = photoUrl)
            Spacer(Modifier.height(10.dp))
            Text(
                text = resolvedHandle,
                color = ProfileHandleMutedColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (isBusinessAccount) {
                Spacer(Modifier.height(8.dp))
                BusinessAccountBadge(businessName = businessName)
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StatItem(postsCount.toString(), profileStrings.statPostsLabel)
                StatItem(followers.toString(), profileStrings.statFollowersLabel)
                StatItem(following.toString(), profileStrings.statFollowingLabel)
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val primaryShape = RoundedCornerShape(18.dp)
                Button(
                    onClick = onEditProfile,
                    enabled = primaryActionEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .then(
                            if (primaryActionSelected) {
                                Modifier.border(2.dp, OrangeBright, primaryShape)
                            } else {
                                Modifier
                            },
                        ),
                    shape = primaryShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (primaryActionSelected) BlueTab else OrangeDark,
                        disabledContainerColor = OrangeDark.copy(alpha = 0.6f),
                    ),
                ) {
                    Text(
                        text = primaryActionLabel,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = onShareProfile,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(2.dp, OrangeBright, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GrayLight),
                ) {
                    Text(
                        text = secondaryActionLabel,
                        color = OrangeBright,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            if (bio.isNotBlank()) {
                Text(
                    text = bio,
                    color = TextWhite,
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
            }

            if (isBusinessAccount) {
                BusinessVenueSummaryCard(
                    summary = businessSummary ?: BusinessVenueSummary(),
                    isLoading = isLoadingBusinessSummary,
                    onOpenVenueSettings = { onOpenVenueSettings?.invoke() },
                )
                Spacer(Modifier.height(16.dp))
            }

            // Tab Bar (Feed | Grid | Ditandai)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ProfileTab(
                    icon = Icons.Default.Image,
                    contentDescription = ProfileContentTab.FEED.localizedLabel(strings),
                    selected = selectedTab == ProfileContentTab.FEED,
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(ProfileContentTab.FEED) },
                )
                ProfileTab(
                    icon = Icons.Default.GridView,
                    contentDescription = ProfileContentTab.GRID.localizedLabel(strings),
                    selected = selectedTab == ProfileContentTab.GRID,
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(ProfileContentTab.GRID) },
                )
                ProfileTab(
                    icon = Icons.Default.PersonPin,
                    contentDescription = ProfileContentTab.TAGGED.localizedLabel(strings),
                    selected = selectedTab == ProfileContentTab.TAGGED,
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(ProfileContentTab.TAGGED) },
                )
            }
            Spacer(Modifier.height(18.dp))
        }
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
            .padding(top = 12.dp),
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
                modifier = Modifier.size(28.dp),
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
                .size(32.dp)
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
                .size(36.dp)
                .clickable(onClick = onMenu),
        )
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = OrangeBright,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 44.sp,
        )
        Text(
            text = label,
            color = TextWhite,
            fontFamily = Poppins,
            fontSize = 15.sp,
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
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (selected) BlueTab else GrayLight)
            .then(if (selected) Modifier.border(2.dp, GrayLight, shape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) GrayLight else BlueTab,
            modifier = Modifier.size(26.dp),
        )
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
            selectedTab = ProfileContentTab.FEED,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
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
            selectedTab = ProfileContentTab.FEED,
            onTabSelected = {},
            onBack = {},
            onMenu = {},
            onEditProfile = {},
            onShareProfile = {},
            showBackButton = false,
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
            selectedTab = ProfileContentTab.FEED,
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
            selectedTab = ProfileContentTab.FEED,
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
