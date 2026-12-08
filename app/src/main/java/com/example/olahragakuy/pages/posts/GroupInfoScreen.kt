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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import java.util.Locale

private val GroupInfoSurfaceBg = Color(0xFF13263B)
private val GroupInfoBorderColor = Color.White.copy(alpha = 0.12f)
private val GroupInfoMutedText = Color(0xFF8FA6C0)
private val GroupInfoCancelColor = Color(0xFFCBD5E1)
private val GroupInfoHairline = Color.White.copy(alpha = 0.08f)
private val GroupInfoExitRed = Color(0xFFF87171)
private val GroupInfoDeleteRed = Color(0xFFEF4444)
private val GroupInfoErrorBannerBg = Color(0xFF3A1A22)
private val GroupInfoAvatarBg = Color(0xFFE05A47)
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
)

/**
 * Menyusun daftar anggota komunitas untuk ditampilkan di Info Komunitas:
 * - Menghitung admin efektif memakai [resolveEffectiveGroupAdminIds].
 * - Menghidrasi `displayName`, `username`, dan `photoUrl` dari [liveProfiles] dengan fallback
 *   [participantNames].
 * - Mengurutkan: akun aktif paling atas → Admin lain (alfabetis) → anggota biasa (alfabetis).
 */
fun buildCommunityMemberRows(
    participantIds: List<String>,
    participantNames: List<String>,
    adminIds: List<String>,
    createdBy: String,
    currentUserId: String,
    liveProfiles: Map<String, LiveAuthorProfile>,
): List<CommunityMemberUiModel> {
    val cleanCurrentUid = currentUserId.trim()
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return emptyList()

    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = adminIds,
        createdBy = createdBy,
    ).toSet()

    val hasExactPositionalNames = participantNames.size == participantIds.size

    return cleanParticipants
        .mapIndexed { cleanIndex, uid ->
            val fallbackRawName = if (hasExactPositionalNames) {
                val rawIndex = participantIds.indexOfFirst { it.trim() == uid }
                participantNames.getOrNull(rawIndex)
            } else {
                participantNames.getOrNull(cleanIndex)
            }
                ?.trim()
                ?.takeIf { it.isNotEmpty() && !it.equals("Anda", ignoreCase = true) }

            val live = liveProfiles[uid]
            val resolvedName = live?.displayName?.trim()?.takeIf { it.isNotEmpty() }
                ?: fallbackRawName
                ?: "Pengguna"
            val resolvedUsername = live?.username?.trim().orEmpty()
            val resolvedPhotoUrl = live?.photoUrl?.trim().orEmpty()

            CommunityMemberUiModel(
                uid = uid,
                displayName = resolvedName,
                username = resolvedUsername,
                photoUrl = resolvedPhotoUrl,
                isAdmin = uid in effectiveAdminIds,
                isCurrentUser = uid == cleanCurrentUid,
            )
        }
        .sortedWith(
            compareByDescending<CommunityMemberUiModel> { it.isCurrentUser }
                .thenByDescending { it.isAdmin }
                .thenBy { it.displayName.lowercase(Locale.ROOT) },
        )
}

