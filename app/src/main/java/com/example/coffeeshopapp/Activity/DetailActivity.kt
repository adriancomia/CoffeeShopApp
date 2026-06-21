package com.example.coffeeshopapp.Activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.Helper.ManagmentCart
import com.example.coffeeshopapp.Helper.ManagmentWishlist 
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityDetailBinding
import java.text.DecimalFormat

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var item: ItemsModel
    private lateinit var managmentCart: ManagmentCart
    private lateinit var managmentWishlist: ManagmentWishlist 

    private var orderAmount = 1
    private var basePrice = 0.0
    private var sizePrice = 0.0
    private var selectedSize = "Medium"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managmentCart = ManagmentCart(this)
        managmentWishlist = ManagmentWishlist(this) 

        getBundle()
        initSizeList()
    }

    private fun getBundle() {
        item = intent.getSerializableExtra("object") as ItemsModel

        Glide.with(this).load(item.picUrl[0]).into(binding.imageView7)
        binding.titleTxt1.text = item.title
        binding.description.text = item.description
        binding.rating.text = item.rating.toString()
        binding.numberInCart.text = orderAmount.toString()

        basePrice = item.price
        binding.medBtn.setBackgroundResource(R.drawable.brown_stroke_bg)
        binding.medBtn.setTextColor(resources.getColor(R.color.darkBrown))
        sizePrice = 1.0
        calculatePrice()

        

        
        updateHeartIcon()

        
        binding.imageView8.setOnClickListener {
            managmentWishlist.toggleWishlist(item)
            updateHeartIcon()
        }
        

        binding.backBtn.setOnClickListener { finish() }

        binding.addToCartBtn.setOnClickListener {
            item.numberInCart = orderAmount
            item.price = basePrice + sizePrice
            item.size = selectedSize
            managmentCart.insertItems(item)
        }

        binding.plusBtn.setOnClickListener {
            orderAmount++
            binding.numberInCart.text = orderAmount.toString()
            calculatePrice()
        }

        binding.minusBtn.setOnClickListener {
            if (orderAmount > 1) {
                orderAmount--
                binding.numberInCart.text = orderAmount.toString()
                calculatePrice()
            }
        }
    }

    
    private fun updateHeartIcon() {
        if (managmentWishlist.isFavorite(item)) {
            binding.imageView8.setImageResource(R.drawable.ic_heart_filled)
        } else {
            binding.imageView8.setImageResource(R.drawable.btn_3) 
        }
    }

    
    private fun initSizeList() {
        binding.apply {
            
            smallBtn.setOnClickListener {
                selectedSize = "Small"
                sizePrice = 0.0 

                
                smallBtn.setBackgroundResource(R.drawable.brown_stroke_bg)
                smallBtn.setTextColor(resources.getColor(R.color.darkBrown))

                
                medBtn.setBackgroundResource(android.R.color.transparent)
                medBtn.setTextColor(resources.getColor(R.color.black))

                largeBtn.setBackgroundResource(android.R.color.transparent)
                largeBtn.setTextColor(resources.getColor(R.color.black))

                calculatePrice()
            }

            
            medBtn.setOnClickListener {
                selectedSize = "Medium"
                sizePrice = 25.0

                medBtn.setBackgroundResource(R.drawable.brown_stroke_bg)
                medBtn.setTextColor(resources.getColor(R.color.darkBrown))

                smallBtn.setBackgroundResource(android.R.color.transparent)
                smallBtn.setTextColor(resources.getColor(R.color.black))

                largeBtn.setBackgroundResource(android.R.color.transparent)
                largeBtn.setTextColor(resources.getColor(R.color.black))

                calculatePrice()
            }

            
            largeBtn.setOnClickListener {
                selectedSize = "Large"
                sizePrice = 50.0

                largeBtn.setBackgroundResource(R.drawable.brown_stroke_bg)
                largeBtn.setTextColor(resources.getColor(R.color.darkBrown))

                smallBtn.setBackgroundResource(android.R.color.transparent)
                smallBtn.setTextColor(resources.getColor(R.color.black))

                medBtn.setBackgroundResource(android.R.color.transparent)
                medBtn.setTextColor(resources.getColor(R.color.black))

                calculatePrice()
            }
        }
    }

    private fun calculatePrice() {
        val total = (basePrice + sizePrice) * orderAmount
        val formatter = DecimalFormat("#,##0.00")
        binding.priceTxt.text = "₱ ${formatter.format(total)}"
    }
}