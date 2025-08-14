package com.restaurantapp

data class MetroItem(
    val name: String,
    val quantity: Float,
    var isToBuy: Boolean,
    val lastBoughtDate: String = "",
    val positionInitiale: Int = -1
)
