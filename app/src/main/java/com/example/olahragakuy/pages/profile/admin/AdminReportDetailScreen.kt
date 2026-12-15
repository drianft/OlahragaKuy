package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminDialogSurface
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteChevron
import com.example.olahragakuy.ui.components.AdminSuiteConfirmCard
import com.example.olahragakuy.ui.components.AdminSuiteListItemContainer
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
import com.example.olahragakuy.ui.components.AdminWarningContent
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.PostImageCarousel
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

internal enum class ReportActionOverlay {
    NONE,
    ACTION_MENU,
    CONFIRM_DELETE,
    WARNING_FORM,
}

private fun AdminReportType.toDetailBadgeTone(): AdminBadgeTone = when (this) {
    AdminReportType.POST -> AdminBadgeTone.NEUTRAL_INFO
    AdminReportType.COMMENT -> AdminBadgeTone.PENDING_WARNING
    AdminReportType.LOCATION -> AdminBadgeTone.APPROVED_SUCCESS
    AdminReportType.ACCOUNT -> AdminBadgeTone.REJECTED_DANGER
}

/**
 * Halaman Detail Laporan Admin beserta overlay Tindakan, Hapus Postingan, dan Notifikasi Warning.
 * Mendukung hidrasi read-only multi-foto (`imageUrls`) dari `posts/{postDocumentId}` dengan fallback
 * aman ke `thumbnailUrl`, serta dirender dengan bahasa desain dark-navy modern Admin Suite.
 */
