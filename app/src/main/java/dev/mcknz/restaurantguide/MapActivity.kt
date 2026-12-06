package dev.mcknz.restaurantguide

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import dev.mcknz.restaurantguide.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

// Full screen map for one restaurant
// PLACE YOUR API KEY HERE - see strings.xml, needed for the map to show
class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private var address: String = ""
    private var restaurantName: String = ""
    private var map: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Map"

        val id = intent.getIntExtra("restaurant_id", -1)
        lifecycleScope.launch {
            val r = if (id == -1) null else AppDatabase.get(this@MapActivity).restaurantDao().getById(id)
            address = r?.address ?: ""
            restaurantName = r?.name ?: "Restaurant"
            val fragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
            fragment.getMapAsync(this@MapActivity)
        }

        findViewById<Button>(R.id.btnDirectionsFromMap).setOnClickListener {
            if (address.isEmpty()) return@setOnClickListener
            val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(address))
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.google.android.apps.maps")
            try {
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            try { map?.isMyLocationEnabled = true } catch (e: SecurityException) { /* ignore */ }
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
        }
        lifecycleScope.launch {
            val point = geocode(address)
            val markerPoint = point ?: LatLng(43.6532, -79.3832) // Toronto if address not found
            map?.addMarker(MarkerOptions().position(markerPoint).title(restaurantName))
            map?.moveCamera(CameraUpdateFactory.newLatLngZoom(markerPoint, 15f))
            if (point == null && address.isNotEmpty()) {
                Toast.makeText(this@MapActivity, "Could not find that address — showing downtown Toronto", Toast.LENGTH_LONG).show()
            }
        }
    }

    private suspend fun geocode(query: String): LatLng? = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext null
        try {
            @Suppress("DEPRECATION")
            val results = Geocoder(this@MapActivity, Locale.getDefault()).getFromLocationName(query, 1)
            if (!results.isNullOrEmpty()) {
                LatLng(results[0].latitude, results[0].longitude)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
