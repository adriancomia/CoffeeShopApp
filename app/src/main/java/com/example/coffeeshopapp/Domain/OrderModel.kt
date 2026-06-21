package com.example.coffeeshopapp.Domain

data class OrderModel(
    var orderId: String = "",
    var userId: String = "",
    var items: ArrayList<ItemsModel> = ArrayList(),
    var totalPrice: Double = 0.0,
    var date: String = "",
    var status: String = "Pending",
    var address: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0

)