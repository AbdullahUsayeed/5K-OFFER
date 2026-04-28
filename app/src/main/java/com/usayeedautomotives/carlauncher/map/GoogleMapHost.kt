package com.usayeedautomotives.carlauncher.map

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions

@Composable
fun GoogleMapHost(
    modifier: Modifier = Modifier,
    centerLat: Double = 24.8607,
    centerLon: Double = 67.0011,
    zoom: Float = 14f
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var googleMap: GoogleMap? = null

    val mapView = remember {
        MapsInitializer.initialize(context)
        val options = GoogleMapOptions().mapToolbarEnabled(false)
        MapView(context, options).apply {
            onCreate(Bundle())
            getMapAsync { map ->
                googleMap = map
                val center = LatLng(centerLat, centerLon)
                val camera = CameraPosition.Builder()
                    .target(center)
                    .zoom(zoom)
                    .build()
                map.moveCamera(CameraUpdateFactory.newCameraPosition(camera))
                map.uiSettings.isCompassEnabled = true
                map.uiSettings.isMapToolbarEnabled = false
                map.uiSettings.isMyLocationButtonEnabled = false
                map.setMapStyle(MapStyleOptions(GOOGLE_DARK_STYLE_JSON))
                map.clear()
                map.addMarker(MarkerOptions().position(center).title("Vehicle"))
            }
        }
    }

    DisposableEffect(lifecycle, mapView) {
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                mapView.onStart()
            }

            override fun onResume(owner: LifecycleOwner) {
                mapView.onResume()
            }

            override fun onPause(owner: LifecycleOwner) {
                mapView.onPause()
            }

            override fun onStop(owner: LifecycleOwner) {
                mapView.onStop()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                mapView.onDestroy()
            }
        }

        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = {
            val center = LatLng(centerLat, centerLon)
            googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(center, zoom))
        }
    )
}

private const val GOOGLE_DARK_STYLE_JSON = """[
  { "elementType": "geometry", "stylers": [{ "color": "#212121" }] },
  { "elementType": "labels.text.fill", "stylers": [{ "color": "#ffffff" }] },
  { "elementType": "labels.text.stroke", "stylers": [{ "color": "#212121" }, { "visibility": "on" }, { "weight": 2 }] },
  { "featureType": "road", "elementType": "geometry", "stylers": [{ "color": "#373737" }] },
  { "featureType": "road", "elementType": "labels.text.fill", "stylers": [{ "color": "#8f8f8f" }] },
  { "featureType": "water", "elementType": "geometry", "stylers": [{ "color": "#0e1626" }] },
  { "featureType": "poi", "elementType": "labels.text.fill", "stylers": [{ "color": "#9e9e9e" }] }
]"""
