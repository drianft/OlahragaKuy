package com.example.olahragakuy.pages.venuefinder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.components.KuyBottomNavHeight
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.venue
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import kotlinx.coroutines.launch

private val SheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Ruang aman bawah agar tombol aksi pada seluruh overlay duduk rapi tepat di atas
 * `KuyBottomNavBar` (`KuyBottomNavHeight` = `54.dp` + stroke `0.8.dp` + `navigationBarsPadding()`).
 */
val VenueBottomNavClearance: Dp = KuyBottomNavHeight + 2.dp

private val AdminPendingBadgeRed = Color(0xFFE53935)

/**
 * Header pencarian untuk State 1–3 pada layar Venue Finder:
 * 1 baris rapi berisi kolom pencarian `"Cari Lokasi"` (dengan ikon Filter terintegrasi)
 * sejajar di sebelah kiri tombol Kelola Lokasi terpadu (tampil khusus `admin` & `business`,
 * dengan badge angka merah jumlah pengajuan pending khusus `admin`), diikuti active filter pills
 * dan dropdown hasil pencarian.
 */
@Composable
fun VenueSearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    searchResults: List<VenueUiModel>,
    onSelectVenue: (VenueUiModel) -> Unit,
    modifier: Modifier = Modifier,
    showDropdown: Boolean = query.isNotBlank(),
    selectedSportFilter: VenueSportFilter = VenueSportFilter.ALL,
    selectedRadiusFilter: VenueRadiusFilter = VenueRadiusFilter.ALL,
    onFilterClick: () -> Unit = {},
    onClearSportFilter: () -> Unit = {},
    onClearRadiusFilter: () -> Unit = {},
    showEmptyFilterNotice: Boolean = false,
    onResetFilters: () -> Unit = {},
    onSearchSubmit: () -> Unit = {
        searchResults.firstOrNull()?.let(onSelectVenue)
    },
    showVenueSettings: Boolean = false,
    pendingAdminRequestCount: Int = 0,
    onVenueSettingsClick: (() -> Unit)? = null,
) {
    val hasActiveFilters = selectedSportFilter != VenueSportFilter.ALL ||
        selectedRadiusFilter != VenueRadiusFilter.ALL

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VenueSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                onSearchSubmit = onSearchSubmit,
                hasActiveFilters = hasActiveFilters,
                onFilterClick = onFilterClick,
                modifier = Modifier.weight(1f),
            )

            if (showVenueSettings && onVenueSettingsClick != null) {
                VenueSettingsActionButton(
                    pendingCount = pendingAdminRequestCount,
                    onClick = onVenueSettingsClick,
                )
            }
        }

        AnimatedVisibility(
            visible = hasActiveFilters,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            VenueActiveFilterPillsRow(
                selectedSportFilter = selectedSportFilter,
                selectedRadiusFilter = selectedRadiusFilter,
                onClearSportFilter = onClearSportFilter,
                onClearRadiusFilter = onClearRadiusFilter,
            )
        }

        AnimatedVisibility(
            visible = showDropdown,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            VenueSearchDropdown(
                results = searchResults,
                onSelectVenue = onSelectVenue,
            )
        }

        AnimatedVisibility(
            visible = !showDropdown && showEmptyFilterNotice,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            VenueEmptyFilterNotice(onResetFilters = onResetFilters)
        }
    }
}

@Composable
private fun VenueSettingsActionButton(
    pendingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(50.dp),
            shape = RoundedCornerShape(16.dp),
            color = HomeNavy.copy(alpha = 0.96f),
            border = BorderStroke(1.2.dp, HomeOrange),
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = strings.venue.manageLocationsContentDescription,
                    tint = HomeOrange,
                    modifier = Modifier.size(23.dp),
                )
            }
        }

        if (pendingCount > 0) {
            val badgeLabel = if (pendingCount > 99) "99+" else pendingCount.toString()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .height(20.dp)
                    .widthIn(min = 20.dp)
                    .clip(CircleShape)
                    .background(AdminPendingBadgeRed)
                    .border(1.5.dp, HomeNavy, CircleShape)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeLabel,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VenueActiveFilterPillsRow(
    selectedSportFilter: VenueSportFilter,
    selectedRadiusFilter: VenueRadiusFilter,
    onClearSportFilter: () -> Unit,
    onClearRadiusFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        if (selectedSportFilter != VenueSportFilter.ALL) {
            item(key = "active_sport_filter") {
                VenueActiveFilterPill(
                    label = selectedSportFilter.localizedLabel(strings),
                    onRemoveClick = onClearSportFilter,
                )
            }
        }
        if (selectedRadiusFilter != VenueRadiusFilter.ALL) {
            item(key = "active_radius_filter") {
                VenueActiveFilterPill(
                    label = strings.venue.formatActiveRadiusPill(
                        selectedRadiusFilter.localizedLabel(strings),
                    ),
                    onRemoveClick = onClearRadiusFilter,
                )
            }
        }
    }
}

