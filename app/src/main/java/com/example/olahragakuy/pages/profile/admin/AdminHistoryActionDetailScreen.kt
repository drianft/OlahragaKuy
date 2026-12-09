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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyBlue
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val HistoryDeletePermanentColor = Color(0xFFD32F2F)

private enum class HistoryDetailOverlay {
    NONE,
    CONFIRM_DELETE_PERMANENT,
    CONFIRM_RESTORE,
}

/**
 * Halaman Detail Riwayat Tindakan Admin.
 * Menampilkan cuplikan konten, detail laporan & tindakan moderasi, serta aksi
 * Hapus Permanen dan Pulihkan dengan overlay konfirmasi in-screen.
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
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val reportStrings = strings.adminReport
    val localizedActionLabel = formatAdminActionLabel(item.actionStatus, item.report.type, language)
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
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(Modifier.height(6.dp))

                    ReportedPostPreviewCard(report = item.report)

                    Spacer(Modifier.height(20.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                    ) {
                        Text(
                            text = reportStrings.detailActionTitle,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(
                            thickness = 1.5.dp,
                            color = HomeOrange,
                        )
                        Spacer(Modifier.height(14.dp))

                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelAction,
                            value = localizedActionLabel,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelAdmin,
                            value = "@${item.resolvedByName}",
                        )
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelActionDate,
                            value = displayActionDate,
                        )
                        if (item.warningTitle.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            ReportDetailInfoRow(
                                label = reportStrings.detailLabelWarningTitle,
                                value = item.warningTitle,
                            )
                        }
                        if (item.warningDescription.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            ReportDetailInfoRow(
                                label = reportStrings.detailLabelWarningDescription,
                                value = item.warningDescription,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReporter,
                            value = item.report.reporterUsername,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReportDate,
                            value = displayReportDate,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelReportCategory,
                            value = localizedCategory,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReportDetailInfoRow(
                            label = reportStrings.detailLabelDescription,
                            value = item.report.reportDescription,
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Button(
                        enabled = !actionBusy,
                        onClick = { activeOverlay = HistoryDetailOverlay.CONFIRM_DELETE_PERMANENT },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HistoryDeletePermanentColor,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        Text(
                            text = reportStrings.permanentDeleteButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        enabled = !actionBusy,
                        onClick = { activeOverlay = HistoryDetailOverlay.CONFIRM_RESTORE },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        Text(
                            text = reportStrings.restoreButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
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
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { if (!actionBusy) activeOverlay = HistoryDetailOverlay.NONE },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (actionBusy && activeOverlay == HistoryDetailOverlay.NONE) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }
            }

            AnimatedVisibility(
                visible = activeOverlay == HistoryDetailOverlay.CONFIRM_DELETE_PERMANENT,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                modifier = Modifier.align(Alignment.Center),
            ) {
                HistoryActionConfirmCard(
                    title = reportStrings.confirmPermanentDeleteTitle,
                    message = reportStrings.confirmPermanentDeleteMessage,
                    confirmLabel = strings.common.delete,
                    confirmColor = HistoryDeletePermanentColor,
                    onConfirm = {
                        activeOverlay = HistoryDetailOverlay.NONE
                        onPermanentDelete(item)
                    },
                    onCancel = { activeOverlay = HistoryDetailOverlay.NONE },
                )
            }

            AnimatedVisibility(
                visible = activeOverlay == HistoryDetailOverlay.CONFIRM_RESTORE,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                modifier = Modifier.align(Alignment.Center),
            ) {
                HistoryActionConfirmCard(
                    title = reportStrings.confirmRestoreTitle,
                    message = reportStrings.confirmRestoreMessage,
                    confirmLabel = reportStrings.restoreButton,
                    confirmColor = KuyButton,
                    onConfirm = {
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
) {
    val commonStrings = LocalAppStrings.current.common
    Surface(
        modifier = modifier
            .fillMaxWidth(0.88f)
            .widthIn(min = 300.dp, max = 380.dp),
        shape = RoundedCornerShape(18.dp),
        color = HomeNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.7f)),
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = HomeText.copy(alpha = 0.85f),
                fontFamily = Poppins,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KuyBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                ) {
                    Text(
                        text = commonStrings.cancel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = confirmColor,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                ) {
                    Text(
                        text = confirmLabel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Preview(name = "Detail Riwayat Tindakan (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminHistoryActionDetailScreen(
            item = SampleAdminHistoryItems.first(),
            onBack = {},
            onPermanentDelete = {},
            onRestore = {},
        )
    }
}

@Preview(name = "Admin Action Details (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val sampleItem = SampleAdminHistoryItems[2]
        AdminHistoryActionDetailScreen(
            item = sampleItem.copy(
                report = sampleItem.report.copy(
                    createdAtMillis = 1_794_744_000_000L,
                ),
            ),
            onBack = {},
            onPermanentDelete = {},
            onRestore = {},
        )
    }
}
