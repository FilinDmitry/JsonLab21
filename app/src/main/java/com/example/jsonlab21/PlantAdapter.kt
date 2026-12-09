package com.example.jsonlab21

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlantAdapter(private var items: List<Plant>) :
    RecyclerView.Adapter<PlantAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.tvName.text = p.name
        holder.tvDetails.text =
            "Высота: ${p.heightCm} см\nПолив: ${p.care.water}\n" +
                    "Цветов в colors: ${p.colors.size}"
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<Plant>) {
        items = newItems
        notifyDataSetChanged()
    }
}