@Composable
private fun VenueActiveFilterPill(
    label: String,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onRemoveClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = HomeNavy.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, HomeOrange),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 11.dp, top = 5.dp, end = 8.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.venue.formatRemoveFilterDesc(label),
                tint = HomeOrange,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/**
 * Modal Bottom Sheet Filter untuk memilih jenis olahraga dan radius jarak.
 * Tampil di atas seluruh layar termasuk Bottom Navigation Bar dengan tema dark navy & oranye.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VenueFilterBottomSheet(
    selectedSportFilter: VenueSportFilter,
    selectedRadiusFilter: VenueRadiusFilter,
    onApplyFilters: (VenueSportFilter, VenueRadiusFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftSportFilter by remember(selectedSportFilter) { mutableStateOf(selectedSportFilter) }
    var draftRadiusFilter by remember(selectedRadiusFilter) { mutableStateOf(selectedRadiusFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetTopShape,
        containerColor = KuyNavy,
        contentColor = HomeText,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                SheetDragHandle()
            }
        },
    ) {
        VenueFilterSheetContent(
            selectedSportFilter = draftSportFilter,
            selectedRadiusFilter = draftRadiusFilter,
            onSportSelected = { draftSportFilter = it },
            onRadiusSelected = { draftRadiusFilter = it },
            onResetClick = {
                draftSportFilter = VenueSportFilter.ALL
                draftRadiusFilter = VenueRadiusFilter.ALL
                onApplyFilters(VenueSportFilter.ALL, VenueRadiusFilter.ALL)
            },
            onApplyClick = {
                onApplyFilters(draftSportFilter, draftRadiusFilter)
                onDismiss()
            },
            onCloseClick = onDismiss,
        )
    }
}

@Composable
private fun VenueFilterSheetContent(
    selectedSportFilter: VenueSportFilter,
    selectedRadiusFilter: VenueRadiusFilter,
    onSportSelected: (VenueSportFilter) -> Unit,
    onRadiusSelected: (VenueRadiusFilter) -> Unit,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = strings.venue.filterSheetTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Text(
                    text = strings.venue.filterSheetSubtitle,
                    color = HomeText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                )
            }
            IconButton(
                onClick = onCloseClick,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.venue.closeFilterContentDescription,
                    tint = HomeText,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = strings.venue.sportTypeSectionTitle,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VenueSportFilter.entries.forEach { sport ->
                    VenueFilterChip(
                        label = sport.localizedLabel(strings),
                        selected = sport == selectedSportFilter,
                        onClick = { onSportSelected(sport) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.NearMe,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = strings.venue.distanceRadiusSectionTitle,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VenueRadiusFilter.entries.forEach { radius ->
                    VenueFilterChip(
                        label = radius.localizedLabel(strings),
                        selected = radius == selectedRadiusFilter,
                        onClick = { onRadiusSelected(radius) },
                    )
                }
            }
        }

        HorizontalDivider(color = HomeBlue.copy(alpha = 0.65f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onResetClick,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, HomeBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = HomeNavy,
                    contentColor = HomeText,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = strings.venue.resetButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                )
            }

            Button(
                onClick = onApplyClick,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KuyButton,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = strings.venue.applyButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VenueFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) KuyButton else HomeNavy,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) HomeOrange else HomeBlue.copy(alpha = 0.9f),
        ),
        shadowElevation = if (selected) 4.dp else 0.dp,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else HomeText.copy(alpha = 0.92f),
            fontFamily = Poppins,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 12.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun VenueEmptyFilterNotice(
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = HomeNavy.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.7f)),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.venue.emptyFilterBannerText,
                color = HomeText.copy(alpha = 0.9f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.venue.resetButton,
                color = HomeOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = strings.venue.resetFilterActionLabel,
                        onClick = onResetFilters,
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun VenueSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    hasActiveFilters: Boolean,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = HomeText,
        ),
        cursorBrush = SolidColor(HomeOrange),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = HomeNavy.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, KuyButton),
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = strings.venue.searchPlaceholder,
                                color = HomeText.copy(alpha = 0.72f),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                            )
                        }
                        innerTextField()
                    }
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = strings.venue.clearSearchContentDescription,
                                    onClick = { onQueryChange("") },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.venue.clearSearchContentDescription,
                                tint = HomeText.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = strings.venue.searchLocationContentDescription,
                                onClick = onSearchSubmit,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_baseline_search),
                            contentDescription = strings.venue.searchLocationContentDescription,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .width(1.dp)
                            .height(20.dp)
                            .background(HomeBlue.copy(alpha = 0.85f)),
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasActiveFilters) {
                                    HomeOrange.copy(alpha = 0.16f)
                                } else {
                                    Color.Transparent
                                },
                            )
                            .clickable(
                                role = Role.Button,
                                onClickLabel = strings.venue.openFilterContentDescription,
                                onClick = onFilterClick,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = strings.venue.filterLocationContentDescription,
                            tint = if (hasActiveFilters) HomeOrange else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        if (hasActiveFilters) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 5.dp, end = 5.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(HomeOrange)
                                    .border(1.5.dp, HomeNavy, CircleShape),
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun VenueSearchDropdown(
    results: List<VenueUiModel>,
    onSelectVenue: (VenueUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = HomeNavy.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, HomeBlue),
        shadowElevation = 10.dp,
    ) {
        if (results.isEmpty()) {
            Text(
                text = strings.venue.searchEmptyResult,
                color = HomeText.copy(alpha = 0.75f),
                fontFamily = Poppins,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp),
            ) {
                itemsIndexed(
                    items = results,
                    key = { _, venue -> venue.id },
                ) { index, venue ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                role = Role.Button,
                                onClickLabel = strings.venue.formatSelectVenueAction(venue.name),
                                onClick = { onSelectVenue(venue) },
                            )
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(HomeBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = HomeOrange,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = venue.name,
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    text = localizedVenueCategoryLabel(venue.sportCategory, strings),
                                    color = HomeOrange,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                            val subtitle = venue.address.ifBlank { venue.shortDescription }
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    color = HomeText.copy(alpha = 0.72f),
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (index < results.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = HomeBlue.copy(alpha = 0.7f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Panel Bawah State 1 (Default): panel navy dengan sudut membulat bertuliskan ajakan
 * untuk memilih lokasi olahraga pada peta.
 */