@Composable
fun AdminReportDetailScreen(
    report: AdminReportItem,
    onBack: () -> Unit,
    onIgnore: (AdminReportItem) -> Unit,
    onDeletePost: (AdminReportItem) -> Unit,
    onSendWarning: (report: AdminReportItem, title: String, description: String) -> Unit,
    modifier: Modifier = Modifier,
    actionBusy: Boolean = false,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val reportStrings = strings.adminReport
    val displayReportDate = if (report.createdAtMillis > 0L) {
        formatReportDateIndonesian(report.createdAtMillis, language)
    } else {
        report.reportDate
    }
    val localizedCategory = reportStrings.localizeReportCategory(report.reportCategory)

    val initialImageUrls = remember(report.id, report.imageUrls, report.thumbnailUrl) {
        resolveNormalizedImageUrls(
            rawImageUrls = report.imageUrls,
            fallbackThumbnailUrl = report.thumbnailUrl.orEmpty(),
        )
    }
    var hydratedImageUrls by remember(report.id, initialImageUrls) {
        mutableStateOf(initialImageUrls)
    }

    LaunchedEffect(report.id, report.postDocumentId, report.thumbnailUrl, initialImageUrls) {
        if (isPreview) return@LaunchedEffect
        val postId = report.postDocumentId?.trim().orEmpty()
        if (postId.isNotEmpty() && initialImageUrls.size <= 1) {
            fetchReportedPostImageUrls(
                postDocumentId = postId,
                fallbackThumbnailUrl = report.thumbnailUrl.orEmpty(),
                onResult = { fetchedUrls ->
                    if (fetchedUrls.isNotEmpty()) {
                        hydratedImageUrls = fetchedUrls
                    }
                },
            )
        }
    }

    var activeOverlay by remember(report.id) { mutableStateOf(ReportActionOverlay.NONE) }
    var warningTitle by remember(report.id) { mutableStateOf(reportStrings.defaultWarningTitle) }
    var warningDescription by remember(report.id) { mutableStateOf("") }

    BackHandler {
        if (actionBusy) return@BackHandler
        if (activeOverlay != ReportActionOverlay.NONE) {
            activeOverlay = ReportActionOverlay.NONE
        } else {
            onBack()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                KuySubScreenTopBar(
                    title = reportStrings.detailReportTitle,
                    onBackClick = { if (!actionBusy) onBack() },
                    backEnabled = !actionBusy,
                    containerColor = HomeNavy,
                    showDivider = true,
                )

                // Konten utama scrollable
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Kartu cuplikan konten / postingan yang dilaporkan (mendukung multi-foto)
                    ReportedPostPreviewCard(
                        report = report,
                        imageUrls = hydratedImageUrls,
                    )

                    // Panel rincian laporan gelap tonal
                    AdminSuiteListItemContainer(
                        containerColor = AdminSurfaceTonal,
                        borderColor = AdminSubtleBorder,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = reportStrings.detailReportTitle,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            AdminSuiteBadgePill(
                                text = report.type.localizedLabel(strings),
                                tone = report.type.toDetailBadgeTone(),
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(12.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReporter,
                            value = report.reporterUsername,
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReportDate,
                            value = displayReportDate,
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReportCategory,
                            value = localizedCategory,
                            valueBadgeTone = AdminBadgeTone.PENDING_WARNING,
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelDescription,
                            value = report.reportDescription,
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                }

                // Bilah tombol aksi bawah: Abaikan (tonal sekunder) & Tindakan (HomeOrange primer)
                AdminSuiteSectionDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HomeNavy)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        enabled = !actionBusy,
                        onClick = { onIgnore(report) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AdminSubtleBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AdminSurfaceTonal,
                            contentColor = HomeText,
                            disabledContainerColor = AdminSurfaceTonal.copy(alpha = 0.5f),
                            disabledContentColor = AdminMutedText,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text(
                            text = reportStrings.ignoreButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        enabled = !actionBusy,
                        onClick = { activeOverlay = ReportActionOverlay.ACTION_MENU },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                            disabledContainerColor = HomeOrange.copy(alpha = 0.4f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text(
                            text = reportStrings.takeActionButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Scrim gelap saat overlay aktif atau proses Firestore sedang berjalan
            AnimatedVisibility(
                visible = activeOverlay != ReportActionOverlay.NONE || actionBusy,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.64f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { if (!actionBusy) activeOverlay = ReportActionOverlay.NONE },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (actionBusy && activeOverlay == ReportActionOverlay.NONE) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.6.dp,
                        )
                    }
                }
            }

            // Overlay 1: Menu Tindakan (Hapus Postingan / Beri Peringatan)
            AnimatedVisibility(
                visible = activeOverlay == ReportActionOverlay.ACTION_MENU,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
            ) {
                AdminActionMenuCard(
                    onDeletePostClick = { activeOverlay = ReportActionOverlay.CONFIRM_DELETE },
                    onGiveWarningClick = {
                        warningTitle = reportStrings.defaultWarningTitle
                        warningDescription = ""
                        activeOverlay = ReportActionOverlay.WARNING_FORM
                    },
                    onDismiss = { activeOverlay = ReportActionOverlay.NONE },
                )
            }

            // Overlay 2: Konfirmasi Hapus Postingan
            AnimatedVisibility(
                visible = activeOverlay == ReportActionOverlay.CONFIRM_DELETE,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
            ) {
                AdminDeletePostConfirmCard(
                    onYes = {
                        activeOverlay = ReportActionOverlay.NONE
                        onDeletePost(report)
                    },
                    onNo = { activeOverlay = ReportActionOverlay.NONE },
                    isBusy = actionBusy,
                )
            }

            // Overlay 3: Form Notifikasi Warning
            AnimatedVisibility(
                visible = activeOverlay == ReportActionOverlay.WARNING_FORM,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .imePadding()
                    .padding(horizontal = 20.dp),
            ) {
                AdminWarningNotificationCard(
                    title = warningTitle,
                    onTitleChange = { warningTitle = it },
                    description = warningDescription,
                    onDescriptionChange = { warningDescription = it },
                    onSend = {
                        val finalTitle = warningTitle.trim().ifEmpty { reportStrings.defaultWarningTitle }
                        val finalDesc = warningDescription.trim()
                        activeOverlay = ReportActionOverlay.NONE
                        onSendWarning(report, finalTitle, finalDesc)
                    },
                    onCancel = { activeOverlay = ReportActionOverlay.NONE },
                    isBusy = actionBusy,
                )
            }
        }
    }
}

@Composable
internal fun ReportedPostPreviewCard(
    report: AdminReportItem,
    modifier: Modifier = Modifier,
    imageUrls: List<String> = emptyList(),
) {
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val reportStrings = strings.adminReport

    val resolvedImageUrls = remember(imageUrls, report.imageUrls, report.thumbnailUrl) {
        val candidate = imageUrls.ifEmpty { report.imageUrls }
        resolveNormalizedImageUrls(
            rawImageUrls = candidate,
            fallbackThumbnailUrl = report.thumbnailUrl.orEmpty(),
        )
    }

    AdminSuiteListItemContainer(
        modifier = modifier,
        containerColor = AdminSurfaceTonal,
        borderColor = AdminSubtleBorder,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        // Header penulis & badge tipe laporan (tanpa ikon MoreVert dekoratif)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KuyUserAvatar(
                name = report.reportedUsername,
                size = 42.dp,
                fontSize = 15.sp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.reportedUsername,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = report.postTime,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            AdminSuiteBadgePill(
                text = report.type.localizedLabel(strings),
                tone = report.type.toDetailBadgeTone(),
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = report.contentPreview.ifBlank { profileStrings.noCaptionFallback },
            color = HomeText,
            fontFamily = Poppins,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
        )

        if (resolvedImageUrls.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            PostImageCarousel(
                imageUrls = resolvedImageUrls,
                contentDescription = reportStrings.reportedContentThumbnailDesc,
                maxImageHeight = 260.dp,
                minImageHeight = 180.dp,
                carouselAspectRatio = 1.25f,
            )
        } else if (report.contentPreview.isBlank()) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HomeNavy)
                    .border(0.8.dp, AdminSubtleBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                ReportThumbnailFallback(report.type)
            }
        }

        Spacer(Modifier.height(12.dp))
        AdminSuiteSectionDivider()
        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ReportPostStatItem(
                iconRes = R.drawable.ic_like,
                contentDescription = profileStrings.actionLikeDesc,
                count = report.likesCount,
            )
            ReportPostStatItem(
                iconRes = R.drawable.ic_comment,
                contentDescription = profileStrings.actionCommentDesc,
                count = report.commentsCount,
            )
            ReportPostStatItem(
                iconRes = R.drawable.ic_share,
                contentDescription = profileStrings.actionShareDesc,
                count = report.sharesCount,
            )
        }
    }
}

