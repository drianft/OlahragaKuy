package com.example.olahragakuy.pages.business

import android.Manifest
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.olahragakuy.pages.venuefinder.DefaultUsuCoordinate
import com.example.olahragakuy.pages.venuefinder.GeoCoordinate
import com.example.olahragakuy.pages.venuefinder.MapBackgroundColor
import com.example.olahragakuy.pages.venuefinder.OpenFreeMapFiordStyleUri
import com.example.olahragakuy.pages.venuefinder.applyDarkNavyMapTheme
import com.example.olahragakuy.pages.venuefinder.configureMapLibreMap
import com.example.olahragakuy.pages.venuefinder.fetchCurrentUserLocation
import com.example.olahragakuy.pages.venuefinder.findLifecycleOwner
import com.example.olahragakuy.pages.venuefinder.hasLocationPermission
import com.example.olahragakuy.ui.components.KuyFloatingMapBackButton
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.venue
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale

private val MiniMapShape = RoundedCornerShape(16.dp)
private val PickerBottomSheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

fun formatBusinessCoordinate(coordinate: GeoCoordinate): String =
    String.format(Locale.US, "%.5f, %.5f", coordinate.latitude, coordinate.longitude)

/**
 * Kotak pratinjau peta MapLibre dark navy non-interaktif dengan pin lokasi oranye di tengah.
 * Menggunakan `textureMode(true)` saat runtime agar aman dirender di dalam layar scrollable
 * atau overlay, dan memakai placeholder vektor dark navy saat `@Preview`.
 */