@Composable
fun VenueDefaultBottomPanel(
    modifier: Modifier = Modifier,
    isLoadingVenues: Boolean = false,
    isEmptyResult: Boolean = false,
    hasActiveFilters: Boolean = false,
    onResetFilters: () -> Unit = {},
    bottomContentPadding: Dp = 0.dp,
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SheetTopShape,
        color = KuyNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = 24.dp,
                    top = 18.dp,
                    end = 24.dp,
                    bottom = 18.dp + bottomContentPadding,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SheetDragHandle()
            when {
                isLoadingVenues -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strings.venue.loadingVenuesText,
                            color = HomeText.copy(alpha = 0.85f),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                        )
                    }
                }

                isEmptyResult -> {
                    Text(
                        text = if (hasActiveFilters) {
                            strings.venue.emptyFilteredVenuesText
                        } else {
                            strings.venue.emptyAllVenuesText
                        },
                        color = HomeText.copy(alpha = 0.9f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (hasActiveFilters) {
                        Text(
                            text = strings.venue.showAllVenuesButton,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = strings.venue.showAllVenuesButton,
                                    onClick = onResetFilters,
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                else -> {
                    Text(
                        text = strings.venue.defaultPromptText,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Bottom Sheet State 2 (Detail Venue) bertipe persistent non-modal (tanpa scrim sehingga peta
 * di belakang tetap bisa di-pan/zoom) dengan mode **Expanded** dan **Collapsed / Peek** ala
 * Google Maps.
 *
 * Mendukung *live drag* mengikuti jari secara real-time (`Animatable<Float>` + `graphicsLayer`),
 * area tarik luas (seluruh kartu pada mode Peek, handle/foto pada mode Expanded), serta
 * [NestedScrollConnection] agar tarikan ke bawah dari posisi puncak scroll langsung menarik
 * sheet menuju mode Peek. Keluar hanya melalui tombol tutup (`×`) atau tombol Back.
 */
@Composable
fun VenueDetailBottomSheet(
    venue: VenueUiModel,
    onClose: () -> Unit,
    onInviteClick: () -> Unit,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
    onExpandedChange: (Boolean) -> Unit = {},
    isLoadingRoute: Boolean = false,
    bottomContentPadding: Dp = 0.dp,
    showClaimBanner: Boolean = false,
    hasPendingClaimByCurrentUser: Boolean = false,
    onClaimVenueClick: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val localizedCategory = localizedVenueCategoryLabel(venue.sportCategory, strings)
    val localizedOperatingHours = localizedOperatingHoursLabel(venue.operatingHours, strings)
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val dragOffsetPx = remember { Animatable(0f) }
    val snapThresholdPx = remember(density) { with(density) { 64.dp.toPx() } }
    val maxExpandDownPx = remember(density) { with(density) { 220.dp.toPx() } }
    val maxCollapseUpPx = remember(density) { with(density) { 140.dp.toPx() } }
    val flingVelocityThresholdPx = remember(density) { with(density) { 550.dp.toPx() } }

    val currentIsExpanded by rememberUpdatedState(isExpanded)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val detailScrollState = rememberScrollState()

    LaunchedEffect(venue.id, isExpanded) {
        dragOffsetPx.snapTo(0f)
    }

    LaunchedEffect(venue.id) {
        detailScrollState.scrollTo(0)
    }

    fun clampDragOffset(candidate: Float, expanded: Boolean): Float =
        if (expanded) {
            candidate.coerceIn(0f, maxExpandDownPx)
        } else {
            candidate.coerceIn(-maxCollapseUpPx, 0f)
        }

    suspend fun settleDragSuspend(velocityY: Float) {
        val offset = dragOffsetPx.value
        val expanded = currentIsExpanded
        val shouldCollapse = expanded &&
            (offset > snapThresholdPx || (offset > 8f && velocityY > flingVelocityThresholdPx))
        val shouldExpand = !expanded &&
            (offset < -snapThresholdPx || (offset < -8f && velocityY < -flingVelocityThresholdPx))

        when {
            shouldCollapse -> {
                dragOffsetPx.snapTo(0f)
                currentOnExpandedChange(false)
            }
            shouldExpand -> {
                dragOffsetPx.snapTo(0f)
                currentOnExpandedChange(true)
            }
            else -> {
                dragOffsetPx.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
        }
    }

    val verticalSheetDragModifier = Modifier.pointerInput(venue.id, isExpanded) {
        val velocityTracker = VelocityTracker()
        var cumulativeDragY = 0f
        detectVerticalDragGestures(
            onDragStart = {
                velocityTracker.resetTracking()
                cumulativeDragY = 0f
            },
            onVerticalDrag = { change, dragAmount ->
                val expanded = currentIsExpanded
                val next = clampDragOffset(dragOffsetPx.value + dragAmount, expanded)
                if (next != dragOffsetPx.value) {
                    change.consume()
                    cumulativeDragY += dragAmount
                    velocityTracker.addPosition(change.uptimeMillis, Offset(0f, cumulativeDragY))
                    coroutineScope.launch {
                        dragOffsetPx.snapTo(next)
                    }
                }
            },
            onDragEnd = {
                val velocityY = velocityTracker.calculateVelocity().y
                coroutineScope.launch {
                    settleDragSuspend(velocityY)
                }
            },
            onDragCancel = {
                coroutineScope.launch {
                    settleDragSuspend(0f)
                }
            },
        )
    }

    val expandedNestedScrollConnection = remember(venue.id, detailScrollState, maxExpandDownPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!currentIsExpanded || source != NestedScrollSource.UserInput) {
                    return Offset.Zero
                }
                if (dragOffsetPx.value > 0f && available.y < 0f) {
                    val current = dragOffsetPx.value
                    val next = (current + available.y).coerceIn(0f, maxExpandDownPx)
                    val consumedY = next - current
                    coroutineScope.launch {
                        dragOffsetPx.snapTo(next)
                    }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!currentIsExpanded || source != NestedScrollSource.UserInput) {
                    return Offset.Zero
                }
                if (detailScrollState.value == 0 && available.y > 0f) {
                    val current = dragOffsetPx.value
                    val next = (current + available.y).coerceIn(0f, maxExpandDownPx)
                    val consumedY = next - current
                    coroutineScope.launch {
                        dragOffsetPx.snapTo(next)
                    }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (currentIsExpanded && dragOffsetPx.value > 0f) {
                    settleDragSuspend(available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (currentIsExpanded && dragOffsetPx.value > 0f) {
                    settleDragSuspend(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = dragOffsetPx.value
            },
        shape = SheetTopShape,
        color = KuyNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (!isExpanded) verticalSheetDragModifier else Modifier)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
                .navigationBarsPadding()
                .padding(
                    start = 20.dp,
                    top = 10.dp,
                    end = 20.dp,
                    bottom = 14.dp + bottomContentPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Area drag handle tengah + tombol tutup kecil (×) di kanan atas.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isExpanded) verticalSheetDragModifier else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (isExpanded) {
                                strings.venue.collapseDetailActionLabel
                            } else {
                                strings.venue.expandDetailActionLabel
                            },
                            onClick = { onExpandedChange(!isExpanded) },
                        )
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SheetDragHandle()
                }

                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = HomeBlue.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(30.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.venue.closeDetailContentDescription,
                            tint = HomeText,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    VenuePhotoThumbnail(
                        imageUrl = venue.imageUrl,
                        venueName = venue.name,
                        sportCategory = venue.sportCategory,
                        modifier = Modifier
                            .width(120.dp)
                            .height(156.dp)
                            .then(verticalSheetDragModifier),
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .nestedScroll(expandedNestedScrollConnection),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 205.dp)
                                .verticalScroll(detailScrollState),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = venue.name,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                            )
                            Text(
                                text = localizedCategory,
                                color = KuyOrange,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            )

                            if (localizedOperatingHours.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = strings.venue.operatingHoursContentDescription,
                                        tint = HomeOrange,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = localizedOperatingHours,
                                        color = HomeText,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                    )
                                }
                            }

                            if (venue.address.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = strings.venue.venueAddressContentDescription,
                                        tint = HomeOrange,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp),
                                    )
                                    Text(
                                        text = venue.address,
                                        color = HomeText.copy(alpha = 0.86f),
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Text(
                                text = venue.description.ifBlank { venue.shortDescription },
                                color = HomeText.copy(alpha = 0.9f),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }

                if (showClaimBanner) {
                    VenueDetailClaimBanner(
                        hasPendingClaim = hasPendingClaimByCurrentUser,
                        onClaimClick = onClaimVenueClick,
                    )
                }

                VenueDetailActionButtonsRow(
                    onInviteClick = onInviteClick,
                    onLocationClick = onLocationClick,
                    isLoadingRoute = isLoadingRoute,
                    inviteFirst = true,
                    buttonHeight = 48.dp,
                )
            } else {
                // Collapsed / Peek state: ringkasan Nama Venue + Jenis Olahraga + tombol Lokasi & Ajak Teman.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            role = Role.Button,
                            onClickLabel = strings.venue.expandDetailActionLabel,
                            onClick = { onExpandedChange(true) },
                        ),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = venue.name,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 21.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = localizedCategory,
                        color = KuyOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                VenueDetailActionButtonsRow(
                    onInviteClick = onInviteClick,
                    onLocationClick = onLocationClick,
                    isLoadingRoute = isLoadingRoute,
                    inviteFirst = false,
                    buttonHeight = 44.dp,
                )
            }
        }
    }
}

@Composable
private fun VenueDetailClaimBanner(
    hasPendingClaim: Boolean,
    onClaimClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val pendingAmber = Color(0xFFFBBF24)
    if (hasPendingClaim) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = pendingAmber.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, pendingAmber.copy(alpha = 0.55f)),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = pendingAmber,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = strings.venue.pendingClaimBannerText,
                    color = pendingAmber,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else if (onClaimClick != null) {
        Surface(
            onClick = onClaimClick,
            shape = RoundedCornerShape(14.dp),
            color = HomeNavy.copy(alpha = 0.9f),
            border = BorderStroke(1.1.dp, HomeOrange.copy(alpha = 0.78f)),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    text = strings.venue.claimVenueBannerPrompt,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun VenueDetailActionButtonsRow(
    onInviteClick: () -> Unit,
    onLocationClick: () -> Unit,
    isLoadingRoute: Boolean,
    inviteFirst: Boolean,
    buttonHeight: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (inviteFirst) {
            VenueDetailInviteButton(
                onClick = onInviteClick,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
            VenueDetailLocationButton(
                onClick = onLocationClick,
                isLoadingRoute = isLoadingRoute,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
        } else {
            VenueDetailLocationButton(
                onClick = onLocationClick,
                isLoadingRoute = isLoadingRoute,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
            VenueDetailInviteButton(
                onClick = onInviteClick,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
        }
    }
}

@Composable
private fun VenueDetailInviteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = KuyButton,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = strings.venue.inviteFriendsButton,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VenueDetailLocationButton(
    onClick: () -> Unit,
    isLoadingRoute: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    OutlinedButton(
        onClick = onClick,
        enabled = !isLoadingRoute,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, KuyOrange),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = KuyOrange,
            disabledContainerColor = Color.White.copy(alpha = 0.8f),
            disabledContentColor = KuyOrange.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        if (isLoadingRoute) {
            CircularProgressIndicator(
                color = KuyOrange,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Text(
                text = strings.venue.directionsButton,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VenuePhotoThumbnail(
    imageUrl: String,
    venueName: String,
    sportCategory: String,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(HomeBlue)
            .border(1.dp, HomeBlue.copy(alpha = 0.9f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isBlank()) {
            VenuePhotoFallbackPlaceholder(sportCategory = sportCategory)
        } else {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = strings.venue.formatVenuePhotoDesc(venueName),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
                error = {
                    VenuePhotoFallbackPlaceholder(sportCategory = sportCategory)
                },
            )
        }
    }
}

@Composable
private fun VenuePhotoFallbackPlaceholder(
    sportCategory: String,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(HomeBlue, HomeNavy),
                ),
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Image,
            contentDescription = null,
            tint = HomeOrange.copy(alpha = 0.85f),
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = localizedVenueCategoryLabel(sportCategory, strings),
            color = HomeText.copy(alpha = 0.85f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Panel State 3 (Mode Rute):
 * judul `"Jarak ke lokasi"`, metrik jarak & estimasi waktu tempuh, serta tombol lebar `"Berhenti"`.
 */
@Composable
fun VenueRoutePanel(
    venue: VenueUiModel,
    routeInfo: RouteInfo?,
    isLoadingRoute: Boolean,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SheetTopShape,
        color = KuyNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = 20.dp,
                    top = 16.dp,
                    end = 20.dp,
                    bottom = 16.dp + bottomContentPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                SheetDragHandle()
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.venue.routePanelTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Text(
                    text = venue.name,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isLoadingRoute && routeInfo == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(HomeBlue)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = strings.venue.calculatingRouteText,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                    )
                }
            } else if (routeInfo != null) {
                val travelIcon = when (routeInfo.travelMode) {
                    TravelMode.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
                    TravelMode.DRIVING -> Icons.Rounded.DirectionsCar
                }
                val travelLabel = when (routeInfo.travelMode) {
                    TravelMode.WALKING -> strings.venue.travelModeWalking
                    TravelMode.DRIVING -> strings.venue.travelModeDriving
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RouteMetricCard(
                        icon = Icons.Rounded.NearMe,
                        value = formatDistance(routeInfo.distanceMeters, language = language),
                        label = strings.venue.routeDistanceLabel,
                        modifier = Modifier.weight(1f),
                    )
                    RouteMetricCard(
                        icon = travelIcon,
                        value = formatDuration(routeInfo.durationMinutes, language = language),
                        label = travelLabel,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (routeInfo.isFallback) {
                    Text(
                        text = strings.venue.routeOfflineFallbackNotice,
                        color = HomeText.copy(alpha = 0.7f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                    )
                }
            } else {
                Text(
                    text = strings.venue.routeUnavailableText,
                    color = HomeText.copy(alpha = 0.75f),
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                )
            }

            Button(
                onClick = onStopClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KuyButton,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = strings.venue.stopRouteButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun RouteMetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = HomeBlue,
        border = BorderStroke(1.dp, KuyButton.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(HomeNavy),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = HomeOrange,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = label,
                    color = HomeText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Bottom Sheet State 4 (Ajak Teman):
 * opsi `"Salin tautan"` dan daftar horizontal `"Bagikan ke"` memakai [KuyUserAvatar].
 */
@Composable
fun VenueShareBottomSheet(
    venue: VenueUiModel,
    recipients: List<ShareRecipient>,
    onCopyLinkClick: () -> Unit,
    onRecipientClick: (ShareRecipient) -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val strings = LocalAppStrings.current
    val localizedCategory = localizedVenueCategoryLabel(venue.sportCategory, strings)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SheetTopShape,
        color = KuyNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = 20.dp,
                    top = 16.dp,
                    end = 20.dp,
                    bottom = 16.dp + bottomContentPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                SheetDragHandle()
                IconButton(
                    onClick = onDismissClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.venue.closeShareContentDescription,
                        tint = HomeText,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.venue.inviteFriendsButton,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Text(
                    text = "${venue.name} • $localizedCategory",
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                onClick = onCopyLinkClick,
                shape = RoundedCornerShape(16.dp),
                color = HomeBlue,
                border = BorderStroke(1.dp, KuyButton.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(HomeNavy),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = strings.venue.copyLinkLabel,
                            tint = HomeOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.venue.copyLinkLabel,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = buildVenueShareLink(venue),
                            color = HomeText.copy(alpha = 0.72f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.venue.shareToSectionTitle,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )

                if (recipients.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HomeBlue.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.venue.emptyShareRecipientsText,
                            color = HomeText.copy(alpha = 0.75f),
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                    ) {
                        items(
                            items = recipients,
                            key = { recipient -> recipient.id },
                        ) { recipient ->
                            ShareRecipientItem(
                                recipient = recipient,
                                onClick = { onRecipientClick(recipient) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareRecipientItem(
    recipient: ShareRecipient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = strings.venue.formatShareToRecipientAction(recipient.name),
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            KuyUserAvatar(
                name = recipient.name,
                size = 54.dp,
                fontSize = 20.sp,
                photoUrl = recipient.avatarUrl,
                backgroundColor = Color(recipient.avatarColorHex),
            )
            if (recipient.isGroup) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(KuyOrange)
                        .border(1.5.dp, KuyNavy, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = strings.venue.groupBadgeContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Text(
            text = recipient.name,
            color = HomeText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(42.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(KuyText.copy(alpha = 0.35f)),
    )
}

/**
 * Tombol bulat melayang bergaya Google Maps (`48.dp`) untuk memusatkan peta ke posisi pengguna.
 */
@Composable
fun VenueMyLocationButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLocationPermissionGranted: Boolean = true,
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = HomeNavy.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.9f)),
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = strings.venue.myLocationContentDescription,
                tint = if (isLocationPermissionGranted) HomeOrange else Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF142133)
@Composable
private fun VenueMyLocationButtonPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VenueMyLocationButton(onClick = {}, isLocationPermissionGranted = true)
            VenueMyLocationButton(onClick = {}, isLocationPermissionGranted = false)
        }
    }
}

@Preview(name = "Header - Member (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueSearchHeaderMemberPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueSearchHeader(
            query = "",
            onQueryChange = {},
            searchResults = DefaultUsuVenues.take(2),
            onSelectVenue = {},
            selectedSportFilter = VenueSportFilter.BADMINTON,
            selectedRadiusFilter = VenueRadiusFilter.KM_3,
            showVenueSettings = false,
        )
    }
}

@Preview(name = "Header - Member (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueSearchHeaderMemberEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueSearchHeader(
            query = "",
            onQueryChange = {},
            searchResults = DefaultUsuVenues.take(2),
            onSelectVenue = {},
            selectedSportFilter = VenueSportFilter.FOOTBALL,
            selectedRadiusFilter = VenueRadiusFilter.KM_3,
            showVenueSettings = false,
        )
    }
}

@Preview(name = "Header - Admin Badge (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueSearchHeaderAdminPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueSearchHeader(
            query = "",
            onQueryChange = {},
            searchResults = DefaultUsuVenues.take(2),
            onSelectVenue = {},
            showVenueSettings = true,
            pendingAdminRequestCount = 3,
            onVenueSettingsClick = {},
        )
    }
}

@Preview(name = "Header - Admin Badge (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueSearchHeaderAdminEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueSearchHeader(
            query = "",
            onQueryChange = {},
            searchResults = DefaultUsuVenues.take(2),
            onSelectVenue = {},
            showVenueSettings = true,
            pendingAdminRequestCount = 3,
            onVenueSettingsClick = {},
        )
    }
}

@Preview(name = "Filter Sheet (ID)", showBackground = true, backgroundColor = 0xFF0B192C)
@Composable
private fun VenueFilterSheetContentPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueFilterSheetContent(
            selectedSportFilter = VenueSportFilter.BADMINTON,
            selectedRadiusFilter = VenueRadiusFilter.KM_3,
            onSportSelected = {},
            onRadiusSelected = {},
            onResetClick = {},
            onApplyClick = {},
            onCloseClick = {},
        )
    }
}

@Preview(name = "Filter Sheet (EN)", showBackground = true, backgroundColor = 0xFF0B192C)
@Composable
private fun VenueFilterSheetContentEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueFilterSheetContent(
            selectedSportFilter = VenueSportFilter.FOOTBALL,
            selectedRadiusFilter = VenueRadiusFilter.KM_3,
            onSportSelected = {},
            onRadiusSelected = {},
            onResetClick = {},
            onApplyClick = {},
            onCloseClick = {},
        )
    }
}

@Preview(name = "Default Panel (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDefaultBottomPanelPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueDefaultBottomPanel()
    }
}

@Preview(name = "Default Panel (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDefaultBottomPanelEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueDefaultBottomPanel()
    }
}

@Preview(name = "Detail Sheet - Expanded (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetExpandedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
        )
    }
}

@Preview(name = "Detail Sheet - Expanded (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetExpandedEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
        )
    }
}

@Preview(name = "Detail Sheet - Business Claim Banner (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetClaimBannerPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
            showClaimBanner = true,
            hasPendingClaimByCurrentUser = false,
            onClaimVenueClick = {},
        )
    }
}

