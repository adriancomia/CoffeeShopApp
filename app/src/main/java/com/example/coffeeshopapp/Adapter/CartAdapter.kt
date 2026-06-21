package com.example.coffeeshopapp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.Helper.ChangeNumberItemsListener
import com.example.coffeeshopapp.Helper.ManagmentCart
import com.example.coffeeshopapp.databinding.ViewholderCartBinding
import java.text.DecimalFormat

class CartAdapter(
    private val listItemSelected: ArrayList<ItemsModel>,
    context: Context,
    var changeNumberItemsListener: ChangeNumberItemsListener
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    private val managmentCart = ManagmentCart(context)

    inner class ViewHolder(val binding: ViewholderCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ViewholderCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listItemSelected[position]
        val formatter = DecimalFormat("#,##0.00")

        holder.binding.titleTxt.text = "${item.title} (${item.size})"
        holder.binding.feeEachItem.text = "₱ ${formatter.format(item.price)}"
        holder.binding.totalEachItem.text = "₱ ${formatter.format(item.numberInCart * item.price)}"
        holder.binding.numberItemTxt.text = item.numberInCart.toString()

        Glide.with(holder.itemView.context)
            .load(item.picUrl[0])
            .into(holder.binding.picCart)

        holder.binding.plusCartBtn.setOnClickListener {
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                managmentCart.plusNumberItem(
                    listItemSelected,
                    currentPos,
                    object : ChangeNumberItemsListener {
                        override fun onChanged() {
                            notifyDataSetChanged()
                            changeNumberItemsListener.onChanged()
                        }
                    })
            }
        }

        holder.binding.minusCartBtn.setOnClickListener {
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                managmentCart.minusNumberItem(
                    listItemSelected,
                    currentPos,
                    object : ChangeNumberItemsListener {
                        override fun onChanged() {
                            notifyDataSetChanged()
                            changeNumberItemsListener.onChanged()
                        }
                    })
            }
        }
    }

    override fun getItemCount(): Int = listItemSelected.size
}