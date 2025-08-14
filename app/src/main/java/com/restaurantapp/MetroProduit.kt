package com.restaurantapp

// simple data class prête à l'emploi
data class MetroProduit(
    val id: Int = 0,                 // 0 = auto-incr (sera ignoré par SQLite lors de l'insertion)
    val nom: String,
    var quantite: Int = 1,
    var aAcheter: Boolean = true,
    val dateAchat: String? = null,
    val positionInitiale: Int = 0
)
