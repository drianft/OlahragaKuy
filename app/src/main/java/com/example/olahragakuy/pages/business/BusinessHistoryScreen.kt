package com.example.olahragakuy.pages.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.KuyBackButton
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val HistoryCardStart = Color(0xFF1E3B5C)
private val HistoryCardEnd = Color(0xFF122740)

private val BadgeSubmittedAmber = Color(0xFFFBBF24)
private val BadgeEditedOrange = Color(0xFFFF8A3D)
private val BadgeApprovedGreen = Color(0xFF4ADE80)
private val BadgeRejectedRed = Color(0xFFF87171)
private val BadgeCancelledGray = Color(0xFF94A3B8)
private val BadgeDeletedMutedRed = Color(0xFFE57373)

internal data class HistoryBadgeStyle(
    val label: String,
    val color: Color,
)

internal fun historyBadgeStyleFor(action: VenueHistoryAction): HistoryBadgeStyle = when (action) {
    VenueHistoryAction.SUBMITTED -> HistoryBadgeStyle(
        label = "Diajukan (Menunggu ACC)",
        color = BadgeSubmittedAmber,
    )
    VenueHistoryAction.EDITED -> HistoryBadgeStyle(
        label = "Diedit (Menunggu ACC Ulang)",
        color = BadgeEditedOrange,
    )
    VenueHistoryAction.APPROVED -> HistoryBadgeStyle(
        label = "Disetujui Admin",
        color = BadgeApprovedGreen,
    )
    VenueHistoryAction.REJECTED -> HistoryBadgeStyle(
        label = "Ditolak Admin",
        color = BadgeRejectedRed,
    )
    VenueHistoryAction.CANCELLED -> HistoryBadgeStyle(
        label = "Pengajuan Dibatalkan",
        color = BadgeCancelledGray,
    )
    VenueHistoryAction.DELETED -> HistoryBadgeStyle(
        label = "Lokasi Dihapus",
        color = BadgeDeletedMutedRed,
    )
}

/**
 * Layar **`History Pengajuan`** menampilkan seluruh catatan kronologis (terbaru di atas)
 * terkait pengajuan, pengeditan, persetujuan, penolakan, pembatalan, dan penghapusan lokasi
 * milik akun bisnis.
 */
@Composable
fun BusinessHistoryScreen(
    histories: List<VenueHistoryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
) {
    val sortedHistories = remember(histories) { sortHistoriesNewestFirst(histories) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        KuyBackButton(onClick = onBack)

        Spacer(Modifier.height(18.dp))

        Text(
            text = "History Pengajuan",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )
        Text(
            text = if (sortedHistories.isEmpty()) {
                "Seluruh aktivitas pengajuan dan persetujuan lokasi tercatat di sini."
            } else {
                "${sortedHistories.size} catatan aktivitas lokasi"
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        Spacer(Modifier.height(18.dp))

        when {
            isLoading && sortedHistories.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HomeOrange)
                }
            }

            !errorMessage.isNullOrBlank() && sortedHistories.isEmpty() -> {
                HistoryErrorState(
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            sortedHistories.isEmpty() -> {
                HistoryEmptyState(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(
                        items = sortedHistories,
                        key = { it.id },
                    ) { item ->
                        VenueHistoryCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueHistoryCard(
    item: VenueHistoryItem,
    modifier: Modifier = Modifier,
) {
    val badge = remember(item.action) { historyBadgeStyleFor(item.action) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(HistoryCardStart, HistoryCardEnd),
                ),
            )
            .border(1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.venueName,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.sportCategory,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = badge.color.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, badge.color.copy(alpha = 0.75f)),
        ) {
            Text(
                text = badge.label,
                color = badge.color,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }

        if (item.note.isNotBlank()) {
            val isRejectionNote = item.action == VenueHistoryAction.REJECTED
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isRejectionNote) {
                    BadgeRejectedRed.copy(alpha = 0.12f)
                } else {
                    HomeNavy.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isRejectionNote) {
                        BadgeRejectedRed.copy(alpha = 0.45f)
                    } else {
                        HomeBlue.copy(alpha = 0.65f)
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isRejectionNote) "Alasan Admin: ${item.note}" else item.note,
                    color = if (isRejectionNote) KuyError else HomeText.copy(alpha = 0.86f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = KuyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = item.actorName,
                    color = KuyText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = KuyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = formatIndonesianDateTime(item.createdAtMillis),
                    color = KuyText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun HistoryEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(HomeBlue.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Belum Ada Riwayat Pengajuan",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Riwayat pengajuan baru, persetujuan Admin, edit, maupun penghapusan lokasi akan muncul secara kronologis di sini.",
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HistoryErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = KuyError,
            fontFamily = Poppins,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HomeOrange),
        ) {
            Text(
                text = "Coba Lagi",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

@Preview(name = "History Pengajuan - List", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessHistoryScreenPreview() {
    OlahragaKuyTheme {
        BusinessHistoryScreen(
            histories = SampleVenueHistories,
            onBack = {},
        )
    }
}

@Preview(name = "History Pengajuan - Kosong", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessHistoryScreenEmptyPreview() {
    OlahragaKuyTheme {
        BusinessHistoryScreen(
            histories = emptyList(),
            onBack = {},
        )
    }
}
