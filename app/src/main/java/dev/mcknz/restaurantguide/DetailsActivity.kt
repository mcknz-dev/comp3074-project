package dev.mcknz.restaurantguide

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import dev.mcknz.restaurantguide.data.AppDatabase
import dev.mcknz.restaurantguide.data.Restaurant
import kotlinx.coroutines.launch

// Details screen for one restaurant
class DetailsActivity : AppCompatActivity() {

    private var restaurant: Restaurant? = null
    private var restaurantId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Details"

        val id = intent.getIntExtra("restaurant_id", -1)
        if (id == -1) {
            Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        restaurantId = id
        loadRestaurant()

        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("restaurant_id", id)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete restaurant?")
                .setMessage("This cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    lifecycleScope.launch {
                        restaurant?.let { AppDatabase.get(this@DetailsActivity).restaurantDao().delete(it) }
                        finish()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        findViewById<Button>(R.id.btnMap).setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            intent.putExtra("restaurant_id", id)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnDirections).setOnClickListener {
            openDirections()
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            shareByEmail()
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload in case it was edited
        if (restaurantId != -1) loadRestaurant()
    }

    private fun loadRestaurant() {
        lifecycleScope.launch {
            restaurant = AppDatabase.get(this@DetailsActivity).restaurantDao().getById(restaurantId)
            val r = restaurant
            if (r == null) {
                Toast.makeText(this@DetailsActivity, "Restaurant not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            findViewById<TextView>(R.id.detailName).text = r.name
            findViewById<TextView>(R.id.detailAddress).text = r.address
            findViewById<TextView>(R.id.detailPhone).text = r.phone.ifEmpty { "No phone saved" }
            findViewById<TextView>(R.id.detailDescription).text = r.description.ifEmpty { "No description yet." }
            findViewById<TextView>(R.id.detailTags).text = r.tags.ifEmpty { "No tags yet" }
            findViewById<RatingBar>(R.id.detailRating).rating = r.rating.toFloat()
        }
    }

    private fun openDirections() {
        val r = restaurant ?: return
        // Open directions in Google Maps
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(r.address))
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Open in browser if there is no Maps app
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }

    private fun shareByEmail() {
        val r = restaurant ?: return
        val body = "${r.name}\n${r.address}\nPhone: ${r.phone}\nRating: ${r.rating}/5 stars\nTags: ${r.tags}\n\n${r.description}"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, "Restaurant: ${r.name}")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            startActivity(Intent.createChooser(intent, "Share by email"))
        } catch (e: Exception) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
