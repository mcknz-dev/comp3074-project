package dev.mcknz.restaurantguide

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import dev.mcknz.restaurantguide.data.AppDatabase
import dev.mcknz.restaurantguide.data.Restaurant
import kotlinx.coroutines.launch

// Add a new restaurant, or edit one that already exists
class AddEditActivity : AppCompatActivity() {

    private var editingId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        editingId = intent.getIntExtra("restaurant_id", -1)
        title = if (editingId == -1) "Add restaurant" else "Edit restaurant"

        val nameBox = findViewById<EditText>(R.id.inputName)
        val addressBox = findViewById<EditText>(R.id.inputAddress)
        val phoneBox = findViewById<EditText>(R.id.inputPhone)
        val descBox = findViewById<EditText>(R.id.inputDescription)
        val tagsBox = findViewById<EditText>(R.id.inputTags)
        val ratingBar = findViewById<RatingBar>(R.id.inputRating)

        if (editingId != -1) {
            lifecycleScope.launch {
                val existing = AppDatabase.get(this@AddEditActivity).restaurantDao().getById(editingId)
                if (existing != null) {
                    nameBox.setText(existing.name)
                    addressBox.setText(existing.address)
                    phoneBox.setText(existing.phone)
                    descBox.setText(existing.description)
                    tagsBox.setText(existing.tags)
                    ratingBar.rating = existing.rating.toFloat()
                }
            }
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val name = nameBox.text.toString().trim()
            val address = addressBox.text.toString().trim()
            if (name.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Name and address are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val restaurant = Restaurant(
                id = if (editingId == -1) 0 else editingId,
                name = name,
                address = address,
                phone = phoneBox.text.toString().trim(),
                description = descBox.text.toString().trim(),
                tags = tagsBox.text.toString().trim(),
                rating = ratingBar.rating.toInt().coerceIn(1, 5)
            )
            lifecycleScope.launch {
                val dao = AppDatabase.get(this@AddEditActivity).restaurantDao()
                if (editingId == -1) dao.insert(restaurant) else dao.update(restaurant)
                finish()
            }
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