@Composable
fun BusinessVenueMiniMap(
    coordinate: GeoCoordinate,
    modifier: Modifier = Modifier,
    zoom: Double = 15.4,
    height: Dp = 164.dp,
    overlayHint: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val safeCoordinate = if (isValidBusinessCoordinate(coordinate)) coordinate else DefaultUsuCoordinate

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(MiniMapShape)
            .background(MapBackgroundColor)
            .border(1.dp, HomeBlue, MiniMapShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        if (LocalInspectionMode.current) {
            BusinessMiniMapPlaceholderGrid(modifier = Modifier.fillMaxSize())
            Text(
                text = strings.venue.mapPreviewPlaceholderLabel,
                color = HomeText.copy(alpha = 0.6f),
                fontFamily = Poppins,
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        } else {
            BusinessTextureMapLibreView(
                initialCenter = safeCoordinate,
                initialZoom = zoom,
                interactive = false,
                centerCoordinate = safeCoordinate,
                onCameraTargetChanged = null,
                modifier = Modifier.fillMaxSize(),
            )
        }

        BusinessCenterLocationPin(
            modifier = Modifier.offset(y = (-10).dp),
        )

        if (!overlayHint.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HomeNavy.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.75f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            ) {
                Text(
                    text = overlayHint,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

/**
 * Dialog pemilih titik koordinat interaktif full-screen berbasis MapLibre GL dark navy:
 * - Pin crosshair oranye tetap di tengah layar dan membaca `cameraPosition.target` secara real-time.
 * - Tombol melayang `"Gunakan Lokasi Saya"` memakai [fetchCurrentUserLocation] dengan izin runtime
 *   dan fallback ke kawasan USU Medan.
 * - Tombol konfirmasi penuh oranye `"Pilih Lokasi Ini"`.
 */
@Composable
fun BusinessMapPinPickerDialog(
    initialCoordinate: GeoCoordinate = DefaultUsuCoordinate,
    onDismiss: () -> Unit,
    onConfirmCoordinate: (GeoCoordinate) -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    val startCoordinate = remember(initialCoordinate) {
        if (isValidBusinessCoordinate(initialCoordinate)) initialCoordinate else DefaultUsuCoordinate
    }
    var selectedCoordinate by remember(startCoordinate) { mutableStateOf(startCoordinate) }
    var cameraMoveTarget by remember { mutableStateOf<GeoCoordinate?>(null) }
    var isLocatingUser by remember { mutableStateOf(false) }
    var cancelActiveLocation by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun requestCurrentDeviceLocation() {
        if (isPreview) {
            selectedCoordinate = DefaultUsuCoordinate
            return
        }
        cancelActiveLocation?.invoke()
        isLocatingUser = true
        cancelActiveLocation = fetchCurrentUserLocation(
            context = context,
            onLocationResolved = { resolved, isFallback ->
                isLocatingUser = false
                selectedCoordinate = resolved
                cameraMoveTarget = resolved
                if (isFallback) {
                    val resolvedLanguage = AppLanguageHolder.resolve(context)
                    Toast.makeText(
                        context,
                        if (resolvedLanguage == AppLanguage.EN) {
                            "GPS unavailable, using default USU Medan area"
                        } else {
                            "GPS belum tersedia, menggunakan titik default kawasan USU Medan"
                        },
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grantResults ->
        val granted = grantResults[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grantResults[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestCurrentDeviceLocation()
        } else {
            isLocatingUser = false
            selectedCoordinate = DefaultUsuCoordinate
            cameraMoveTarget = DefaultUsuCoordinate
            val resolvedLanguage = AppLanguageHolder.resolve(context)
            Toast.makeText(
                context,
                if (resolvedLanguage == AppLanguage.EN) {
                    "Location permission denied, using default USU Medan area"
                } else {
                    "Izin lokasi ditolak, menggunakan titik default kawasan USU Medan"
                },
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cancelActiveLocation?.invoke()
            cancelActiveLocation = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            if (isPreview) {
                BusinessMiniMapPlaceholderGrid(modifier = Modifier.fillMaxSize())
                Text(
                    text = strings.business.mapPinPickerPreviewPlaceholder,
                    color = HomeText.copy(alpha = 0.65f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 70.dp),
                )
            } else {
                BusinessTextureMapLibreView(
                    initialCenter = startCoordinate,
                    initialZoom = 16.0,
                    interactive = true,
                    centerCoordinate = cameraMoveTarget,
                    onCameraTargetChanged = { coord ->
                        selectedCoordinate = coord
                        cameraMoveTarget = null
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Pin crosshair oranye tetap di tengah layar
            BusinessCrosshairPin(
                modifier = Modifier.align(Alignment.Center),
            )

            // Header atas dengan tombol kembali & petunjuk singkat
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KuyFloatingMapBackButton(
                    onClick = onDismiss,
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (language == AppLanguage.EN) {
                            "Drag map to pick location"
                        } else {
                            "Geser peta untuk memilih titik"
                        },
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            // Tombol melayang "Gunakan Lokasi Saya" + panel konfirmasi bawah
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                Surface(
                    onClick = {
                        if (isPreview) {
                            requestCurrentDeviceLocation()
                        } else if (hasLocationPermission(context)) {
                            requestCurrentDeviceLocation()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                ),
                            )
                        }
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = HomeNavy.copy(alpha = 0.94f),
                    border = BorderStroke(1.2.dp, HomeOrange),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 16.dp, bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (isLocatingUser) {
                            CircularProgressIndicator(
                                color = HomeOrange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = strings.business.useMyLocationButton,
                                tint = HomeOrange,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = strings.business.useMyLocationButton,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PickerBottomSheetShape,
                    color = HomeNavy,
                    border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.8f)),
                    shadowElevation = 12.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Selected Coordinates"
                                } else {
                                    "Koordinat Terpilih"
                                },
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = HomeBlue.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, HomeBlue),
                            ) {
                                Text(
                                    text = formatBusinessCoordinate(selectedCoordinate),
                                    color = KuyOrange,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Button(
                            onClick = { onConfirmCoordinate(selectedCoordinate) },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.business.selectThisLocationButton,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessCenterLocationPin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = HomeOrange,
            modifier = Modifier.size(36.dp),
        )
        Box(
            modifier = Modifier
                .offset(y = (-4).dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

@Composable
private fun BusinessCrosshairPin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        // Cincin crosshair kecil tepat di titik pusat koordinat
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(HomeOrange.copy(alpha = 0.25f))
                .border(1.5.dp, HomeOrange, CircleShape),
        )
        BusinessCenterLocationPin(
            modifier = Modifier.offset(y = (-16).dp),
        )
    }
}

@Composable
private fun BusinessMiniMapPlaceholderGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(MapBackgroundColor)) {
        val roadColor = Color(0xFF283F5D)
        val majorRoad = Color(0xFF355075)
        val step = 28.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(roadColor, Offset(x, 0f), Offset(x, size.height), 1.2.dp.toPx())
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(roadColor, Offset(0f, y), Offset(size.width, y), 1.2.dp.toPx())
            y += step
        }
        drawLine(
            color = majorRoad,
            start = Offset(0f, size.height * 0.30f),
            end = Offset(size.width, size.height * 0.72f),
            strokeWidth = 3.dp.toPx(),
        )
        drawLine(
            color = majorRoad,
            start = Offset(size.width * 0.66f, 0f),
            end = Offset(size.width * 0.28f, size.height),
            strokeWidth = 2.5.dp.toPx(),
        )
    }
}

/**
 * Wrapper MapLibre GL dengan `textureMode(true)` dan tema dark navy.
 * Lifecycle dikelola aman melalui [Context.findLifecycleOwner] tanpa `LocalLifecycleOwner`.
 */
@Composable
private fun BusinessTextureMapLibreView(
    initialCenter: GeoCoordinate,
    initialZoom: Double,
    interactive: Boolean,
    centerCoordinate: GeoCoordinate?,
    onCameraTargetChanged: ((GeoCoordinate) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context.findLifecycleOwner() }

    val mapView = remember(context) {
        MapLibre.getInstance(context)
        createBusinessTextureMapView(
            context = context,
            initialCenter = initialCenter,
            initialZoom = initialZoom,
            interactive = interactive,
        )
    }

    var mapLibreMap by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }

    DisposableEffect(mapView, lifecycleOwner) {
        var isCreated = false
        var isStarted = false
        var isResumed = false
        var isDestroyed = false

        fun moveToCreated() {
            if (!isCreated && !isDestroyed) {
                mapView.onCreate(null)
                isCreated = true
            }
        }

        fun moveToStarted() {
            moveToCreated()
            if (!isStarted && !isDestroyed) {
                mapView.onStart()
                isStarted = true
            }
        }

        fun moveToResumed() {
            moveToStarted()
            if (!isResumed && !isDestroyed) {
                mapView.onResume()
                isResumed = true
            }
        }

        fun moveToPaused() {
            if (isResumed) {
                mapView.onPause()
                isResumed = false
            }
        }

        fun moveToStopped() {
            moveToPaused()
            if (isStarted) {
                mapView.onStop()
                isStarted = false
            }
        }

        fun moveToDestroyed() {
            moveToStopped()
            if (isCreated && !isDestroyed) {
                mapView.onDestroy()
                isDestroyed = true
            }
        }

        fun emitCurrentCameraTarget() {
            val target = mapLibreMap?.cameraPosition?.target ?: return
            val coord = GeoCoordinate(target.latitude, target.longitude)
            if (isValidBusinessCoordinate(coord)) {
                onCameraTargetChanged?.invoke(coord)
            }
        }

        val cameraMoveListener = MapLibreMap.OnCameraMoveListener {
            emitCurrentCameraTarget()
        }

        val cameraIdleListener = MapLibreMap.OnCameraIdleListener {
            emitCurrentCameraTarget()
        }

        val mapClickListener = MapLibreMap.OnMapClickListener { latLng ->
            if (interactive) {
                mapLibreMap?.animateCamera(CameraUpdateFactory.newLatLng(latLng), 280)
                val coord = GeoCoordinate(latLng.latitude, latLng.longitude)
                if (isValidBusinessCoordinate(coord)) {
                    onCameraTargetChanged?.invoke(coord)
                }
                true
            } else {
                false
            }
        }

        val lifecycle = lifecycleOwner?.lifecycle
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> moveToCreated()
                Lifecycle.Event.ON_START -> moveToStarted()
                Lifecycle.Event.ON_RESUME -> moveToResumed()
                Lifecycle.Event.ON_PAUSE -> moveToPaused()
                Lifecycle.Event.ON_STOP -> moveToStopped()
                Lifecycle.Event.ON_DESTROY -> moveToDestroyed()
                else -> Unit
            }
        }

        val componentCallbacks = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit

            @Deprecated("Deprecated in Java")
            override fun onLowMemory() {
                if (!isDestroyed) mapView.onLowMemory()
            }

            override fun onTrimMemory(level: Int) {
                if (!isDestroyed && level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
                    mapView.onLowMemory()
                }
            }
        }

        val appContext = context.applicationContext
        appContext.registerComponentCallbacks(componentCallbacks)
        if (lifecycle != null) {
            lifecycle.addObserver(lifecycleObserver)
        } else {
            moveToResumed()
        }
        moveToCreated()

        mapView.getMapAsync { map ->
            if (isDestroyed) return@getMapAsync
            configureMapLibreMap(map)
            if (!interactive) {
                map.uiSettings.apply {
                    isScrollGesturesEnabled = false
                    isZoomGesturesEnabled = false
                    isRotateGesturesEnabled = false
                    isDoubleTapGesturesEnabled = false
                    isQuickZoomGesturesEnabled = false
                }
            } else {
                map.addOnCameraMoveListener(cameraMoveListener)
                map.addOnCameraIdleListener(cameraIdleListener)
                map.addOnMapClickListener(mapClickListener)
            }
            mapLibreMap = map
            map.setStyle(Style.Builder().fromUri(OpenFreeMapFiordStyleUri)) { style ->
                if (isDestroyed) return@setStyle
                applyDarkNavyMapTheme(style)
            }
        }

        onDispose {
            mapLibreMap?.let { map ->
                if (interactive) {
                    map.removeOnCameraMoveListener(cameraMoveListener)
                    map.removeOnCameraIdleListener(cameraIdleListener)
                    map.removeOnMapClickListener(mapClickListener)
                }
            }
            mapLibreMap = null
            lifecycle?.removeObserver(lifecycleObserver)
            appContext.unregisterComponentCallbacks(componentCallbacks)
            moveToDestroyed()
        }
    }

    LaunchedEffect(mapLibreMap, centerCoordinate) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val target = centerCoordinate ?: return@LaunchedEffect
        if (isValidBusinessCoordinate(target)) {
            if (interactive) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(target.latitude, target.longitude),
                        initialZoom,
                    ),
                    350,
                )
            } else {
                map.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(target.latitude, target.longitude),
                        initialZoom,
                    ),
                )
            }
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
    )
}

private fun createBusinessTextureMapView(
    context: Context,
    initialCenter: GeoCoordinate,
    initialZoom: Double,
    interactive: Boolean,
): MapView {
    val options = MapLibreMapOptions.createFromAttributes(context)
        .textureMode(true)
        .foregroundLoadColor(MapBackgroundColor.toArgb())
        .compassEnabled(false)
        .logoEnabled(false)
        .attributionEnabled(false)
        .scrollGesturesEnabled(interactive)
        .zoomGesturesEnabled(interactive)
        .rotateGesturesEnabled(false)
        .tiltGesturesEnabled(false)
        .doubleTapGesturesEnabled(interactive)
        .quickZoomGesturesEnabled(interactive)
        .camera(
            CameraPosition.Builder()
                .target(LatLng(initialCenter.latitude, initialCenter.longitude))
                .zoom(initialZoom)
                .build(),
        )
    return MapView(context, options).apply {
        setBackgroundColor(MapBackgroundColor.toArgb())
    }
}

@Preview(name = "Business Mini Map - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueMiniMapPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            BusinessVenueMiniMap(
                coordinate = DefaultUsuCoordinate,
                overlayHint = "Ketuk untuk ubah titik",
                onClick = {},
            )
        }
    }
}

@Preview(name = "Business Mini Map - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueMiniMapEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            BusinessVenueMiniMap(
                coordinate = DefaultUsuCoordinate,
                overlayHint = "Tap to change pin",
                onClick = {},
            )
        }
    }
}

@Preview(name = "Business Map Pin Picker - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessMapPinPickerDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessMapPinPickerDialog(
            initialCoordinate = DefaultUsuCoordinate,
            onDismiss = {},
            onConfirmCoordinate = {},
        )
    }
}

@Preview(name = "Business Map Pin Picker - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessMapPinPickerDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessMapPinPickerDialog(
            initialCoordinate = DefaultUsuCoordinate,
            onDismiss = {},
            onConfirmCoordinate = {},
        )
    }
}
