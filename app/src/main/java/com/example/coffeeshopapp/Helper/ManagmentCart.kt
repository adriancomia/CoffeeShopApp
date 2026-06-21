package com.example.coffeeshopapp.Helper

import android.content.Context
import android.widget.Toast
import com.example.coffeeshopapp.Domain.ItemsModel

class ManagmentCart(val context: Context) {
    private val tinyDB = TinyDB(context)

    fun insertItems(item: ItemsModel) {
        var listFood = getListCart()
        var existAlready = false
        var n = 0
        for (y in listFood.indices) {
            
            if (listFood[y].title == item.title && listFood[y].size == item.size) {
                listFood[y].numberInCart = item.numberInCart
                existAlready = true
                n = y
                break
            }
        }
        if (existAlready) {
            listFood[n].numberInCart = item.numberInCart
        } else {
            listFood.add(item)
        }
        tinyDB.putListObject("CartList", listFood)
        Toast.makeText(context, "Added to your Cart", Toast.LENGTH_SHORT).show()
    }

    fun getListCart(): ArrayList<ItemsModel> {
        return tinyDB.getListObject("CartList") ?: ArrayList()
    }

    
    fun plusNumberItem(
        listFood: ArrayList<ItemsModel>,
        position: Int,
        listener: ChangeNumberItemsListener
    ) {
        listFood[position].numberInCart++
        tinyDB.putListObject("CartList", listFood)
        listener.onChanged()
    }

    
    fun minusNumberItem(
        listFood: ArrayList<ItemsModel>,
        position: Int,
        listener: ChangeNumberItemsListener
    ) {
        if (listFood[position].numberInCart <= 1) {
            listFood.removeAt(position) 
        } else {
            listFood[position].numberInCart-- 
        }
        tinyDB.putListObject("CartList", listFood)
        listener.onChanged()
    }

    fun getTotalFee(): Double {
        val listFood = getListCart()
        var fee = 0.0
        for (item in listFood) {
            fee += (item.price * item.numberInCart)
        }
        return fee
    }

    fun clearCart() {
        tinyDB.putListObject("CartList", ArrayList())
    }
}