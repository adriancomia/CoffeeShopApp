package com.example.coffeeshopapp.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Domain.OrderModel
import com.example.coffeeshopapp.databinding.ViewholderOrderBinding

class OrderAdapter(private val orders: ArrayList<OrderModel>) :
    RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ViewholderOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = orders[position]

        holder.binding.dateTxt.text = item.date
        holder.binding.orderIdTxt.text = "Order #${item.orderId.takeLast(6)}" 
        holder.binding.totalTxt.text = "₱ ${item.totalPrice}"
        holder.binding.statusTxt.text = item.status
        holder.binding.itemsCountTxt.text = "${item.items.size} Items"
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, com.example.coffeeshopapp.Activity.TrackingActivity::class.java)

            intent.putExtra("USER_LAT", item.latitude)
            intent.putExtra("USER_LNG", item.longitude)
            intent.putExtra("USER_ADDRESS", item.address)
            intent.putExtra("ORDER_ID", item.orderId)

            context.startActivity(intent)
        }


        
        if (item.status == "Pending") {
            holder.binding.statusTxt.setBackgroundColor(Color.parseColor("#E65100")) 
        } else {
            holder.binding.statusTxt.setBackgroundColor(Color.parseColor("#43A047")) 
        }
    }

    override fun getItemCount(): Int = orders.size
}