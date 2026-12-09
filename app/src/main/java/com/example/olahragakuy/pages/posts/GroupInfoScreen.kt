package com.example.olahragakuy.pages.posts

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.chat
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private const val GROUP_INFO_VISIBLE_MEMBER_LIMIT = 7

private val GroupInfoSurfaceBg = Color(0xFF13263B)
private val GroupInfoBorderColor = Color.White.copy(alpha = 0.12f)
private val GroupInfoMutedText = Color(0xFF8FA6C0)
private val GroupInfoCancelColor = Color(0xFFCBD5E1)
private val GroupInfoHairline = Color.White.copy(alpha = 0.08f)
private val GroupInfoExitRed = Color(0xFFF87171)
private val GroupInfoDeleteRed = Color(0xFFEF4444)
private val GroupInfoErrorBannerBg = Color(0xFF3A1A22)
private val GroupInfoAvatarBg = Color(0xFFE05A47)
private val GroupCreatorBadgeAccent = Color(0xFFFF9F43)
private val GroupAdminBadgeAccent = Color(0xFF38BDF8)
private val GroupMemberAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

/** Model UI terhidrasi untuk setiap baris anggota pada layar Info Komunitas. */
data class CommunityMemberUiModel(
    val uid: String,
    val displayName: String,
    val username: String = "",
    val photoUrl: String = "",
    val isAdmin: Boolean = false,
    val isCurrentUser: Boolean = false,
    val role: CommunityMemberRole = CommunityMemberRole.MEMBER,
)

/**
 * Menyusun daftar anggota komunitas untuk ditampilkan di Info Komunitas:
 * - Menentukan peran 3 tingkat (`CREATOR` > `ADMIN` > `MEMBER`) melalui [resolveCommunityMemberRole].
 * - Menghidrasi `displayName`, `username`, dan `photoUrl` dari [liveProfiles] dengan fallback
 *   [participantNames].
 * - Mengurutkan deterministik melalui [sortCommunityMemberIdsForDisplay]:
 *   akun aktif paling atas → `CREATOR` → `ADMIN` → `MEMBER`.
 */
