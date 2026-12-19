package com.klaudjoshkurta.qlabs.feature.deaddrops.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.feature.deaddrops.DeadDropItemState
import com.klaudjoshkurta.qlabs.feature.deaddrops.DeadDropsViewModel
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Icon as MapIcon
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.OnMapReadyCallback
import org.maplibre.android.maps.Style

// Swapping the brightness range inverts the light OSM tiles into a dark map.
private const val OSM_STYLE_JSON = """
{
  "version": 8,
  "sources": {
    "osm-raster-tiles": {
      "type": "raster",
      "tiles": [
        "https://tile.openstreetmap.org/{z}/{x}/{y}.png"
      ],
      "tileSize": 256,
      "attribution": "© OpenStreetMap contributors"
    }
  },
  "layers": [
    {
      "id": "osm-raster-layer",
      "type": "raster",
      "source": "osm-raster-tiles",
      "minzoom": 0,
      "maxzoom": 19,
      "paint": {
        "raster-saturation": -1,
        "raster-brightness-min": 0.9,
        "raster-brightness-max": 0.06
      }
    }
  ]
}
"""

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun DeadDropsScreen(
    viewModel: DeadDropsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    val deadDrops by viewModel.deadDropsWithProximity.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val selectedDrop by viewModel.selectedDrop.collectAsStateWithLifecycle()
    val isCreatingDrop by viewModel.isCreatingDrop.collectAsStateWithLifecycle()

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        if (locationPermissionState.status.isGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.updateUserLocation(location)
                } else {
                    val mock = Location("mock").apply {
                        latitude = 51.4875
                        longitude = -0.1246
                    }
                    viewModel.updateUserLocation(mock)
                }
            }
        }
    }

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            fetchLocation()
        }
    }

    if (!locationPermissionState.status.isGranted) {
        LocationRationaleScreen(
            onRequestPermission = { locationPermissionState.launchPermissionRequest() },
            onAbort = onNavigateBack,
            modifier = modifier
        )
        return
    }

    FieldScaffold(
        crumb = "Universal Exports",
        title = "Dead Drops",
        onBack = onNavigateBack,
        modifier = modifier,
        actions = {
            IconButton(onClick = { fetchLocation() }) {
                Icon(Icons.Rounded.MyLocation, contentDescription = "Update my location", tint = Teal)
            }
        }
    ) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            MapLibreMapView(
                deadDrops = deadDrops,
                userLocation = userLocation,
                onMarkerClick = { viewModel.selectDrop(it) },
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = "© OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                color = Bone,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Ink.copy(alpha = 0.8f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        DropList(deadDrops, onSelect = { viewModel.selectDrop(it) })
        QLabsButton(
            onClick = { viewModel.setCreatingDrop(true) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.AddLocation, contentDescription = null)
            Text("Leave a drop here")
        }
    }

    selectedDrop?.let { drop ->
        DropDialog(
            drop = drop,
            onDismiss = { viewModel.selectDrop(null) },
            onDelete = { viewModel.deleteDeadDrop(drop.deadDrop.id) }
        )
    }

    if (isCreatingDrop) {
        val latitude = userLocation?.latitude ?: 51.4875
        val longitude = userLocation?.longitude ?: -0.1246
        CreateDropDialog(
            latitude = latitude,
            longitude = longitude,
            onDismiss = { viewModel.setCreatingDrop(false) },
            onCreate = { note, creator -> viewModel.createDeadDrop(latitude, longitude, note, creator) }
        )
    }
}

private fun distanceLabel(meters: Float): String = when {
    meters == Float.MAX_VALUE -> "Distance unknown"
    meters < 1000f -> "${meters.toInt()} m"
    else -> "%.1f km".format(meters / 1000f)
}

/** Drops listed as objectives, nearest first. */
@Composable
private fun DropList(drops: List<DeadDropItemState>, onSelect: (DeadDropItemState) -> Unit) {
    val sorted = drops.sortedBy { it.distanceMeters }
    val listState = rememberLazyListState()

    // A keyed list holds its place when a row moves above it, which would hide a new or nearer drop.
    val nearestId = sorted.firstOrNull()?.deadDrop?.id
    val newestId = drops.maxOfOrNull { it.deadDrop.id }
    var nearestSeenId by rememberSaveable { mutableStateOf<Long?>(null) }
    var newestSeenId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(nearestId, newestId) {
        if (nearestId == null || newestId == null) return@LaunchedEffect
        val seen = newestSeenId
        if (seen != null && newestId > seen) {
            listState.requestScrollToItem(sorted.indexOfFirst { it.deadDrop.id == newestId })
        } else if (nearestId != nearestSeenId) {
            listState.requestScrollToItem(0)
        }
        nearestSeenId = nearestId
        newestSeenId = maxOf(newestId, seen ?: newestId)
    }

    Column(Modifier.fillMaxWidth()) {
        DataStrip(left = "Drops", right = "${drops.count { it.isUnlocked }} of ${drops.size} in range")
        if (drops.isEmpty()) {
            Text(
                "No drops yet. Leave one where you're standing.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ash,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
            )
        }
        LazyColumn(Modifier.heightIn(max = 190.dp), state = listState) {
            items(sorted, key = { it.deadDrop.id }) { drop ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(drop) }
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ObjectiveMarker(color = if (drop.isUnlocked) Teal else Ash)
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(start = 14.dp)
                    ) {
                        Text("From ${drop.deadDrop.creator}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            distanceLabel(drop.distanceMeters),
                            style = MaterialTheme.typography.bodySmall,
                            color = Ash
                        )
                    }
                    Tag(
                        if (drop.isUnlocked) "In range" else "Locked",
                        tone = if (drop.isUnlocked) TagTone.Teal else TagTone.Dark
                    )
                }
                HorizontalDivider(color = Hairline)
            }
        }
    }
}

