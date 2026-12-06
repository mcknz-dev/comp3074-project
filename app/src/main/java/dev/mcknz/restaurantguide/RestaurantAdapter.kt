package dev.mcknz.restaurantguide

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.mcknz.restaurantguide.data.Restaurant

// Adapter for the restaurant list, tap a row to open details
class RestaurantAdapter(
    private var items: List<Restaurant>,
    private val onClick: (Restaurant) -> Unit
) : RecyclerView.Adapter<RestaurantAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.itemName)
        val address: TextView = view.findViewById(R.id.itemAddress)
        val tags: TextView = view.findViewById(R.id.itemTags)
        val rating: RatingBar = view.findViewById(R.id.itemRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_restaurant, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val r = items[position]
        holder.name.text = r.name
        holder.address.text = r.address
        holder.tags.text = r.tags
        holder.rating.rating = r.rating.toFloat()
        holder.itemView.setOnClickListener { onClick(r) }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<Restaurant>) {
        items = newItems
        notifyDataSetChanged()
    }
}