/**
 * Halaman **Info Komunitas** bergaya WhatsApp modern di atas tema gelap OlahragaKuy:
 * - Header foto komunitas (Admin dapat mengganti foto via Cloudinary) & ganti nama (Admin).
 * - Daftar anggota lengkap dengan badge `"Admin"`, tombol `"Tambah anggota"` (Admin),
 *   dan aksi *kick* anggota lain (Admin).
 * - Aksi `"Keluar dari komunitas"` (semua anggota) & `"Hapus komunitas"` (khusus Admin).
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
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    val cleanCurrentUid = remember(currentUserId) { currentUserId.trim() }
    val cleanParticipantIds = remember(participantIds) { sanitizeChatParticipantIds(participantIds) }
    val isCurrentUserActiveMember = remember(cleanCurrentUid, cleanParticipantIds) {
        isValidChatUserUid(cleanCurrentUid) && cleanCurrentUid in cleanParticipantIds
    }
    val effectiveAdminIds = remember(cleanParticipantIds, adminIds, createdBy) {
        resolveEffectiveGroupAdminIds(
            participantIds = cleanParticipantIds,
            adminIds = adminIds,
            createdBy = createdBy,
        )
    }
    val canAdminManage = remember(
        isCurrentUserActiveMember,
        cleanCurrentUid,
        cleanParticipantIds,
        adminIds,
        createdBy,
    ) {
        isCurrentUserActiveMember && isUserGroupAdmin(
            userId = cleanCurrentUid,
            participantIds = cleanParticipantIds,
            adminIds = adminIds,
            createdBy = createdBy,
        )
    }
    val memberRows = remember(
        participantIds,
        participantNames,
        adminIds,
        createdBy,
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
        )
    }

    var showAddMembers by rememberSaveable(roomId) { mutableStateOf(false) }
    var showRenameDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var kickTarget by remember(roomId) { mutableStateOf<CommunityMemberUiModel?>(null) }
    var showExitDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var showSelfDeleteArchiveDialog by rememberSaveable(roomId) { mutableStateOf(false) }
    var isBusy by remember(roomId) { mutableStateOf(false) }
    var isUploadingPhoto by remember(roomId) { mutableStateOf(false) }
    var errorMessage by remember(roomId) { mutableStateOf<String?>(null) }
    var addMembersError by remember(roomId) { mutableStateOf<String?>(null) }

    val photoPickerLauncher = if (isPreview) {
        null
    } else {
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { selectedUri ->
            if (selectedUri == null || isUploadingPhoto || isBusy) return@rememberLauncherForActivityResult
            isUploadingPhoto = true
            errorMessage = null
            GroupManagementRepository.uploadCommunityPhoto(
                context = context,
                uri = selectedUri,
                onSuccess = { uploadedUrl ->
                    GroupManagementRepository.updateCommunityPhoto(
                        roomId = roomId,
                        actorUid = currentUserId,
                        photoUrl = uploadedUrl,
                        onSuccess = {
                            isUploadingPhoto = false
                            Toast.makeText(
                                context,
                                "Foto komunitas diperbarui",
                                Toast.LENGTH_SHORT,
                            ).show()
                            onCommunityMutated("Foto komunitas diperbarui")
                        },
                        onError = { err ->
                            isUploadingPhoto = false
                            errorMessage = err
                        },
                    )
                },
                onError = { err ->
                    isUploadingPhoto = false
                    errorMessage = err
                },
                onWaiting = {
                    Toast.makeText(
                        context,
                        "Menunggu koneksi untuk mengunggah foto...",
                        Toast.LENGTH_SHORT,
                    ).show()
                },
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

    if (canAdminManage && showAddMembers) {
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
            onConfirmAdd = { selectedFriends ->
                if (isBusy) return@AddCommunityMembersOverlay
                if (isPreview) {
                    showAddMembers = false
                    onCommunityMutated("${selectedFriends.size} anggota ditambahkan")
                    return@AddCommunityMembersOverlay
                }
                isBusy = true
                addMembersError = null
                GroupManagementRepository.addCommunityMembers(
                    roomId = roomId,
                    actorUid = currentUserId,
                    membersToAdd = selectedFriends,
                    onSuccess = {
                        isBusy = false
                        showAddMembers = false
                        val msg = if (selectedFriends.size == 1) {
                            "${selectedFriends.first().displayName} ditambahkan ke komunitas"
                        } else {
                            "${selectedFriends.size} anggota ditambahkan ke komunitas"
                        }
                        onCommunityMutated(msg)
                    },
                    onError = { err ->
                        isBusy = false
                        addMembersError = err
                    },
                )
            },
            modifier = modifier,
        )
        return
    }

    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = "Info Komunitas",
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
                                        onClickLabel = "Ubah foto komunitas",
                                        onClick = launchPhotoPicker,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        KuyUserAvatar(
                            name = communityName.ifBlank { "K" },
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
                                    contentDescription = "Ubah foto komunitas",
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
                                text = if (isUploadingPhoto) "Mengunggah foto..." else "Ubah foto",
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
                                        onClickLabel = "Ganti nama komunitas",
                                        onClick = { showRenameDialog = true },
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = communityName.ifBlank { "Komunitas" },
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
                                contentDescription = "Ganti nama komunitas",
                                tint = HomeOrange,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Komunitas · ${memberRows.size} anggota",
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
                                    text = "Kamu bukan lagi anggota komunitas ini",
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
                    text = "${memberRows.size} anggota",
                    color = GroupInfoMutedText,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                )
            }

            // 4. Baris "Tambah anggota" (Khusus Admin Aktif)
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
                                text = "Tambah anggota",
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

            // 5. Daftar Anggota
            itemsIndexed(
                items = memberRows,
                key = { _, member -> "community_member:${member.uid}" },
            ) { index, member ->
                CommunityMemberRow(
                    member = member,
                    avatarColor = GroupMemberAvatarPalette[index.mod(GroupMemberAvatarPalette.size)],
                    canKick = canAdminManage && !member.isCurrentUser,
                    actionEnabled = !isBusy && !isUploadingPhoto,
                    onKickClick = { kickTarget = member },
                )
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
                                onClick = { showExitDialog = true },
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
                            text = "Keluar dari komunitas",
                            color = GroupInfoExitRed,
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }

                if (canAdminManage) {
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
                                    text = "Hapus komunitas",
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
                            text = "Hapus komunitas",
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

    // Dialog 1: Ganti Nama Komunitas (Khusus Admin Aktif)
    if (canAdminManage && showRenameDialog) {
        RenameCommunityDialog(
            initialName = communityName,
            isSubmitting = isBusy,
            onDismiss = { if (!isBusy) showRenameDialog = false },
            onConfirm = { newName ->
                if (isBusy) return@RenameCommunityDialog
                if (isPreview) {
                    showRenameDialog = false
                    onCommunityMutated("Nama komunitas diperbarui")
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
                        onCommunityMutated("Nama komunitas diperbarui")
                    },
                    onError = { err ->
                        isBusy = false
                        showRenameDialog = false
                        errorMessage = err
                    },
                )
            },
        )
    }

    // Dialog 2: Konfirmasi Keluarkan Anggota (Kick, Khusus Admin Aktif)
    if (canAdminManage) {
        kickTarget?.let { target ->
            AlertDialog(
                onDismissRequest = { if (!isBusy) kickTarget = null },
                containerColor = GroupInfoSurfaceBg,
                titleContentColor = Color.White,
                textContentColor = HomeText,
                title = {
                    Text(
                        text = "Keluarkan ${target.displayName}?",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                },
                text = {
                    Text(
                        text = "Anggota ini akan dikeluarkan dari komunitas dan tidak lagi dapat mengirim atau menerima pesan di sini.",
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
                            text = "Batal",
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
                                onCommunityMutated("${target.displayName} dikeluarkan dari komunitas")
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
                                    onCommunityMutated("${target.displayName} dikeluarkan dari komunitas")
                                },
                                onError = { err ->
                                    isBusy = false
                                    kickTarget = null
                                    errorMessage = err
                                },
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
                                text = "Keluarkan",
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

    // Dialog 3: Konfirmasi Keluar Komunitas (Exit, Khusus Anggota Aktif)
    if (isCurrentUserActiveMember && showExitDialog) {
        val exitMessage = when {
            memberRows.size <= 1 ->
                "Kamu adalah satu-satunya anggota tersisa. Keluar akan menghapus komunitas ini secara permanen."
            canAdminManage && effectiveAdminIds.size <= 1 ->
                "Kamu adalah satu-satunya Admin. Saat kamu keluar, anggota berikutnya akan otomatis dipromosikan menjadi Admin baru. Kamu tetap bisa membaca chat sebelumnya, tetapi tidak dapat mengirim pesan lagi."
            else ->
                "Kamu akan keluar dari komunitas ini. Kamu tetap bisa membaca chat sebelumnya, tetapi tidak lagi menerima atau dapat mengirim pesan baru."
        }
        AlertDialog(
            onDismissRequest = { if (!isBusy) showExitDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = "Keluar dari komunitas?",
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
                        text = "Batal",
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
                                onExitedOrDeleted("Komunitas dihapus karena tidak ada anggota tersisa")
                            } else {
                                (onExitedToArchive ?: onExitedOrDeleted).invoke("Berhasil keluar dari komunitas")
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
                                when (plan) {
                                    GroupExitPlan.DeleteGroup ->
                                        onExitedOrDeleted("Komunitas dihapus karena tidak ada anggota tersisa")
                                    is GroupExitPlan.UpdateRemaining ->
                                        (onExitedToArchive ?: onExitedOrDeleted).invoke("Berhasil keluar dari komunitas")
                                }
                            },
                            onError = { err ->
                                isBusy = false
                                showExitDialog = false
                                errorMessage = err
                            },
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
                            text = "Keluar",
                            color = GroupInfoDeleteRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
        )
    }

    // Dialog 4: Konfirmasi Hapus Komunitas Permanen (Khusus Admin Aktif)
    if (canAdminManage && showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) showDeleteDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = "Hapus komunitas \"${communityName.ifBlank { "Komunitas" }}\"?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = "Komunitas ini akan dihapus permanen untuk seluruh anggota dan tindakan ini tidak dapat dibatalkan.",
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
                        text = "Batal",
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
                            onExitedOrDeleted("Komunitas berhasil dihapus")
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
                                onExitedOrDeleted("Komunitas berhasil dihapus")
                            },
                            onError = { err ->
                                isBusy = false
                                showDeleteDialog = false
                                errorMessage = err
                            },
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
                            text = "Hapus",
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
        val safeCommunityName = communityName.ifBlank { "Komunitas" }
        AlertDialog(
            onDismissRequest = { if (!isBusy) showSelfDeleteArchiveDialog = false },
            containerColor = GroupInfoSurfaceBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = "Hapus komunitas dari chat?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = "Komunitas \"$safeCommunityName\" hanya akan dihapus dari daftar chat akunmu. Komunitas dan riwayat pesan di akun anggota lain tidak akan terhapus.",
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
                        text = "Batal",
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
                            onExitedOrDeleted("Komunitas dihapus dari daftar chatmu")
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
                                onExitedOrDeleted("Komunitas dihapus dari daftar chatmu")
                            },
                            onError = { err ->
                                isBusy = false
                                showSelfDeleteArchiveDialog = false
                                errorMessage = err
                            },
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
                            text = "Hapus",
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
private fun CommunityMemberRow(
    member: CommunityMemberUiModel,
    avatarColor: Color,
    canKick: Boolean,
    actionEnabled: Boolean,
    onKickClick: () -> Unit,
) {
    val displayTitle = if (member.isCurrentUser) {
        "${member.displayName} (Anda)"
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (member.isAdmin) {
                    Surface(
                        shape = CircleShape,
                        color = HomeOrange.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, HomeOrange.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "Admin",
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
                if (canKick) {
                    IconButton(
                        onClick = onKickClick,
                        enabled = actionEnabled,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonRemove,
                            contentDescription = "Keluarkan ${member.displayName}",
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

@Composable
private fun CommunityErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    contentDescription = "Tutup pesan error",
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
    var draftName by rememberSaveable(initialName) { mutableStateOf(initialName) }
    val validationError = remember(draftName) { validateCommunityRename(draftName) }
    val hasChanged = remember(draftName, initialName) { draftName.trim() != initialName.trim() }
    val canSave = !isSubmitting && validationError == null && hasChanged

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GroupInfoSurfaceBg,
        titleContentColor = Color.White,
        textContentColor = HomeText,
        title = {
            Text(
                text = "Ganti nama komunitas",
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
                                        text = "Nama komunitas",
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
                    text = "Batal",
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
                        text = "Simpan",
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
 * hanya menampilkan kontak yang belum bergabung di komunitas.
 */
