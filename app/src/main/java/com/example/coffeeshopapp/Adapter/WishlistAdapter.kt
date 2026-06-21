package com.example.coffeeshopapp.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.coffeeshopapp.Activity.DetailActivity
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.Helper.ManagmentWishlist
import com.example.coffeeshopapp.databinding.ViewholderWishlistBinding

class WishlistAdapter(
    private var items: ArrayList<ItemsModel>,
    val context: Context
) : RecyclerView.Adapter<WishlistAdapter.ViewHolder>() {

    private val managmentWishlist = ManagmentWishlist(context)

    inner class ViewHolder(val binding: ViewholderWishlistBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ViewholderWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.titleTxt.text = item.title
        holder.binding.priceTxt.text = "₱ ${item.price}"

        Glide.with(context)
            .load(item.picUrl[0])
            .into(holder.binding.pic)

        
        holder.binding.favoriteBtn.setOnClickListener {
            managmentWishlist.toggleWishlist(item)
            
            items.removeAt(position)
            notifyDataSetChanged()
        }

        
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("object", item)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = items.size
}