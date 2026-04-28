package com.usayeedautomotives.carlauncher.map

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun OsmMapHost(
    modifier: Modifier = Modifier,
    centerLat: Double = 24.8607,
    centerLon: Double = 67.0011,
    zoom: Double = 14.0
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val mapView = remember {
        createOsmMapView(context, centerLat, centerLon, zoom)
    }

    DisposableEffect(lifecycle, mapView) {
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                mapView.onResume()
            }

            override fun onPause(owner: LifecycleOwner) {
                mapView.onPause()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                mapView.onDetach()
            }
        }

        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = {
            it.controller.setZoom(zoom)
            it.controller.setCenter(org.osmdroid.util.GeoPoint(centerLat, centerLon))
        }
    )
}

private fun createOsmMapView(
    context: Context,
    centerLat: Double,
    centerLon: Double,
    zoom: Double
): MapView {
    Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))

    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        isTilesScaledToDpi = true
        controller.setZoom(zoom)
        controller.setCenter(org.osmdroid.util.GeoPoint(centerLat, centerLon))
        setBackgroundColor(android.graphics.Color.BLACK)

        val marker = Marker(this)
        marker.position = org.osmdroid.util.GeoPoint(centerLat, centerLon)
        marker.title = "Vehicle"
        overlays.add(marker)
    }
}
