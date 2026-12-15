package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteConfirmCard
import com.example.olahragakuy.ui.components.AdminSuiteListItemContainer
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private enum class HistoryDetailOverlay {
    NONE,
    CONFIRM_DELETE_PERMANENT,
    CONFIRM_RESTORE,
}

/**
 * Halaman Detail Riwayat Tindakan Admin.
 * Menampilkan cuplikan konten (termasuk multi-foto dari `deletedPostBackup["imageUrls"]` atau
 * hidrasi read-only `posts/{postDocumentId}`), detail laporan & tindakan moderasi, serta aksi
 * Hapus Permanen dan Pulihkan dengan overlay konfirmasi dark-navy seragam.
 */
@Composable
fun AdminHistoryActionDetailScreen(
    item: AdminActionHistoryItem,
    onBack: () -> Unit,
    onPermanentDelete: (AdminActionHistoryItem) -> Unit,
    onRestore: (AdminActionHistoryItem) -> Unit,
    modifier: Modifier = Modifier,
    actionBusy: Boolean = false,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val reportStrings = strings.adminReport
    val localizedActionLabel = formatAdminActionLabel(item.actionStatus, item.report.type, language)
    val actionBadgeTone = adminHistoryActionBadgeTone(item.actionStatus)
    val displayActionDate = if (item.actionTimestampMillis > 0L) {
        formatReportDateIndonesian(item.actionTimestampMillis, language)
    } else {
        item.actionDateLong
    }
    val displayReportDate = if (item.report.createdAtMillis > 0L) {
        formatReportDateIndonesian(item.report.createdAtMillis, language)
    } else {
        item.report.reportDate
    }
    val localizedCategory = reportStrings.localizeReportCategory(item.report.reportCategory)

    val initialImageUrls = remember(item.id, item.report.imageUrls, item.report.thumbnailUrl) {
        resolveNormalizedImageUrls(
            rawImageUrls = item.report.imageUrls,
            fallbackThumbnailUrl = item.report.thumbnailUrl.orEmpty(),
        )
    }
    var hydratedImageUrls by remember(item.id, initialImageUrls) {
        mutableStateOf(initialImageUrls)
    }

    LaunchedEffect(
        item.id,
        item.actionStatus,
        item.report.postDocumentId,
        item.report.thumbnailUrl,
        initialImageUrls,
    ) {
        if (isPreview) return@LaunchedEffect
        val postId = item.report.postDocumentId?.trim().orEmpty()
        if (
            postId.isNotEmpty() &&
            item.actionStatus != REPORT_STATUS_RESOLVED_DELETED &&
            initialImageUrls.size <= 1
        ) {
            fetchReportedPostImageUrls(
                postDocumentId = postId,
                fallbackThumbnailUrl = item.report.thumbnailUrl.orEmpty(),
                onResult = { fetchedUrls ->
                    if (fetchedUrls.isNotEmpty()) {
                        hydratedImageUrls = fetchedUrls
                    }
                },
            )
        }
    }

    var activeOverlay by remember(item.id) { mutableStateOf(HistoryDetailOverlay.NONE) }

    BackHandler {
        if (actionBusy) return@BackHandler
        if (activeOverlay != HistoryDetailOverlay.NONE) {
            activeOverlay = HistoryDetailOverlay.NONE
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
                    title = reportStrings.detailActionTitle,
                    onBackClick = { if (!actionBusy) onBack() },
                    backEnabled = !actionBusy,
                    containerColor = HomeNavy,
                    showDivider = true,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ReportedPostPreviewCard(
                        report = item.report,
                        imageUrls = hydratedImageUrls,
                    )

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
                                text = reportStrings.detailActionTitle,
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
                                text = localizedActionLabel,
                                tone = actionBadgeTone,
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(12.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelAction,
                            value = localizedActionLabel,
                            valueBadgeTone = actionBadgeTone,
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelAdmin,
                            value = "@${item.resolvedByName}",
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelActionDate,
                            value = displayActionDate,
                        )

                        if (item.warningTitle.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            AdminSuiteSectionDivider()
                            Spacer(Modifier.height(10.dp))
                            ReportDetailInfoRow(
                                label = reportStrings.detailLabelWarningTitle,
                                value = item.warningTitle,
                            )
                        }

                        if (item.warningDescription.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            AdminSuiteSectionDivider()
                            Spacer(Modifier.height(10.dp))
                            ReportDetailInfoRow(
                                label = reportStrings.detailLabelWarningDescription,
                                value = item.warningDescription,
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        AdminSuiteSectionDivider()
                        Spacer(Modifier.height(10.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReporter,
                            value = item.report.reporterUsername,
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
                            value = item.report.reportDescription,
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                }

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
                        onClick = { activeOverlay = HistoryDetailOverlay.CONFIRM_DELETE_PERMANENT },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AdminDangerAccent.copy(alpha = 0.14f),
                            contentColor = AdminDangerContent,
                            disabledContainerColor = AdminSurfaceTonal.copy(alpha = 0.5f),
                            disabledContentColor = AdminMutedText,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text(
                            text = reportStrings.permanentDeleteButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        enabled = !actionBusy,
                        onClick = { activeOverlay = HistoryDetailOverlay.CONFIRM_RESTORE },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                            disabledContainerColor = HomeOrange.copy(alpha = 0.4f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f),
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text(
                            text = reportStrings.restoreButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = activeOverlay != HistoryDetailOverlay.NONE || actionBusy,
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
                            onClick = { if (!actionBusy) activeOverlay = HistoryDetailOverlay.NONE },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (actionBusy && activeOverlay == HistoryDetailOverlay.NONE) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.6.dp,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = activeOverlay == HistoryDetailOverlay.CONFIRM_DELETE_PERMANENT,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
            ) {
                HistoryActionConfirmCard(
                    title = reportStrings.confirmPermanentDeleteTitle,
                    message = reportStrings.confirmPermanentDeleteMessage,
                    confirmLabel = strings.common.delete,
                    confirmColor = AdminDangerAccent,
                    icon = Icons.Rounded.DeleteForever,
                    iconTint = AdminDangerContent,
                    isBusy = actionBusy,
                    onConfirm = {
                        if (actionBusy) return@HistoryActionConfirmCard
                        activeOverlay = HistoryDetailOverlay.NONE
                        onPermanentDelete(item)
                    },
                    onCancel = { activeOverlay = HistoryDetailOverlay.NONE },
                )
            }

            AnimatedVisibility(
                visible = activeOverlay == HistoryDetailOverlay.CONFIRM_RESTORE,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
            ) {
                HistoryActionConfirmCard(
                    title = reportStrings.confirmRestoreTitle,
                    message = reportStrings.confirmRestoreMessage,
                    confirmLabel = reportStrings.restoreButton,
                    confirmColor = HomeOrange,
                    icon = Icons.Rounded.Restore,
                    iconTint = HomeOrange,
                    isBusy = actionBusy,
                    onConfirm = {
                        if (actionBusy) return@HistoryActionConfirmCard
                        activeOverlay = HistoryDetailOverlay.NONE
                        onRestore(item)
                    },
                    onCancel = { activeOverlay = HistoryDetailOverlay.NONE },
                )
            }
        }
    }
}

@Composable
private fun HistoryActionConfirmCard(
    title: String,
    message: String,
    confirmLabel: String,
    confirmColor: Color,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = confirmColor,
    isBusy: Boolean = false,
) {
    val commonStrings = LocalAppStrings.current.common
    AdminSuiteConfirmCard(
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        onDismiss = onCancel,
        modifier = modifier,
        cancelLabel = commonStrings.cancel,
        confirmContainerColor = confirmColor,
        isBusy = isBusy,
        icon = icon,
        iconTint = iconTint,
    )
}

private val SampleMultiPhotoHistoryItem = SampleAdminHistoryItems.first().let { base ->
    base.copy(
        report = base.report.copy(
            thumbnailUrl = "https://example.com/history-1.jpg",
            imageUrls = listOf(
                "https://example.com/history-1.jpg",
                "https://example.com/history-2.jpg",
                "https://example.com/history-3.jpg",
            ),
        ),
    )
}

@Preview(name = "Detail Riwayat Tindakan Multi-Foto (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminHistoryActionDetailScreen(
            item = SampleMultiPhotoHistoryItem,
            onBack = {},
            onPermanentDelete = {},
            onRestore = {},
        )
    }
}

@Preview(name = "Admin Action Details Multi-Photo (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val sampleItem = SampleAdminHistoryItems[2]
        AdminHistoryActionDetailScreen(
            item = sampleItem.copy(
                report = sampleItem.report.copy(
                    createdAtMillis = 1_794_744_000_000L,
                    thumbnailUrl = "https://example.com/history-1.jpg",
                    imageUrls = listOf(
                        "https://example.com/history-1.jpg",
                        "https://example.com/history-2.jpg",
                    ),
                ),
            ),
            onBack = {},
            onPermanentDelete = {},
            onRestore = {},
        )
    }
}

@Preview(name = "Overlay Pulihkan Riwayat (ID)", showBackground = true)
@Composable
private fun HistoryConfirmRestoreOverlayPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val reportStrings = LocalAppStrings.current.adminReport
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            HistoryActionConfirmCard(
                title = reportStrings.confirmRestoreTitle,
                message = reportStrings.confirmRestoreMessage,
                confirmLabel = reportStrings.restoreButton,
                confirmColor = HomeOrange,
                icon = Icons.Rounded.Restore,
                iconTint = HomeOrange,
                onConfirm = {},
                onCancel = {},
            )
        }
    }
}

@Preview(name = "Delete Permanently Overlay (EN)", showBackground = true)
@Composable
private fun HistoryConfirmDeleteOverlayEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val strings = LocalAppStrings.current
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            HistoryActionConfirmCard(
                title = strings.adminReport.confirmPermanentDeleteTitle,
                message = strings.adminReport.confirmPermanentDeleteMessage,
                confirmLabel = strings.common.delete,
                confirmColor = AdminDangerAccent,
                icon = Icons.Rounded.DeleteForever,
                iconTint = AdminDangerContent,
                onConfirm = {},
                onCancel = {},
            )
        }
    }
}