@Preview(name = "Detail Sheet - Business Claim Banner (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetClaimBannerEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
            showClaimBanner = true,
            hasPendingClaimByCurrentUser = false,
            onClaimVenueClick = {},
        )
    }
}

@Preview(name = "Detail Sheet - Pending Claim Banner (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetPendingClaimPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
            showClaimBanner = true,
            hasPendingClaimByCurrentUser = true,
            onClaimVenueClick = {},
        )
    }
}

@Preview(name = "Detail Sheet - Pending Claim Banner (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetPendingClaimEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = true,
            showClaimBanner = true,
            hasPendingClaimByCurrentUser = true,
            onClaimVenueClick = {},
        )
    }
}

@Preview(name = "Detail Sheet - Collapsed Peek (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetCollapsedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = false,
        )
    }
}

@Preview(name = "Detail Sheet - Collapsed Peek (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueDetailBottomSheetCollapsedEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueDetailBottomSheet(
            venue = DefaultUsuVenues.first(),
            onClose = {},
            onInviteClick = {},
            onLocationClick = {},
            isExpanded = false,
        )
    }
}

@Preview(name = "Route Panel (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueRoutePanelPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueRoutePanel(
            venue = DefaultUsuVenues.first(),
            routeInfo = RouteInfo(
                points = listOf(DefaultUsuCoordinate, DefaultUsuVenues.first().coordinate),
                distanceMeters = 1_500.0,
                durationMinutes = 4,
                travelMode = TravelMode.WALKING,
            ),
            isLoadingRoute = false,
            onStopClick = {},
        )
    }
}