fun buildCommunityMemberRows(
    participantIds: List<String>,
    participantNames: List<String>,
    adminIds: List<String>,
    createdBy: String,
    currentUserId: String,
    liveProfiles: Map<String, LiveAuthorProfile>,
    ownerId: String = "",
): List<CommunityMemberUiModel> {
    val cleanCurrentUid = currentUserId.trim()
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return emptyList()

    val sortedUids = sortCommunityMemberIdsForDisplay(
        participantIds = cleanParticipants,
        currentUserId = cleanCurrentUid,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
    val cleanIndexByUid = cleanParticipants.withIndex().associate { (idx, uid) -> uid to idx }
    val hasExactPositionalNames = participantNames.size == participantIds.size

    return sortedUids.map { uid ->
        val fallbackRawName = if (hasExactPositionalNames) {
            val rawIndex = participantIds.indexOfFirst { it.trim() == uid }
            participantNames.getOrNull(rawIndex)
        } else {
            cleanIndexByUid[uid]?.let { participantNames.getOrNull(it) }
        }
            ?.trim()
            ?.takeIf { it.isNotEmpty() && !it.equals("Anda", ignoreCase = true) }

        val live = liveProfiles[uid]
        val resolvedName = live?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: fallbackRawName
            ?: "Pengguna"
        val resolvedUsername = live?.username?.trim().orEmpty()
        val resolvedPhotoUrl = live?.photoUrl?.trim().orEmpty()
        val role = resolveCommunityMemberRole(
            userId = uid,
            participantIds = cleanParticipants,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )

        CommunityMemberUiModel(
            uid = uid,
            displayName = resolvedName,
            username = resolvedUsername,
            photoUrl = resolvedPhotoUrl,
            isAdmin = role == CommunityMemberRole.CREATOR || role == CommunityMemberRole.ADMIN,
            isCurrentUser = uid == cleanCurrentUid,
            role = role,
        )
    }
}

/**
 * Halaman **Info Komunitas** bergaya modern di atas tema gelap OlahragaKuy dengan hierarki 3 tingkat:
 * - Header foto komunitas (Creator/Admin) & ganti nama (Creator/Admin).
 * - Ringkasan 7 anggota pertama + `"Lihat semua (N anggota)"` (`AllCommunityMembersOverlay`),
 *   badge pembeda `Creator` vs `Admin`, klik profil anggota, serta `Kelola Admin >` khusus Creator.
 * - Tambah anggota dengan toggle `"Bagikan riwayat chat sebelumnya"` (default OFF).
 * - Aksi keluar (dengan pemilih penerus Creator jika Creator keluar) & hapus permanen khusus Creator.
 */
@Composable
fun GroupInfoScreen(
    roomId: String,
    communityName: String,
    communityPhotoUrl: String,
    participantIds: List<String>,
    participantNames: List<String>,
    adminIds: List<String>,
    createdBy: String,
    currentUserId: String,
    liveProfiles: Map<String, LiveAuthorProfile>,
    availableContacts: List<FollowingFriend>,
    onBack: () -> Unit,
    onCommunityMutated: (feedbackMessage: String) -> Unit = {},
    onExitedOrDeleted: (feedbackMessage: String) -> Unit,
    onExitedToArchive: ((feedbackMessage: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    ownerId: String = "",
    showAllMembers: Boolean = false,
    onShowAllMembersChange: ((Boolean) -> Unit)? = null,
    onMemberProfileClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val language = LocalAppLanguage.current

    val cleanCurrentUid = remember(currentUserId) { currentUserId.trim() }
    val cleanParticipantIds = remember(participantIds) { sanitizeChatParticipantIds(participantIds) }
    val isCurrentUserActiveMember = remember(cleanCurrentUid, cleanParticipantIds) {
        isValidChatUserUid(cleanCurrentUid) && cleanCurrentUid in cleanParticipantIds
    }
    val effectiveOwnerId = remember(cleanParticipantIds, ownerId, createdBy, adminIds) {
        resolveEffectiveGroupOwnerId(
            participantIds = cleanParticipantIds,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )
    }
    val effectiveAdminIds = remember(cleanParticipantIds, adminIds, createdBy, ownerId) {
        resolveEffectiveGroupAdminIds(
            participantIds = cleanParticipantIds,
            adminIds = adminIds,
            createdBy = createdBy,
            ownerId = ownerId,
        )
    }
    val isCreator = remember(
        isCurrentUserActiveMember,
        cleanCurrentUid,
        cleanParticipantIds,
        ownerId,
        createdBy,
        adminIds,
    ) {
        isCurrentUserActiveMember && isUserGroupCreator(
            userId = cleanCurrentUid,
            participantIds = cleanParticipantIds,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )
    }
    val canAdminManage = remember(
        isCurrentUserActiveMember,
        cleanCurrentUid,
        cleanParticipantIds,
        adminIds,
        createdBy,
        ownerId,
    ) {
        isCurrentUserActiveMember && isUserGroupAdmin(
            userId = cleanCurrentUid,
            participantIds = cleanParticipantIds,
            adminIds = adminIds,
            createdBy = createdBy,
            ownerId = ownerId,
        )
    }
    val canManageAdmins = remember(
        isCurrentUserActiveMember,
        cleanCurrentUid,
        cleanParticipantIds,
        ownerId,
        createdBy,
        adminIds,
    ) {
        isCurrentUserActiveMember && canManageCommunityAdmins(
            actorUid = cleanCurrentUid,
            participantIds = cleanParticipantIds,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )
    }
    val canDeletePermanently = remember(
        isCurrentUserActiveMember,
        cleanCurrentUid,
        cleanParticipantIds,
        ownerId,
        createdBy,
        adminIds,
    ) {
        isCurrentUserActiveMember && canDeleteCommunityPermanently(
            actorUid = cleanCurrentUid,
            participantIds = cleanParticipantIds,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )
    }
    val memberRows = remember(
        participantIds,
        participantNames,
        adminIds,
        createdBy,
        ownerId,
        cleanCurrentUid,
        liveProfiles,
    ) {
        buildCommunityMemberRows(
            participantIds = participantIds,
            participantNames = participantNames,
            adminIds = adminIds,
            createdBy = createdBy,
            currentUserId = cleanCurrentUid,
            liveProfiles = liveProfiles,
            ownerId = ownerId,
        )
    }
    val previewMemberRows = remember(memberRows) {
        memberRows.take(GROUP_INFO_VISIBLE_MEMBER_LIMIT)
    }
    val hasMoreMembers = memberRows.size > GROUP_INFO_VISIBLE_MEMBER_LIMIT

    var internalShowAllMembers by rememberSaveable(roomId) { mutableStateOf(false) }
    val effectiveShowAllMembers = if (onShowAllMembersChange != null) {
        showAllMembers
    } else {
        internalShowAllMembers
    }
    val setShowAllMembers: (Boolean) -> Unit = { visible ->
        if (onShowAllMembersChange != null) {
            onShowAllMembersChange(visible)
        } else {
            internalShowAllMembers = visible
        }
    }

    var showAddMembers by rememberSaveable(roomId) { mutableStateOf(false) }
    var showManageAdmins by rememberSaveable(roomId) { mutableStateOf(false) }
    var showRenameDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var kickTarget by remember(roomId) { mutableStateOf<CommunityMemberUiModel?>(null) }
    var showExitDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var showCreatorSuccessionDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var showSelfDeleteArchiveDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var isBusy by remember(roomId) { mutableStateOf(false) }
    var isUploadingPhoto by remember(roomId) { mutableStateOf(false) }
    var errorMessage by remember(roomId) { mutableStateOf<String?>(null) }
    var addMembersError by remember(roomId) { mutableStateOf<String?>(null) }
    var manageAdminsError by remember(roomId) { mutableStateOf<String?>(null) }

    val canKickTarget: (CommunityMemberUiModel) -> Boolean = { member ->
        isCurrentUserActiveMember && canKickCommunityMember(
            actorUid = cleanCurrentUid,
            targetUid = member.uid,
            participantIds = cleanParticipantIds,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = adminIds,
        )
    }

    val photoPickerLauncher = if (isPreview) {
        null
    } else {
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { selectedUri ->
            if (selectedUri == null || isUploadingPhoto || isBusy) return@rememberLauncherForActivityResult
            isUploadingPhoto = true
            errorMessage = null
            val activeLanguage = AppLanguageHolder.resolve(context)
            GroupManagementRepository.uploadCommunityPhoto(
                context = context,
                uri = selectedUri,
                onSuccess = { uploadedUrl ->
                    val latestLanguage = AppLanguageHolder.resolve(context)
                    GroupManagementRepository.updateCommunityPhoto(
                        roomId = roomId,
                        actorUid = currentUserId,
                        photoUrl = uploadedUrl,
                        onSuccess = {
                            isUploadingPhoto = false
                            val feedback = AppStringsProvider.get(context).chat.photoUpdatedFeedback
                            Toast.makeText(
                                context,
                                feedback,
                                Toast.LENGTH_SHORT,
                            ).show()
                            onCommunityMutated(feedback)
                        },
                        onError = { err ->
                            isUploadingPhoto = false
                            errorMessage = err
                        },
                        language = latestLanguage,
                    )
                },
                onError = { err ->
                    isUploadingPhoto = false
                    errorMessage = err
                },
                onWaiting = {
                    Toast.makeText(
                        context,
                        AppStringsProvider.get(context).chat.waitingPhotoUploadToast,
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                language = activeLanguage,
            )
        }
    }
    val launchPhotoPicker: () -> Unit = {
        if (canAdminManage && !isBusy && !isUploadingPhoto) {
            photoPickerLauncher?.launch("image/*")
        }
    }

    BackHandler(enabled = canAdminManage && showAddMembers) {
        if (!isBusy) {
            addMembersError = null
            showAddMembers = false
        }
    }
    BackHandler(enabled = canManageAdmins && showManageAdmins) {
        if (!isBusy) {
            manageAdminsError = null
            showManageAdmins = false
        }
    }
    BackHandler(enabled = !showAddMembers && !showManageAdmins && effectiveShowAllMembers) {
        if (!isBusy) {
            setShowAllMembers(false)
        }
    }

    when {
        canAdminManage && showAddMembers -> {
            AddCommunityMembersOverlay(
                availableContacts = availableContacts,
                currentParticipantIds = participantIds,
                isSubmitting = isBusy,
                errorMessage = addMembersError,
                onCancel = {
                    if (!isBusy) {
                        addMembersError = null
                        showAddMembers = false
                    }
                },
                onConfirmAdd = { selectedFriends, sharePreviousHistory ->
                    if (isBusy) return@AddCommunityMembersOverlay
                    if (isPreview) {
                        showAddMembers = false
                        onCommunityMutated(chatStrings.membersAddedShortFeedback(selectedFriends.size))
                        return@AddCommunityMembersOverlay
                    }
                    isBusy = true
                    addMembersError = null
                    GroupManagementRepository.addCommunityMembers(
                        roomId = roomId,
                        actorUid = currentUserId,
                        membersToAdd = selectedFriends,
                        sharePreviousHistory = sharePreviousHistory,
                        onSuccess = {
                            isBusy = false
                            showAddMembers = false
                            val latestChatStrings = AppStringsProvider.get(context).chat
                            val msg = if (selectedFriends.size == 1) {
                                latestChatStrings.memberAddedSingleFeedback(selectedFriends.first().displayName)
                            } else {
                                latestChatStrings.membersAddedCountFeedback(selectedFriends.size)
                            }
                            onCommunityMutated(msg)
                        },
                        onError = { err ->
                            isBusy = false
                            addMembersError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                },
                modifier = modifier,
            )
        }

        canManageAdmins && showManageAdmins -> {
            ManageCommunityAdminsOverlay(
                roomId = roomId,
                memberRows = memberRows,
                effectiveOwnerId = effectiveOwnerId,
                initialAdminIds = effectiveAdminIds,
                isSubmitting = isBusy,
                errorMessage = manageAdminsError,
                onDismissError = { manageAdminsError = null },
                onBack = {
                    if (!isBusy) {
                        manageAdminsError = null
                        showManageAdmins = false
                    }
                },
                onSaveAdmins = { desiredAdminIds ->
                    if (isBusy) return@ManageCommunityAdminsOverlay
                    if (isPreview) {
                        showManageAdmins = false
                        onCommunityMutated(chatStrings.adminsListUpdatedFeedback)
                        return@ManageCommunityAdminsOverlay
                    }
                    isBusy = true
                    manageAdminsError = null
                    GroupManagementRepository.updateCommunityAdmins(
                        roomId = roomId,
                        actorUid = currentUserId,
                        desiredAdminIds = desiredAdminIds,
                        onSuccess = { plan ->
                            isBusy = false
                            showManageAdmins = false
                            val latestChatStrings = AppStringsProvider.get(context).chat
                            val feedback = when {
                                plan.promotedUids.isNotEmpty() && plan.demotedUids.isNotEmpty() ->
                                    latestChatStrings.adminRolesUpdatedFeedback
                                plan.promotedUids.size == 1 ->
                                    latestChatStrings.adminPromotedSingleFeedback
                                plan.promotedUids.size > 1 ->
                                    latestChatStrings.adminPromotedMultiFeedback(plan.promotedUids.size)
                                plan.demotedUids.size == 1 ->
                                    latestChatStrings.adminDemotedSingleFeedback
                                plan.demotedUids.size > 1 ->
                                    latestChatStrings.adminDemotedMultiFeedback(plan.demotedUids.size)
                                else ->
                                    latestChatStrings.adminsListUpdatedFeedback
                            }
                            onCommunityMutated(feedback)
                        },
                        onError = { err ->
                            isBusy = false
                            manageAdminsError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                },
                modifier = modifier,
            )
        }

        effectiveShowAllMembers -> {
            AllCommunityMembersOverlay(
                memberRows = memberRows,
                errorMessage = errorMessage,
                onDismissError = { errorMessage = null },
                canKickMember = canKickTarget,
                actionEnabled = !isBusy && !isUploadingPhoto,
                onBack = {
                    if (!isBusy) {
                        setShowAllMembers(false)
                    }
                },
                onMemberClick = onMemberProfileClick,
                onKickClick = { target -> kickTarget = target },
                modifier = modifier,
            )
        }

        else -> {
            val memberCountLabel = formatCommunityMemberCountLabel(
                memberCount = memberRows.size,
                language = language,
            )
            Scaffold(
                modifier = modifier.imePadding(),
                containerColor = HomeNavy,
                contentColor = HomeText,
                topBar = {
                    KuySubScreenTopBar(
                        title = chatStrings.communityInfoTitle,
                        onBackClick = onBack,
                        showDivider = true,
                        backEnabled = !isBusy && !isUploadingPhoto,
                    )
                },
            ) { insets ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(HomeNavy)
                        .padding(insets),
                    contentPadding = PaddingValues(bottom = 36.dp),
                ) {
                    // 1. Header Profil Komunitas (Hero Center)
                    item(key = "community_hero_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .then(
                                        if (canAdminManage && !isBusy && !isUploadingPhoto) {
                                            Modifier.clickable(
                                                role = Role.Button,
                                                onClickLabel = chatStrings.changeCommunityPhotoDesc,
                                                onClick = launchPhotoPicker,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                KuyUserAvatar(
                                    name = communityName.ifBlank { chatStrings.communityFallbackName.take(1) },
                                    size = 92.dp,
                                    fontSize = 34.sp,
                                    photoUrl = communityPhotoUrl.ifBlank { null },
                                    backgroundColor = GroupInfoAvatarBg,
                                )
                                if (isUploadingPhoto) {
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            color = HomeOrange,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 2.6.dp,
                                        )
                                    }
                                }
                                if (canAdminManage && !isUploadingPhoto) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(HomeOrange)
                                            .border(2.dp, HomeNavy, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = chatStrings.changeCommunityPhotoDesc,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }

                            if (canAdminManage) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    onClick = launchPhotoPicker,
                                    enabled = !isBusy && !isUploadingPhoto,
                                    shape = CircleShape,
                                    color = GroupInfoSurfaceBg,
                                    border = BorderStroke(0.8.dp, HomeOrange.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = if (isUploadingPhoto) {
                                            chatStrings.uploadingPhotoLabel
                                        } else {
                                            chatStrings.changePhotoButton
                                        },
                                        color = if (isBusy || isUploadingPhoto) {
                                            GroupInfoMutedText
                                        } else {
                                            HomeOrange
                                        },
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (canAdminManage && !isBusy && !isUploadingPhoto) {
                                            Modifier.clickable(
                                                role = Role.Button,
                                                onClickLabel = chatStrings.renameCommunityDesc,
                                                onClick = { showRenameDialog = true },
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = communityName.ifBlank { chatStrings.communityFallbackName },
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (canAdminManage) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = chatStrings.renameCommunityDesc,
                                        tint = HomeOrange,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chatStrings.communityMetaSubtitle(memberCountLabel),
                                color = GroupInfoMutedText,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                maxLines = 1,
                            )

                            if (!isCurrentUserActiveMember) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GroupInfoSurfaceBg,
                                    border = BorderStroke(0.8.dp, GroupInfoBorderColor),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = GroupInfoMutedText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = chatStrings.archivedPreviewText,
                                            color = HomeText.copy(alpha = 0.9f),
                                            fontFamily = Poppins,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Banner Error Inline
                    if (!errorMessage.isNullOrBlank()) {
                        item(key = "community_error_banner") {
                            CommunityErrorBanner(
                                message = errorMessage.orEmpty(),
                                onDismiss = { errorMessage = null },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }

                    item(key = "members_top_divider") {
                        HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                    }

                    // 3. Header Section Anggota
                    item(key = "members_section_header") {
                        Text(
                            text = memberCountLabel,
                            color = GroupInfoMutedText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = 6.dp,
                            ),
                        )
                    }

                    // 4. Baris "Tambah anggota" (Creator & Admin Aktif)
                    if (canAdminManage) {
                        item(key = "add_members_action_row") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            enabled = !isBusy && !isUploadingPhoto,
                                            role = Role.Button,
                                            onClick = {
                                                addMembersError = null
                                                showAddMembers = true
                                            },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(HomeOrange.copy(alpha = 0.16f))
                                            .border(0.8.dp, HomeOrange.copy(alpha = 0.34f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PersonAdd,
                                            contentDescription = null,
                                            tint = HomeOrange,
                                            modifier = Modifier.size(21.dp),
                                        )
                                    }
                                    Text(
                                        text = chatStrings.addMembersSubtitle,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = GroupInfoMutedText,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                            }
                        }
                    }

                    // 4b. Baris "Kelola Admin >" (Eksklusif Creator)
                    if (canManageAdmins) {
                        item(key = "manage_admins_action_row") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            enabled = !isBusy && !isUploadingPhoto,
                                            role = Role.Button,
                                            onClick = {
                                                manageAdminsError = null
                                                showManageAdmins = true
                                            },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(GroupAdminBadgeAccent.copy(alpha = 0.16f))
                                            .border(
                                                0.8.dp,
                                                GroupAdminBadgeAccent.copy(alpha = 0.36f),
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = GroupAdminBadgeAccent,
                                            modifier = Modifier.size(21.dp),
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(1.dp),
                                    ) {
                                        Text(
                                            text = chatStrings.manageAdminsTitle,
                                            color = Color.White,
                                            fontFamily = Poppins,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = chatStrings.manageAdminsSubtitle,
                                            color = GroupInfoMutedText,
                                            fontFamily = Poppins,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = GroupInfoMutedText,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                            }
                        }
                    }

                    // 5. Ringkasan Maksimal 7 Anggota
                    itemsIndexed(
                        items = previewMemberRows,
                        key = { _, member -> "community_member:${member.uid}" },
                    ) { index, member ->
                        CommunityMemberRow(
                            member = member,
                            avatarColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                            canKick = canKickTarget(member),
                            actionEnabled = !isBusy && !isUploadingPhoto,
                            onProfileClick = onMemberProfileClick?.let { callback ->
                                { callback(member.uid, member.displayName) }
                            },
                            onKickClick = { kickTarget = member },
                        )
                    }

                    // 5b. Tombol "Lihat semua (N anggota)" bila anggota > 7
                    if (hasMoreMembers) {
                        item(key = "see_all_members_row") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            enabled = !isBusy && !isUploadingPhoto,
                                            role = Role.Button,
                                            onClick = { setShowAllMembers(true) },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = chatStrings.seeAllMembers(memberCountLabel),
                                        color = HomeOrange,
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = HomeOrange,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                            }
                        }
                    }

                    // 6. Section Aksi Kritis (Anggota Aktif vs Mantan Anggota)
                    item(key = "danger_section_divider") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(thickness = 1.dp, color = GroupInfoHairline)
                        }
                    }

                    if (isCurrentUserActiveMember) {
                        item(key = "exit_community_row") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        enabled = !isBusy && !isUploadingPhoto,
                                        role = Role.Button,
                                        onClick = {
                                            if (isCreator && cleanParticipantIds.size > 1) {
                                                showCreatorSuccessionDialog = true
                                            } else {
                                                showExitDialog = true
                                            }
                                        },
                                    )
                                    .padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = null,
                                    tint = GroupInfoExitRed,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = chatStrings.actionExitCommunity,
                                    color = GroupInfoExitRed,
                                    fontFamily = Poppins,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }

                        if (canDeletePermanently) {
                            item(key = "delete_community_row") {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(
                                                enabled = !isBusy && !isUploadingPhoto,
                                                role = Role.Button,
                                                onClick = { showDeleteDialog = true },
                                            )
                                            .padding(horizontal = 16.dp, vertical = 15.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = GroupInfoDeleteRed,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(
                                            text = chatStrings.deleteCommunityAction,
                                            color = GroupInfoDeleteRed,
                                            fontFamily = Poppins,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "delete_archive_for_self_row") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        enabled = !isBusy && !isUploadingPhoto,
                                        role = Role.Button,
                                        onClick = { showSelfDeleteArchiveDialog = true },
                                    )
                                    .padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = GroupInfoDeleteRed,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = chatStrings.deleteCommunityAction,
                                    color = GroupInfoDeleteRed,
                                    fontFamily = Poppins,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog 1: Ganti Nama Komunitas (Creator & Admin Aktif)
    if (canAdminManage && showRenameDialog) {
        RenameCommunityDialog(
            initialName = communityName,
            isSubmitting = isBusy,
            onDismiss = { if (!isBusy) showRenameDialog = false },
            onConfirm = { newName ->
                if (isBusy) return@RenameCommunityDialog
                if (isPreview) {
                    showRenameDialog = false
                    onCommunityMutated(chatStrings.communityRenamedFeedback)
                    return@RenameCommunityDialog
                }
                isBusy = true
                errorMessage = null
                GroupManagementRepository.renameCommunity(
                    roomId = roomId,
                    actorUid = currentUserId,
                    newName = newName,
                    onSuccess = {
                        isBusy = false
                        showRenameDialog = false
                        onCommunityMutated(AppStringsProvider.get(context).chat.communityRenamedFeedback)
                    },
                    onError = { err ->
                        isBusy = false
                        showRenameDialog = false
                        errorMessage = err
                    },
                    language = AppLanguageHolder.resolve(context),
                )
            },
        )
    }

    // Dialog 2: Konfirmasi Keluarkan Anggota (Kick — aktif di GroupInfoScreen & AllCommunityMembersOverlay)
    if (canAdminManage) {
        kickTarget?.let { target ->
            AlertDialog(
                onDismissRequest = { if (!isBusy) kickTarget = null },
                containerColor = GroupInfoSurfaceBg,
                titleContentColor = Color.White,
                textContentColor = HomeText,
                title = {
                    Text(
                        text = chatStrings.kickMemberDialogTitle(target.displayName),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                },
                text = {
                    Text(
                        text = chatStrings.kickMemberDialogBody,
                        fontFamily = Poppins,
                        color = HomeText.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                },
                dismissButton = {
                    TextButton(
                        enabled = !isBusy,
                        onClick = { kickTarget = null },
                    ) {
                        Text(
                            text = strings.common.cancel,
                            color = GroupInfoCancelColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !isBusy,
                        onClick = {
                            if (isBusy) return@TextButton
                            if (isPreview) {
                                kickTarget = null
                                onCommunityMutated(chatStrings.memberKickedFeedback(target.displayName))
                                return@TextButton
                            }
                            isBusy = true
                            errorMessage = null
                            GroupManagementRepository.kickCommunityMember(
                                roomId = roomId,
                                actorUid = currentUserId,
                                targetUid = target.uid,
                                onSuccess = {
                                    isBusy = false
                                    kickTarget = null
                                    onCommunityMutated(
                                        AppStringsProvider.get(context).chat.memberKickedFeedback(target.displayName),
                                    )
                                },
                                onError = { err ->
                                    isBusy = false
                                    kickTarget = null
                                    errorMessage = err
                                },
                                language = AppLanguageHolder.resolve(context),
                            )
                        },
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = GroupInfoDeleteRed,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = chatStrings.kickMemberConfirmButton,
                                color = GroupInfoDeleteRed,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
            )
        }
    }

    // Dialog 3a: Pemilih Penerus Creator Saat Creator Keluar (> 1 anggota)
    if (isCurrentUserActiveMember && isCreator && showCreatorSuccessionDialog) {
        val remainingCandidates = remember(memberRows, cleanCurrentUid) {
            memberRows.filterNot { it.uid == cleanCurrentUid }
        }
        val defaultSuccessorUid = remember(cleanCurrentUid, remainingCandidates, effectiveAdminIds) {
            resolveDefaultCreatorSuccessor(
                creatorUid = cleanCurrentUid,
                remainingParticipantIds = remainingCandidates.map { it.uid },
                currentAdminIds = effectiveAdminIds,
            ) ?: remainingCandidates.firstOrNull()?.uid.orEmpty()
        }
        CreatorSuccessionExitDialog(
            candidates = remainingCandidates,
            defaultSuccessorUid = defaultSuccessorUid,
            isSubmitting = isBusy,
            onDismiss = { if (!isBusy) showCreatorSuccessionDialog = false },
            onConfirmTransferAndExit = { selectedSuccessorUid ->
                if (isBusy) return@CreatorSuccessionExitDialog
                if (isPreview) {
                    showCreatorSuccessionDialog = false
                    (onExitedToArchive ?: onExitedOrDeleted).invoke(
                        chatStrings.creatorTransferredAndExitedPreviewFeedback,
                    )
                    return@CreatorSuccessionExitDialog
                }
                isBusy = true
                errorMessage = null
                GroupManagementRepository.exitCommunity(
                    roomId = roomId,
                    actorUid = currentUserId,
                    requestedSuccessorUid = selectedSuccessorUid,
                    onSuccess = { plan ->
                        isBusy = false
                        showCreatorSuccessionDialog = false
                        val latestChatStrings = AppStringsProvider.get(context).chat
                        when (plan) {
                            GroupExitPlan.DeleteGroup ->
                                onExitedOrDeleted(latestChatStrings.communityDeletedNoMembersFeedback)
                            is GroupExitPlan.UpdateRemaining ->
                                (onExitedToArchive ?: onExitedOrDeleted).invoke(
                                    latestChatStrings.creatorTransferredAndExitedFeedback,
                                )
                        }
                    },
                    onError = { err ->
                        isBusy = false
                        showCreatorSuccessionDialog = false
                        errorMessage = err
                    },
                    language = AppLanguageHolder.resolve(context),
                )
            },
        )
    }

    // Dialog 3b: Konfirmasi Keluar Komunitas (Admin non-Creator, Anggota biasa, atau Anggota Terakhir)
    if (isCurrentUserActiveMember && showExitDialog) {
        val exitMessage = when {
            memberRows.size <= 1 -> chatStrings.exitCommunityLastMemberBody
            else -> chatStrings.exitCommunityNormalBody
        }
        AlertDialog(
            onDismissRequest = { if (!isBusy) showExitDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = chatStrings.exitCommunityDialogTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = exitMessage,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            dismissButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = { showExitDialog = false },
                ) {
                    Text(
                        text = strings.common.cancel,
                        color = GroupInfoCancelColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        if (isBusy) return@TextButton
                        if (isPreview) {
                            showExitDialog = false
                            if (memberRows.size <= 1) {
                                onExitedOrDeleted(chatStrings.communityDeletedNoMembersFeedback)
                            } else {
                                (onExitedToArchive ?: onExitedOrDeleted).invoke(
                                    chatStrings.batchExitedSingleFeedback,
                                )
                            }
                            return@TextButton
                        }
                        isBusy = true
                        errorMessage = null
                        GroupManagementRepository.exitCommunity(
                            roomId = roomId,
                            actorUid = currentUserId,
                            onSuccess = { plan ->
                                isBusy = false
                                showExitDialog = false
                                val latestChatStrings = AppStringsProvider.get(context).chat
                                when (plan) {
                                    GroupExitPlan.DeleteGroup ->
                                        onExitedOrDeleted(latestChatStrings.communityDeletedNoMembersFeedback)
                                    is GroupExitPlan.UpdateRemaining ->
                                        (onExitedToArchive ?: onExitedOrDeleted).invoke(
                                            latestChatStrings.batchExitedSingleFeedback,
                                        )
                                }
                            },
                            onError = { err ->
                                isBusy = false
                                showExitDialog = false
                                errorMessage = err
                            },
                            language = AppLanguageHolder.resolve(context),
                        )
                    },
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = GroupInfoDeleteRed,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = chatStrings.exitConfirmButton,
                            color = GroupInfoDeleteRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
        )
    }

    // Dialog 4: Konfirmasi Hapus Komunitas Permanen (Eksklusif Creator)
    if (canDeletePermanently && showDeleteDialog) {
        val safeCommunityName = communityName.ifBlank { chatStrings.communityFallbackName }
        AlertDialog(
            onDismissRequest = { if (!isBusy) showDeleteDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = chatStrings.deleteCommunityDialogTitle(safeCommunityName),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = chatStrings.deleteCommunityDialogBody,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            dismissButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = { showDeleteDialog = false },
                ) {
                    Text(
                        text = strings.common.cancel,
                        color = GroupInfoCancelColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        if (isBusy) return@TextButton
                        if (isPreview) {
                            showDeleteDialog = false
                            onExitedOrDeleted(chatStrings.communityDeletedSuccessFeedback)
                            return@TextButton
                        }
                        isBusy = true
                        errorMessage = null
                        GroupManagementRepository.deleteCommunity(
                            roomId = roomId,
                            actorUid = currentUserId,
                            onSuccess = {
                                isBusy = false
                                showDeleteDialog = false
                                onExitedOrDeleted(
                                    AppStringsProvider.get(context).chat.communityDeletedSuccessFeedback,
                                )
                            },
                            onError = { err ->
                                isBusy = false
                                showDeleteDialog = false
                                errorMessage = err
                            },
                            language = AppLanguageHolder.resolve(context),
                        )
                    },
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = GroupInfoDeleteRed,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = strings.common.delete,
                            color = GroupInfoDeleteRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
        )
    }

    // Dialog 5: Konfirmasi Hapus Komunitas untuk Diri Sendiri (Khusus Mantan Anggota / Arsip)
    if (!isCurrentUserActiveMember && showSelfDeleteArchiveDialog) {
        val safeCommunityName = communityName.ifBlank { chatStrings.communityFallbackName }
        AlertDialog(
            onDismissRequest = { if (!isBusy) showSelfDeleteArchiveDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = chatStrings.deleteArchiveDialogTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = chatStrings.deleteArchiveDialogBody(safeCommunityName),
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            dismissButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = { showSelfDeleteArchiveDialog = false },
                ) {
                    Text(
                        text = strings.common.cancel,
                        color = GroupInfoCancelColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        if (isBusy) return@TextButton
                        if (isPreview) {
                            showSelfDeleteArchiveDialog = false
                            onExitedOrDeleted(chatStrings.communityRemovedFromChatFeedback)
                            return@TextButton
                        }
                        isBusy = true
                        errorMessage = null
                        GroupManagementRepository.deleteCommunityForSelf(
                            roomId = roomId,
                            currentUserId = currentUserId,
                            onSuccess = {
                                isBusy = false
                                showSelfDeleteArchiveDialog = false
                                onExitedOrDeleted(
                                    AppStringsProvider.get(context).chat.communityRemovedFromChatFeedback,
                                )
                            },
                            onError = { err ->
                                isBusy = false
                                showSelfDeleteArchiveDialog = false
                                errorMessage = err
                            },
                            language = AppLanguageHolder.resolve(context),
                        )
                    },
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = GroupInfoDeleteRed,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = strings.common.delete,
                            color = GroupInfoDeleteRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun CommunityRoleBadge(
    role: CommunityMemberRole,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    when (role) {
        CommunityMemberRole.CREATOR -> {
            Surface(
                modifier = modifier,
                shape = CircleShape,
                color = HomeOrange.copy(alpha = 0.22f),
                border = BorderStroke(0.9.dp, GroupCreatorBadgeAccent.copy(alpha = 0.7f)),
            ) {
                Text(
                    text = role.localizedLabel(strings),
                    color = GroupCreatorBadgeAccent,
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }

        CommunityMemberRole.ADMIN -> {
            Surface(
                modifier = modifier,
                shape = CircleShape,
                color = GroupAdminBadgeAccent.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, GroupAdminBadgeAccent.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = role.localizedLabel(strings),
                    color = GroupAdminBadgeAccent,
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }

        CommunityMemberRole.MEMBER -> Unit
    }
}

@Composable
private fun CommunityMemberRow(
    member: CommunityMemberUiModel,
    avatarColor: Color,
    canKick: Boolean,
    actionEnabled: Boolean,
    onProfileClick: (() -> Unit)? = null,
    onKickClick: () -> Unit,
) {
    val chatStrings = LocalAppStrings.current.chat
    val displayTitle = if (member.isCurrentUser) {
        chatStrings.withCurrentUserSuffix(member.displayName)
    } else {
        member.displayName
    }
    val handleText = remember(member.username) {
        member.username.trim().takeIf { it.isNotEmpty() }?.let { formatUsernameHandle(it) }.orEmpty()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (onProfileClick != null) {
                            Modifier.clickable(
                                enabled = actionEnabled,
                                role = Role.Button,
                                onClickLabel = chatStrings.openSenderProfileLabel(member.displayName),
                                onClick = onProfileClick,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KuyUserAvatar(
                    name = member.displayName,
                    size = 42.dp,
                    fontSize = 16.sp,
                    photoUrl = member.photoUrl.ifBlank { null },
                    backgroundColor = avatarColor,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = displayTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (handleText.isNotEmpty()) {
                        Text(
                            text = handleText,
                            color = GroupInfoMutedText,
                            fontFamily = Poppins,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(end = 4.dp),
            ) {
                CommunityRoleBadge(role = member.role)
                if (canKick) {
                    IconButton(
                        onClick = onKickClick,
                        enabled = actionEnabled,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonRemove,
                            contentDescription = chatStrings.kickMemberDesc(member.displayName),
                            tint = if (actionEnabled) {
                                GroupInfoExitRed
                            } else {
                                GroupInfoExitRed.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
    }
}

/**
 * Sub-layar **Anggota (N)** yang dibuka saat mengetuk `"Lihat semua (N anggota)"` di [GroupInfoScreen].
 */
@Composable
internal fun AllCommunityMembersOverlay(
    memberRows: List<CommunityMemberUiModel>,
    errorMessage: String?,
    onDismissError: () -> Unit,
    canKickMember: (CommunityMemberUiModel) -> Boolean,
    actionEnabled: Boolean,
    onBack: () -> Unit,
    onMemberClick: ((userId: String, displayName: String) -> Unit)?,
    onKickClick: (CommunityMemberUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chatStrings = LocalAppStrings.current.chat
    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = chatStrings.allMembersTitle(memberRows.size),
                onBackClick = onBack,
                showDivider = true,
                backEnabled = actionEnabled,
            )
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(insets),
            contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
        ) {
            if (!errorMessage.isNullOrBlank()) {
                item(key = "all_members_error_banner") {
                    CommunityErrorBanner(
                        message = errorMessage,
                        onDismiss = onDismissError,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }

            itemsIndexed(
                items = memberRows,
                key = { _, member -> "all_community_member:${member.uid}" },
            ) { index, member ->
                CommunityMemberRow(
                    member = member,
                    avatarColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                    canKick = canKickMember(member),
                    actionEnabled = actionEnabled,
                    onProfileClick = onMemberClick?.let { callback ->
                        { callback(member.uid, member.displayName) }
                    },
                    onKickClick = { onKickClick(member) },
                )
            }
        }
    }
}

/**
 * Sub-layar **Kelola Admin** khusus Creator untuk mengangkat (multiple promote) dan mencabut
 * (multiple demote) Admin komunitas dalam satu transaksi atomik.
 */
@Composable
internal fun ManageCommunityAdminsOverlay(
    roomId: String,
    memberRows: List<CommunityMemberUiModel>,
    effectiveOwnerId: String,
    initialAdminIds: List<String>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    onSaveAdmins: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val activeMemberUids = remember(memberRows) { memberRows.map { it.uid }.toSet() }
    val normalizedInitialAdmins = remember(initialAdminIds, activeMemberUids, effectiveOwnerId) {
        ((initialAdminIds.filter { it in activeMemberUids }) + effectiveOwnerId)
            .filter { it.isNotBlank() }
            .distinct()
    }
    val initialAdminSet = remember(normalizedInitialAdmins) { normalizedInitialAdmins.toSet() }
    val initialKey = remember(normalizedInitialAdmins) { normalizedInitialAdmins.joinToString(",") }

    var selectedAdminList by rememberSaveable(roomId, initialKey) {
        mutableStateOf(normalizedInitialAdmins)
    }
    val effectiveSelectedSet = remember(selectedAdminList, activeMemberUids, effectiveOwnerId) {
        (selectedAdminList.filter { it in activeMemberUids } + effectiveOwnerId)
            .filter { it.isNotBlank() }
            .toSet()
    }
    val hasChanges = remember(effectiveSelectedSet, initialAdminSet) {
        effectiveSelectedSet != initialAdminSet
    }
    val canSave = !isSubmitting && hasChanges

    val toggleAdminSelection: (String) -> Unit = { uid ->
        if (!isSubmitting && uid != effectiveOwnerId) {
            selectedAdminList = if (uid in effectiveSelectedSet) {
                effectiveSelectedSet.filterNot { it == uid }
            } else {
                (effectiveSelectedSet + uid).toList()
            }
        }
    }

    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = chatStrings.manageAdminsTitle,
                onBackClick = onBack,
                showDivider = true,
                backEnabled = !isSubmitting,
                actions = {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        TextButton(
                            enabled = canSave,
                            onClick = { onSaveAdmins(effectiveSelectedSet) },
                        ) {
                            Text(
                                text = strings.common.save,
                                color = if (canSave) {
                                    HomeOrange
                                } else {
                                    GroupInfoMutedText.copy(alpha = 0.45f)
                                },
                                fontFamily = Poppins,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
            )
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(insets),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        ) {
            item(key = "manage_admins_helper_note") {
                Text(
                    text = chatStrings.manageAdminsHelperNote,
                    color = GroupInfoMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                item(key = "manage_admins_error_banner") {
                    CommunityErrorBanner(
                        message = errorMessage,
                        onDismiss = onDismissError,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }

            item(key = "manage_admins_divider") {
                HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
            }

            itemsIndexed(
                items = memberRows,
                key = { _, member -> "manage_admin_row:${member.uid}" },
            ) { index, member ->
                val isRowCreator = member.uid == effectiveOwnerId || member.role == CommunityMemberRole.CREATOR
                val isChecked = isRowCreator || member.uid in effectiveSelectedSet
                val previewRole = when {
                    isRowCreator -> CommunityMemberRole.CREATOR
                    isChecked -> CommunityMemberRole.ADMIN
                    else -> CommunityMemberRole.MEMBER
                }
                val displayTitle = if (member.isCurrentUser) {
                    chatStrings.withCurrentUserSuffix(member.displayName)
                } else {
                    member.displayName
                }
                val handleText = remember(member.username) {
                    member.username.trim().takeIf { it.isNotEmpty() }
                        ?.let { formatUsernameHandle(it) }
                        .orEmpty()
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (!isRowCreator) {
                                    Modifier.clickable(
                                        enabled = !isSubmitting,
                                        role = Role.Checkbox,
                                        onClick = { toggleAdminSelection(member.uid) },
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KuyUserAvatar(
                            name = member.displayName,
                            size = 42.dp,
                            fontSize = 16.sp,
                            photoUrl = member.photoUrl.ifBlank { null },
                            backgroundColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = displayTitle,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (handleText.isNotEmpty()) {
                                Text(
                                    text = handleText,
                                    color = GroupInfoMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        CommunityRoleBadge(role = previewRole)
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = if (isRowCreator) {
                                null
                            } else {
                                { toggleAdminSelection(member.uid) }
                            },
                            enabled = !isRowCreator && !isSubmitting,
                            colors = CheckboxDefaults.colors(
                                checkedColor = if (isRowCreator) {
                                    GroupCreatorBadgeAccent
                                } else {
                                    GroupAdminBadgeAccent
                                },
                                uncheckedColor = GroupInfoMutedText,
                                checkmarkColor = HomeNavy,
                                disabledCheckedColor = GroupCreatorBadgeAccent.copy(alpha = 0.55f),
                                disabledUncheckedColor = GroupInfoMutedText.copy(alpha = 0.4f),
                            ),
                        )
                    }
                    HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)
                }
            }
        }
    }
}

/**
 * Dialog pemilih penerus peran Creator saat Creator ingin keluar dari komunitas
 * yang masih memiliki anggota lain.
 */
@Composable
private fun CreatorSuccessionExitDialog(
    candidates: List<CommunityMemberUiModel>,
    defaultSuccessorUid: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmTransferAndExit: (selectedSuccessorUid: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    var selectedUid by rememberSaveable(defaultSuccessorUid) {
        mutableStateOf(defaultSuccessorUid)
    }
    val validSelectedUid = remember(selectedUid, candidates, defaultSuccessorUid) {
        when {
            candidates.any { it.uid == selectedUid } -> selectedUid
            candidates.any { it.uid == defaultSuccessorUid } -> defaultSuccessorUid
            else -> candidates.firstOrNull()?.uid.orEmpty()
        }
    }
    val canConfirm = !isSubmitting && validSelectedUid.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GroupInfoSurfaceBg,
        titleContentColor = Color.White,
        textContentColor = HomeText,
        title = {
            Text(
                text = chatStrings.transferCreatorDialogTitle,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = chatStrings.transferCreatorDialogBody,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(
                        items = candidates,
                        key = { _, candidate -> "successor:${candidate.uid}" },
                    ) { index, candidate ->
                        val isSelected = candidate.uid == validSelectedUid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        HomeOrange.copy(alpha = 0.12f)
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .clickable(
                                    enabled = !isSubmitting,
                                    role = Role.RadioButton,
                                    onClick = { selectedUid = candidate.uid },
                                )
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = if (isSubmitting) null else {
                                    { selectedUid = candidate.uid }
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = HomeOrange,
                                    unselectedColor = GroupInfoMutedText,
                                ),
                            )
                            KuyUserAvatar(
                                name = candidate.displayName,
                                size = 32.dp,
                                fontSize = 12.sp,
                                photoUrl = candidate.photoUrl.ifBlank { null },
                                backgroundColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                Text(
                                    text = candidate.displayName,
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (candidate.role == CommunityMemberRole.ADMIN) {
                                    Text(
                                        text = CommunityMemberRole.ADMIN.localizedLabel(strings),
                                        color = GroupAdminBadgeAccent,
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = GroupInfoCancelColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canConfirm,
                onClick = { onConfirmTransferAndExit(validSelectedUid) },
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = GroupInfoDeleteRed,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = chatStrings.transferAndExitButton,
                        color = if (canConfirm) {
                            GroupInfoDeleteRed
                        } else {
                            GroupInfoMutedText.copy(alpha = 0.45f)
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
    )
}

@Composable
private fun CommunityErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chatStrings = LocalAppStrings.current.chat
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = GroupInfoErrorBannerBg,
        border = BorderStroke(0.8.dp, KuyError.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = message,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = chatStrings.dismissErrorDesc,
                    tint = KuyError,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun RenameCommunityDialog(
    initialName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val language = LocalAppLanguage.current
    var draftName by rememberSaveable(initialName) { mutableStateOf(initialName) }
    val validationError = remember(draftName, language) {
        validateCommunityRename(draftName, language = language)
    }
    val hasChanged = remember(draftName, initialName) { draftName.trim() != initialName.trim() }
    val canSave = !isSubmitting && validationError == null && hasChanged

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GroupInfoSurfaceBg,
        titleContentColor = Color.White,
        textContentColor = HomeText,
        title = {
            Text(
                text = chatStrings.renameCommunityDialogTitle,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HomeNavy)
                        .border(
                            width = 1.dp,
                            color = if (validationError != null) {
                                KuyError.copy(alpha = 0.7f)
                            } else {
                                GroupInfoBorderColor
                            },
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = GroupInfoMutedText,
                        modifier = Modifier.size(18.dp),
                    )
                    BasicTextField(
                        value = draftName,
                        onValueChange = { next ->
                            draftName = if (next.length <= COMMUNITY_NAME_MAX_LENGTH) {
                                next
                            } else {
                                next.take(COMMUNITY_NAME_MAX_LENGTH)
                            }
                        },
                        enabled = !isSubmitting,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(HomeOrange),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (draftName.isEmpty()) {
                                    Text(
                                        text = chatStrings.communityNamePlaceholder,
                                        color = GroupInfoMutedText.copy(alpha = 0.75f),
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${draftName.trim().length}/$COMMUNITY_NAME_MAX_LENGTH",
                        color = GroupInfoMutedText,
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = GroupInfoCancelColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { onConfirm(draftName.trim()) },
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = strings.common.save,
                        color = if (canSave) HomeOrange else GroupInfoMutedText.copy(alpha = 0.45f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
    )
}

/**
 * Sub-layar **Tambah Anggota** yang seragam dengan `CreateCommunityScreen`:
 * hanya menampilkan kontak yang belum bergabung di komunitas serta dilengkapi
 * saklar `"Bagikan riwayat chat sebelumnya"` (default OFF demi privasi).
 */
@Composable
internal fun AddCommunityMembersOverlay(
    availableContacts: List<FollowingFriend>,
    currentParticipantIds: List<String>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onConfirmAdd: (List<FollowingFriend>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedIds: List<String> = emptyList(),
    initialSharePreviousHistory: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    var memberQuery by rememberSaveable { mutableStateOf("") }
    var selectedIds by rememberSaveable { mutableStateOf(initialSelectedIds) }
    var sharePreviousHistory by rememberSaveable { mutableStateOf(initialSharePreviousHistory) }

    val addableContacts = remember(availableContacts, currentParticipantIds) {
        filterAddableCommunityContacts(
            allContacts = availableContacts,
            currentParticipantIds = currentParticipantIds,
        )
    }
    val addableByUid = remember(addableContacts) {
        addableContacts.associateBy { it.uid }
    }
    val activeSelectedIds = remember(selectedIds, addableByUid) {
        selectedIds.filter { it in addableByUid }
    }
    val selectedIdSet = remember(activeSelectedIds) { activeSelectedIds.toSet() }
    val selectedMembers = remember(activeSelectedIds, addableByUid) {
        activeSelectedIds.mapNotNull { addableByUid[it] }
    }
    val filteredContacts = remember(addableContacts, memberQuery) {
        filterChatContacts(addableContacts, memberQuery)
    }
    val canSubmit = !isSubmitting && selectedMembers.isNotEmpty()

    val toggleSelection: (FollowingFriend) -> Unit = { contact ->
        if (!isSubmitting) {
            selectedIds = if (contact.uid in selectedIdSet) {
                activeSelectedIds.filterNot { it == contact.uid }
            } else {
                activeSelectedIds + contact.uid
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header Top Bar: Batal (kiri) | Tambah anggota / X dipilih (tengah) | Tambah (kanan)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = !isSubmitting,
                        role = Role.Button,
                        onClick = onCancel,
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = if (isSubmitting) {
                        GroupInfoMutedText.copy(alpha = 0.45f)
                    } else {
                        GroupInfoCancelColor
                    },
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 84.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = chatStrings.addMembersSubtitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = chatStrings.selectedCount(selectedMembers.size),
                    color = GroupInfoMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = canSubmit,
                        role = Role.Button,
                        onClick = { onConfirmAdd(selectedMembers, sharePreviousHistory) },
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = chatStrings.addButton,
                        color = if (canSubmit) HomeOrange else GroupInfoMutedText.copy(alpha = 0.45f),
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)

        // Input pill pencarian gelap + toggle bagikan riwayat chat sebelumnya
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(GroupInfoSurfaceBg)
                    .border(0.8.dp, GroupInfoBorderColor, CircleShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = GroupInfoMutedText,
                    modifier = Modifier.size(18.dp),
                )
                BasicTextField(
                    value = memberQuery,
                    onValueChange = { memberQuery = it },
                    enabled = !isSubmitting,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                    ),
                    cursorBrush = SolidColor(HomeOrange),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (memberQuery.isEmpty()) {
                                Text(
                                    text = chatStrings.searchMembersPlaceholder,
                                    color = GroupInfoMutedText.copy(alpha = 0.8f),
                                    fontFamily = Poppins,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                if (memberQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable(
                                enabled = !isSubmitting,
                                role = Role.Button,
                                onClickLabel = chatStrings.clearSearchDesc,
                                onClick = { memberQuery = "" },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = chatStrings.clearSearchDesc,
                            tint = GroupInfoMutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Saklar "Bagikan riwayat chat sebelumnya" (default OFF demi privasi)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = GroupInfoSurfaceBg,
                border = BorderStroke(0.8.dp, GroupInfoBorderColor),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = !isSubmitting,
                            role = Role.Switch,
                            onClick = { sharePreviousHistory = !sharePreviousHistory },
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = chatStrings.sharePreviousHistoryTitle,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (sharePreviousHistory) {
                                chatStrings.sharePreviousHistoryOnSubtitle
                            } else {
                                chatStrings.sharePreviousHistoryOffSubtitle
                            },
                            color = GroupInfoMutedText,
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                        )
                    }
                    Switch(
                        checked = sharePreviousHistory,
                        onCheckedChange = { checked ->
                            if (!isSubmitting) {
                                sharePreviousHistory = checked
                            }
                        },
                        enabled = !isSubmitting,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = HomeOrange,
                            uncheckedThumbColor = GroupInfoCancelColor,
                            uncheckedTrackColor = HomeNavy,
                            uncheckedBorderColor = GroupInfoBorderColor,
                        ),
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = KuyError,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        // Baris chip anggota terpilih
        if (selectedMembers.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(
                    items = selectedMembers,
                    key = { _, member -> "add_member_chip:${member.uid}" },
                ) { index, member ->
                    val shortName = remember(member.displayName) {
                        member.displayName.trim().substringBefore(' ').ifEmpty { member.displayName }
                    }
                    Surface(
                        onClick = { toggleSelection(member) },
                        enabled = !isSubmitting,
                        shape = CircleShape,
                        color = GroupInfoSurfaceBg,
                        border = BorderStroke(0.8.dp, HomeOrange.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                start = 5.dp,
                                end = 8.dp,
                                top = 4.dp,
                                bottom = 4.dp,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            KuyUserAvatar(
                                name = member.displayName,
                                size = 22.dp,
                                fontSize = 10.sp,
                                photoUrl = member.photoUrl?.takeIf { it.isNotBlank() },
                                backgroundColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                            )
                            Text(
                                text = shortName,
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 120.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = chatStrings.removeSelectedMemberDesc(member.displayName),
                                tint = GroupInfoMutedText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.6.dp, color = GroupInfoHairline)

        // Daftar kontak yang belum bergabung
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            when {
                addableContacts.isEmpty() -> item(key = "all_joined_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = GroupInfoMutedText.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = chatStrings.allContactsAlreadyJoinedMessage,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                filteredContacts.isEmpty() -> item(key = "add_member_search_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonSearch,
                            contentDescription = null,
                            tint = GroupInfoMutedText.copy(alpha = 0.7f),
                            modifier = Modifier.size(38.dp),
                        )
                        Text(
                            text = chatStrings.contactsNotFoundTitle,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = chatStrings.contactsNotFoundSubtitle(memberQuery.trim()),
                            color = GroupInfoMutedText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = { memberQuery = "" }) {
                            Text(
                                text = chatStrings.resetSearchButton,
                                color = HomeOrange,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                else -> itemsIndexed(
                    items = filteredContacts,
                    key = { _, contact -> "addable_contact:${contact.uid}" },
                ) { index, contact ->
                    val isSelected = contact.uid in selectedIdSet
                    val handleText = remember(contact.username) {
                        contact.username.trim().takeIf { it.isNotEmpty() }
                            ?.let { formatUsernameHandle(it) }
                            .orEmpty()
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled = !isSubmitting,
                                role = Role.Button,
                                onClick = { toggleSelection(contact) },
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KuyUserAvatar(
                            name = contact.displayName,
                            size = 44.dp,
                            fontSize = 16.sp,
                            photoUrl = contact.photoUrl?.takeIf { it.isNotBlank() },
                            backgroundColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = contact.displayName,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (handleText.isNotEmpty()) {
                                Text(
                                    text = handleText,
                                    color = GroupInfoMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) HomeOrange else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) HomeOrange else GroupInfoMutedText,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = chatStrings.selectedBadgeDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PreviewGroupParticipants = listOf(
    "u_creator",
    "u_admin_1",
    "u_admin_2",
    "u_dina",
    "u_evan",
    "u_farah",
    "u_gilang",
    "u_hana",
    "u_indra",
)
private val PreviewGroupParticipantNames = listOf(
    "Budi Siregar",
    "Raka Pratama",
    "Nadia Kusuma",
    "Dina Lestari",
    "Evan Pratama",
    "Farah Amalia",
    "Gilang Saputra",
    "Hana Putri",
    "Indra Wijaya",
)
private val PreviewGroupAdmins = listOf("u_creator", "u_admin_1", "u_admin_2")
private val PreviewGroupLiveProfiles = mapOf(
    "u_creator" to LiveAuthorProfile("u_creator", "Budi Siregar", username = "budi_lari"),
    "u_admin_1" to LiveAuthorProfile("u_admin_1", "Raka Pratama", username = "raka.gym"),
    "u_admin_2" to LiveAuthorProfile("u_admin_2", "Nadia Kusuma", username = "nadia_fit"),
    "u_dina" to LiveAuthorProfile("u_dina", "Dina Lestari", username = "dina.yoga"),
    "u_evan" to LiveAuthorProfile("u_evan", "Evan Pratama", username = "evan_basket"),
    "u_farah" to LiveAuthorProfile("u_farah", "Farah Amalia", username = "farah_run"),
    "u_gilang" to LiveAuthorProfile("u_gilang", "Gilang Saputra", username = "gilang.gowes"),
    "u_hana" to LiveAuthorProfile("u_hana", "Hana Putri", username = "hana_pilates"),
    "u_indra" to LiveAuthorProfile("u_indra", "Indra Wijaya", username = "indra_swim"),
)
private val PreviewGroupContacts = listOf(
    FollowingFriend(uid = "u_dina", displayName = "Dina Lestari", username = "dina.yoga"),
    FollowingFriend(uid = "u_sari", displayName = "Sari Wijaya", username = "sari_run"),
    FollowingFriend(uid = "u_kevin", displayName = "Kevin Santoso", username = "kevin.fit"),
    FollowingFriend(uid = "u_maya", displayName = "Maya Sari", username = "maya_walk"),
)

@Preview(name = "Info Komunitas (Creator — ID)", showBackground = true, widthDp = 393, heightDp = 1120)
@Composable
private fun GroupInfoCreatorPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_creator",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Community Info (Creator — EN)", showBackground = true, widthDp = 393, heightDp = 1120)
@Composable
private fun GroupInfoCreatorEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_creator",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Info Komunitas (Admin Non-Creator — ID)", showBackground = true, widthDp = 393, heightDp = 1040)
@Composable
private fun GroupInfoAdminPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_admin_1",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Info Komunitas (Anggota — ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoMemberPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_dina",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Info Komunitas (Mantan Anggota — ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoFormerMemberPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_mantan_anggota",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Community Info (Former Member — EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoFormerMemberEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = PreviewGroupAdmins,
            createdBy = "u_creator",
            ownerId = "u_creator",
            currentUserId = "u_mantan_anggota",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
            onMemberProfileClick = { _, _ -> },
        )
    }
}

@Preview(name = "Tambah Anggota Komunitas (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun AddCommunityMembersPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AddCommunityMembersOverlay(
            availableContacts = PreviewGroupContacts,
            currentParticipantIds = PreviewGroupParticipants,
            isSubmitting = false,
            errorMessage = null,
            onCancel = {},
            onConfirmAdd = { _, _ -> },
            initialSelectedIds = listOf("u_sari", "u_kevin"),
        )
    }
}

@Preview(name = "Add Community Members (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun AddCommunityMembersEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AddCommunityMembersOverlay(
            availableContacts = PreviewGroupContacts,
            currentParticipantIds = PreviewGroupParticipants,
            isSubmitting = false,
            errorMessage = null,
            onCancel = {},
            onConfirmAdd = { _, _ -> },
            initialSelectedIds = listOf("u_sari", "u_kevin"),
        )
    }
}