@Composable
private fun ReportPostStatItem(
    iconRes: Int,
    contentDescription: String,
    count: Int,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = AdminMutedText,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = count.toString(),
            color = AdminMutedText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
        )
    }
}

@Composable
internal fun ReportDetailInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueBadgeTone: AdminBadgeTone? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = if (valueBadgeTone != null) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            color = AdminMutedText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.width(114.dp),
        )
        if (valueBadgeTone != null) {
            Box(modifier = Modifier.weight(1f)) {
                AdminSuiteBadgePill(
                    text = value,
                    tone = valueBadgeTone,
                )
            }
        } else {
            Text(
                text = value,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun AdminActionMenuCard(
    onDeletePostClick: () -> Unit,
    onGiveWarningClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val reportStrings = strings.adminReport

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(min = 280.dp, max = 360.dp),
        shape = RoundedCornerShape(22.dp),
        color = AdminDialogSurface,
        border = BorderStroke(1.dp, AdminSubtleBorder),
        shadowElevation = 18.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header menu tindakan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = reportStrings.takeActionButton,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                )
                if (onDismiss != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable(
                                role = Role.Button,
                                onClickLabel = strings.common.close,
                                onClick = onDismiss,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.common.close,
                            tint = AdminMutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            AdminSuiteSectionDivider()

            // Opsi 1: Hapus Postingan (aksen bahaya halus)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onDeletePostClick)
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AdminDangerAccent.copy(alpha = 0.14f))
                        .border(1.dp, AdminDangerAccent.copy(alpha = 0.36f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = AdminDangerContent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = reportStrings.actionDeletePost,
                    color = AdminDangerContent,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    modifier = Modifier.weight(1f),
                )
                AdminSuiteChevron(tint = AdminDangerContent.copy(alpha = 0.75f))
            }

            AdminSuiteSectionDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // Opsi 2: Beri Peringatan (aksen peringatan tonal)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onGiveWarningClick)
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(HomeOrange.copy(alpha = 0.14f))
                        .border(1.dp, HomeOrange.copy(alpha = 0.38f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = AdminWarningContent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = reportStrings.actionGiveWarning,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    modifier = Modifier.weight(1f),
                )
                AdminSuiteChevron()
            }
        }
    }
}

@Composable
internal fun AdminDeletePostConfirmCard(
    onYes: () -> Unit,
    onNo: () -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val reportStrings = strings.adminReport
    AdminSuiteConfirmCard(
        title = reportStrings.confirmDeleteTitle,
        message = "",
        confirmLabel = strings.common.delete,
        onConfirm = onYes,
        onDismiss = onNo,
        modifier = modifier,
        cancelLabel = strings.common.cancel,
        confirmContainerColor = AdminDangerAccent,
        isBusy = isBusy,
        icon = Icons.Rounded.DeleteOutline,
        iconTint = AdminDangerContent,
    )
}