@Composable
internal fun AddCommunityMembersOverlay(
    availableContacts: List<FollowingFriend>,
    currentParticipantIds: List<String>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onConfirmAdd: (List<FollowingFriend>) -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedIds: List<String> = emptyList(),
) {
    var memberQuery by rememberSaveable { mutableStateOf("") }
    var selectedIds by rememberSaveable { mutableStateOf(initialSelectedIds) }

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
                    text = "Batal",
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
                    text = "Tambah anggota",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${selectedMembers.size} dipilih",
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
                        onClick = { onConfirmAdd(selectedMembers) },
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
                        text = "Tambah",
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

        // Input pill pencarian gelap "Cari anggota"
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
                                    text = "Cari anggota",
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
                                onClickLabel = "Hapus pencarian",
                                onClick = { memberQuery = "" },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = GroupInfoMutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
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
                            modifier = Modifier.padding(start = 5.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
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
                                contentDescription = "Hapus ${member.displayName}",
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
                            text = "Semua kontak sudah tergabung di komunitas ini.",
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
                            text = "Kontak tidak ditemukan",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Tidak ada pengguna yang cocok dengan \"${memberQuery.trim()}\".",
                            color = GroupInfoMutedText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = { memberQuery = "" }) {
                            Text(
                                text = "Reset pencarian",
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
                                    contentDescription = "Terpilih",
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

private val PreviewGroupParticipants = listOf("u_admin", "u_dina", "u_evan")
private val PreviewGroupParticipantNames = listOf("Budi Siregar", "Dina Lestari", "Evan Pratama")
private val PreviewGroupLiveProfiles = mapOf(
    "u_admin" to LiveAuthorProfile("u_admin", "Budi Siregar", username = "budi_lari"),
    "u_dina" to LiveAuthorProfile("u_dina", "Dina Lestari", username = "dina.yoga"),
    "u_evan" to LiveAuthorProfile("u_evan", "Evan Pratama", username = "evan_basket"),
    "u_nadia" to LiveAuthorProfile("u_nadia", "Nadia Kusuma", username = "nadia_fit"),
    "u_raka" to LiveAuthorProfile("u_raka", "Raka Pratama", username = "raka.gym"),
)
private val PreviewGroupContacts = listOf(
    FollowingFriend(uid = "u_dina", displayName = "Dina Lestari", username = "dina.yoga"),
    FollowingFriend(uid = "u_nadia", displayName = "Nadia Kusuma", username = "nadia_fit"),
    FollowingFriend(uid = "u_raka", displayName = "Raka Pratama", username = "raka.gym"),
    FollowingFriend(uid = "u_sari", displayName = "Sari Wijaya", username = "sari_run"),
)

@Preview(name = "Info Komunitas (Admin)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoAdminPreview() {
    OlahragaKuyTheme {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = listOf("u_admin"),
            createdBy = "u_admin",
            currentUserId = "u_admin",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
        )
    }
}

@Preview(name = "Info Komunitas (Anggota)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoMemberPreview() {
    OlahragaKuyTheme {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = listOf("u_admin"),
            createdBy = "u_admin",
            currentUserId = "u_dina",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
        )
    }
}

@Preview(name = "Info Komunitas (Mantan Anggota)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun GroupInfoFormerMemberPreview() {
    OlahragaKuyTheme {
        GroupInfoScreen(
            roomId = "group_lari_pagi",
            communityName = "Lari Pagi Medan",
            communityPhotoUrl = "",
            participantIds = PreviewGroupParticipants,
            participantNames = PreviewGroupParticipantNames,
            adminIds = listOf("u_admin"),
            createdBy = "u_admin",
            currentUserId = "u_mantan_anggota",
            liveProfiles = PreviewGroupLiveProfiles,
            availableContacts = PreviewGroupContacts,
            onBack = {},
            onExitedOrDeleted = {},
        )
    }
}

@Preview(name = "Tambah Anggota Komunitas", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun AddCommunityMembersPreview() {
    OlahragaKuyTheme {
        AddCommunityMembersOverlay(
            availableContacts = PreviewGroupContacts,
            currentParticipantIds = PreviewGroupParticipants,
            isSubmitting = false,
            errorMessage = null,
            onCancel = {},
            onConfirmAdd = {},
            initialSelectedIds = listOf("u_nadia", "u_raka"),
        )
    }
}
