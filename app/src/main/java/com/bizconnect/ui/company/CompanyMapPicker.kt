package com.bizconnect.ui.company

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.bizconnect.R
import com.bizconnect.ui.components.BizTopBar
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

@Composable
internal fun CompanyMapPicker(
    initialLocation: String,
    onBack: () -> Unit,
    onConfirm: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current

    val coordinates = initialLocation
        .split(",")
        .mapNotNull { it.trim().toDoubleOrNull() }

    val valid = coordinates.size == 2 &&
        coordinates[0] in -85.0..85.0 &&
        coordinates[1] in -180.0..180.0

    val latitude = if (valid) coordinates[0] else 26.2172
    val longitude = if (valid) coordinates[1] else 50.1971

    val mapView = remember(context) {
        Configuration.getInstance().apply {
            userAgentValue = "BizConnect/1.0 (com.bizconnect; Android)"
            osmdroidBasePath = java.io.File(
                context.cacheDir, "company-map"
            ).apply { mkdirs() }
            osmdroidTileCache = java.io.File(
                osmdroidBasePath, "tiles"
            ).apply { mkdirs() }
        }

        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)

            controller.setZoom(if (valid) 16.0 else 12.0)
            controller.setCenter(GeoPoint(latitude, longitude))
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()

        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BizTopBar(
            title = stringResource(R.string.haiat_map_title),
            onBack = onBack
        )

        Text(
            text = stringResource(R.string.haiat_map_hint),
            modifier = Modifier.padding(14.dp),
            fontSize = 14.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )

            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = Color(0xFFC93434),
                modifier = Modifier
                    .offset(y = (-20).dp)
                    .size(48.dp)
            )
        }

        Text(
            text = "© OpenStreetMap contributors · openstreetmap.org/copyright",
            modifier = Modifier.padding(6.dp),
            fontSize = 11.sp,
            color = Color.DarkGray
        )

        Button(
            onClick = {
                val center = mapView.mapCenter

                val location = String.format(
                    Locale.US,
                    "%.6f, %.6f",
                    center.latitude,
                    center.longitude
                )

                onConfirm(location)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(52.dp)
        ) {
            Text(stringResource(R.string.haiat_map_confirm))
        }
    }
}