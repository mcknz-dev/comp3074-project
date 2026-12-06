package dev.mcknz.restaurantguide

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dev.mcknz.restaurantguide.data.AppDatabase
import dev.mcknz.restaurantguide.data.Restaurant
import kotlinx.coroutines.launch

// Main screen - list of restaurants and search
class MainActivity : AppCompatActivity() {

    private lateinit var adapter: RestaurantAdapter
    private lateinit var emptyView: TextView
    private var currentQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))
        title = getString(R.string.app_name)

        val recycler = findViewById<RecyclerView>(R.id.recyclerView)
        emptyView = findViewById(R.id.emptyView)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = RestaurantAdapter(emptyList()) { restaurant ->
            val intent = Intent(this, DetailsActivity::class.java)
            intent.putExtra("restaurant_id", restaurant.id)
            startActivity(intent)
        }
        recycler.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        findViewById<EditText>(R.id.searchBox).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s.toString().trim()
                loadRestaurants()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        loadRestaurants()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadRestaurants() {
        lifecycleScope.launch {
            val dao = AppDatabase.get(this@MainActivity).restaurantDao()
            // Add 3 sample restaurants the first time the app runs
            if (dao.count() == 0) {
                dao.insert(Restaurant(name = "Trattoria Toscana", address = "123 King St W, Toronto, ON", phone = "416-555-0101", description = "Cosy Italian spot downtown. Great pasta and a quiet patio.", tags = "Italian, pasta", rating = 5))
                dao.insert(Restaurant(name = "Bangkok Bites", address = "456 Queen St W, Toronto, ON", phone = "416-555-0102", description = "Casual Thai place, good for takeout. The pad thai is the safe pick.", tags = "Thai, takeout", rating = 4))
                dao.insert(Restaurant(name = "Green Leaf Cafe", address = "789 College St, Toronto, ON", phone = "416-555-0103", description = "Vegetarian and vegan cafe with a big brunch menu.", tags = "vegetarian, vegan, brunch", rating = 4))
            }
            val list = if (currentQuery.isEmpty()) dao.getAll() else dao.search(currentQuery)
            adapter.update(list)
            emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
