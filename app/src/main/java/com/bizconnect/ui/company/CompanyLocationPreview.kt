package com.bizconnect.ui.company

import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.bizconnect.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

internal fun companyCoordinates(value: String): GeoPoint? {
    val parts = value.split(",")
    if (parts.size != 2) return null

    val lat = parts[0].trim().toDoubleOrNull() ?: return null
    val lon = parts[1].trim().toDoubleOrNull() ?: return null

    if (lat !in -85.0..85.0 || lon !in -180.0..180.0) return null

    return GeoPoint(lat, lon)
}

@Suppress("DEPRECATION")
@Composable
internal fun CompanyLocationPreview(
    location: String,
    showMap: Boolean = true
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val point = remember(location) {
        companyCoordinates(location)
    }

    if (point == null) {
        if (location.isNotBlank()) {
            Text(
                text = "📍 $location",
                fontSize = 13.sp
            )
        }
        return
    }

    val loading = stringResource(R.string.haiat_address_loading)
    val fallback = stringResource(R.string.haiat_address_selected)

    var address by remember(location, locale, loading) {
        mutableStateOf(loading)
    }

    LaunchedEffect(location, locale, fallback) {
        address = loading

        val result = withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) {
                    return@withContext null
                }

                val geocoder = Geocoder(context, locale)

                val item = geocoder.getFromLocation(
                    point.latitude,
                    point.longitude,
                    1
                )?.firstOrNull()

                val separator =
                    if (locale.language == "ar") "، " else ", "

                listOfNotNull(
                    item?.locality ?: item?.subAdminArea,
                    item?.subLocality,
                    item?.thoroughfare
                )
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(separator)
                    .ifBlank { null }

            } catch (_: java.io.IOException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        address = result ?: fallback
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "📍 $address",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary
        )

        if (showMap) {
            val map = remember(context, location) {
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
                    setMultiTouchControls(false)
                    zoomController.setVisibility(
                        org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER
                    )
                    controller.setZoom(16.0)
                    controller.setCenter(point)
                    setOnTouchListener { _, _ -> true }
                }
            }

            DisposableEffect(map) {
                map.onResume()
                onDispose {
                    map.onPause()
                    map.onDetach()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF4EAD4)),
                contentAlignment = Alignment.Center
            ) {
                key(location) {
                    AndroidView(
                        factory = { map },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = address,
                    tint = Color(0xFFC93434),
                    modifier = Modifier
                        .offset(y = (-16).dp)
                        .size(38.dp)
                )

                Text(
                    text = "© OpenStreetMap contributors",
                    fontSize = 10.sp,
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(3.dp)
                )
            }
        }
    }
}