@Preview(name = "Route Panel (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueRoutePanelEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueRoutePanel(
            venue = DefaultUsuVenues.first(),
            routeInfo = RouteInfo(
                points = listOf(DefaultUsuCoordinate, DefaultUsuVenues.first().coordinate),
                distanceMeters = 1_500.0,
                durationMinutes = 4,
                travelMode = TravelMode.WALKING,
                isFallback = true,
            ),
            isLoadingRoute = false,
            onStopClick = {},
        )
    }
}

@Preview(name = "Share Sheet (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueShareBottomSheetPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        VenueShareBottomSheet(
            venue = DefaultUsuVenues.first(),
            recipients = listOf(
                ShareRecipient(id = "r1", name = "Budi Santoso", isGroup = false, avatarColorHex = 0xFF59C39CL),
                ShareRecipient(id = "r2", name = "Komunitas Basket USU", isGroup = true, avatarColorHex = 0xFF6B8FF7L),
                ShareRecipient(id = "r3", name = "Siti Aisyah", isGroup = false, avatarColorHex = 0xFFF2B84BL),
            ),
            onCopyLinkClick = {},
            onRecipientClick = {},
            onDismissClick = {},
        )
    }
}

@Preview(name = "Share Sheet (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueShareBottomSheetEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        VenueShareBottomSheet(
            venue = DefaultUsuVenues.first(),
            recipients = listOf(
                ShareRecipient(id = "r1", name = "Budi Santoso", isGroup = false, avatarColorHex = 0xFF59C39CL),
                ShareRecipient(id = "r2", name = "Komunitas Basket USU", isGroup = true, avatarColorHex = 0xFF6B8FF7L),
                ShareRecipient(id = "r3", name = "Siti Aisyah", isGroup = false, avatarColorHex = 0xFFF2B84BL),
            ),
            onCopyLinkClick = {},
            onRecipientClick = {},
            onDismissClick = {},
        )
    }
}