@Composable
internal fun AdminWarningNotificationCard(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null,
    isBusy: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val reportStrings = strings.adminReport
    var isTitleFocused by remember { mutableStateOf(false) }
    var isDescriptionFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(min = 280.dp, max = 380.dp),
        shape = RoundedCornerShape(22.dp),
        color = AdminDialogSurface,
        border = BorderStroke(1.dp, AdminSubtleBorder),
        shadowElevation = 18.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header dark-navy rapi berikon & badge peringatan tonal (tanpa blok header oranye penuh)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HomeOrange.copy(alpha = 0.14f))
                        .border(1.dp, HomeOrange.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = AdminWarningContent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reportStrings.warningCardTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    AdminSuiteBadgePill(
                        text = reportStrings.actionGiveWarning,
                        tone = AdminBadgeTone.PENDING_WARNING,
                    )
                }
            }

            AdminSuiteSectionDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val titleBorderColor = if (isTitleFocused) HomeOrange.copy(alpha = 0.72f) else AdminSubtleBorder
                BasicTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    enabled = !isBusy,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                    ),
                    cursorBrush = SolidColor(HomeOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminSurfaceTonal)
                        .border(1.dp, titleBorderColor, RoundedCornerShape(12.dp))
                        .onFocusChanged { isTitleFocused = it.isFocused }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (title.isEmpty()) {
                                Text(
                                    text = reportStrings.defaultWarningTitle,
                                    color = AdminMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 13.5.sp,
                                )
                            }
                            innerTextField()
                        }
                    },
                )

                val descBorderColor = if (isDescriptionFocused) HomeOrange.copy(alpha = 0.72f) else AdminSubtleBorder
                BasicTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    enabled = !isBusy,
                    textStyle = TextStyle(
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    ),
                    cursorBrush = SolidColor(HomeOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 112.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminSurfaceTonal)
                        .border(1.dp, descBorderColor, RoundedCornerShape(12.dp))
                        .onFocusChanged { isDescriptionFocused = it.isFocused }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.TopStart) {
                            if (description.isEmpty()) {
                                Text(
                                    text = reportStrings.warningDescriptionPlaceholder,
                                    color = AdminMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 13.5.sp,
                                )
                            }
                            innerTextField()
                        }
                    },
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (onCancel != null) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AdminSubtleBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = AdminSurfaceTonal,
                                contentColor = HomeText,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                        ) {
                            Text(
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                            )
                        }
                    }

                    Button(
                        onClick = onSend,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                            disabledContainerColor = HomeOrange.copy(alpha = 0.45f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f),
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Text(
                                text = strings.common.send,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val SampleMultiPhotoReport = SampleAdminReports.first().copy(
    thumbnailUrl = "https://example.com/workout-1.jpg",
    imageUrls = listOf(
        "https://example.com/workout-1.jpg",
        "https://example.com/workout-2.jpg",
        "https://example.com/workout-3.jpg",
    ),
)

@Preview(name = "Detail Laporan Multi-Foto (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminReportDetailPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminReportDetailScreen(
            report = SampleMultiPhotoReport,
            onBack = {},
            onIgnore = {},
            onDeletePost = {},
            onSendWarning = { _, _, _ -> },
        )
    }
}

@Preview(name = "Report Details Multi-Photo (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminReportDetailEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminReportDetailScreen(
            report = SampleMultiPhotoReport,
            onBack = {},
            onIgnore = {},
            onDeletePost = {},
            onSendWarning = { _, _, _ -> },
        )
    }
}

@Preview(name = "Overlay Tindakan (ID)", showBackground = true)
@Composable
private fun AdminActionMenuOverlayPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminActionMenuCard(
                onDeletePostClick = {},
                onGiveWarningClick = {},
                onDismiss = {},
            )
        }
    }
}

@Preview(name = "Action Menu Overlay (EN)", showBackground = true)
@Composable
private fun AdminActionMenuOverlayEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminActionMenuCard(
                onDeletePostClick = {},
                onGiveWarningClick = {},
                onDismiss = {},
            )
        }
    }
}

@Preview(name = "Overlay Hapus Postingan (ID)", showBackground = true)
@Composable
private fun AdminDeleteConfirmOverlayPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminDeletePostConfirmCard(
                onYes = {},
                onNo = {},
            )
        }
    }
}

@Preview(name = "Delete Confirm Overlay (EN)", showBackground = true)
@Composable
private fun AdminDeleteConfirmOverlayEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminDeletePostConfirmCard(
                onYes = {},
                onNo = {},
            )
        }
    }
}

@Preview(name = "Overlay Peringatan (ID)", showBackground = true)
@Composable
private fun AdminWarningOverlayPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminWarningNotificationCard(
                title = "Notifikasi Warning",
                onTitleChange = {},
                description = "",
                onDescriptionChange = {},
                onSend = {},
                onCancel = {},
            )
        }
    }
}

@Preview(name = "Warning Notification Overlay (EN)", showBackground = true)
@Composable
private fun AdminWarningOverlayEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminWarningNotificationCard(
                title = "Warning Notification",
                onTitleChange = {},
                description = "",
                onDescriptionChange = {},
                onSend = {},
                onCancel = {},
            )
        }
    }
}
