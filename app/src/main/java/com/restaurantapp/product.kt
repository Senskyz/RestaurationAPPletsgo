package com.restaurantapp

data class Product(
    val id: Long = 0,               // ID en base (clé primaire)
    val name: String,               // Nom du produit
    var quantity: Int,               // Quantité
    var toBuy: Boolean = false,      // Statut "à acheter"
    val positionInitiale: Int = 0    // Position de départ dans la liste
)