@Composable
private fun DropDialog(drop: DeadDropItemState, onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (drop.isUnlocked) ObjectiveMarker(size = 28.dp)
            else Icon(Icons.Rounded.Lock, contentDescription = null, tint = Ash)
        },
        title = { Text(if (drop.isUnlocked) "DROP OPEN" else "DROP LOCKED") },
        text = {
            Column {
                ReadoutRow("From", drop.deadDrop.creator)
                ReadoutRow("Distance", distanceLabel(drop.distanceMeters))
                Spacer(Modifier.height(16.dp))
                if (drop.isUnlocked) {
                    Text(drop.deadDrop.note, style = MaterialTheme.typography.bodyLarge, color = Bone)
                } else {
                    Text("Get within 50 metres to read this note.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = Alarm)) {
                Text("Delete drop")
            }
        }
    )
}

@Composable
private fun CreateDropDialog(
    latitude: Double,
    longitude: Double,
    onDismiss: () -> Unit,
    onCreate: (note: String, creator: String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    var creator by remember { mutableStateOf("Agent 007") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("LEAVE A DROP") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "%.5f, %.5f".format(latitude, longitude),
                    style = MaterialTheme.typography.titleSmall,
                    color = Teal
                )
                OutlinedTextField(
                    value = creator,
                    onValueChange = { creator = it },
                    label = { Text("From") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(note, creator) }, enabled = note.isNotBlank()) { Text("Leave drop") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/** Diamond map pin matching [ObjectiveMarker]. */
private fun markerIcon(context: Context, color: Color): MapIcon {
    val scale = context.resources.displayMetrics.density
    val size = (34 * scale).toInt()
    val middle = size / 2f
    val half = 9 * scale
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    Canvas(bitmap).apply {
        rotate(45f, middle, middle)
        paint.color = Ink.copy(alpha = 0.85f).toArgb()
        drawRect(middle - half, middle - half, middle + half, middle + half, paint)
        paint.color = color.toArgb()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2 * scale
        drawRect(middle - half, middle - half, middle + half, middle + half, paint)
        paint.style = Paint.Style.FILL
        drawCircle(middle, middle, 3 * scale, paint)
    }
    return IconFactory.getInstance(context).fromBitmap(bitmap)
}

@Composable
fun MapLibreMapView(
    deadDrops: List<DeadDropItemState>,
    userLocation: Location?,
    onMarkerClick: (DeadDropItemState) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    remember {
        MapLibre.getInstance(context)
    }

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    val openIcon = remember { markerIcon(context, Teal) }
    val lockedIcon = remember { markerIcon(context, Bone) }

    DisposableEffect(mapView) {
        onDispose {
            mapView.onDestroy()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    ) { view ->
        view.getMapAsync(object : OnMapReadyCallback {
            override fun onMapReady(map: MapLibreMap) {
                map.setStyle(
                    Style.Builder().fromJson(OSM_STYLE_JSON),
                    object : Style.OnStyleLoaded {
                        override fun onStyleLoaded(style: Style) {
                            map.clear()
                            val dropsByMarker = mutableMapOf<Long, DeadDropItemState>()
                            for (dropState in deadDrops) {
                                val drop = dropState.deadDrop
                                val markerOptions = MarkerOptions()
                                    .position(LatLng(drop.latitude, drop.longitude))
                                    .icon(if (dropState.isUnlocked) openIcon else lockedIcon)
                                dropsByMarker[map.addMarker(markerOptions).id] = dropState
                            }
                            map.setOnMarkerClickListener { marker ->
                                dropsByMarker[marker.id]?.let(onMarkerClick)
                                true
                            }

                            userLocation?.let { loc ->
                                map.animateCamera(
                                    CameraUpdateFactory.newLatLngZoom(
                                        LatLng(loc.latitude, loc.longitude),
                                        14.0
                                    )
                                )
                            }
                        }
                    }
                )
            }
        })
    }
}
