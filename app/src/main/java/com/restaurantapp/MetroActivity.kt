package com.restaurantapp

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class MetroActivity : AppCompatActivity() {

    private lateinit var adapter: MetroAdapter
    private lateinit var dbHelper: MetroDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_metro)

        dbHelper = MetroDatabaseHelper(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewMetro)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MetroAdapter(dbHelper.getAllProduits(), dbHelper)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAddMetro).setOnClickListener {
            afficherDialogueAjout()
        }

        findViewById<FloatingActionButton>(R.id.fabBuyAllMetro).setOnClickListener {
            confirmerToutAcheter()
        }
    }

    private fun afficherDialogueAjout() {
        MetroProductDialog(this) { nom: String, quantite: Int, toBuy: Boolean ->
            dbHelper.insertProduit(name, qty, toBuy) // Nom harmonisé avec DBHelper
            loadProducts()
        }.show()
    }

    private fun loadProducts() {
        val produits = dbHelper.getAllProduits()
        adapter.updateData(produits)
    }

    private fun confirmerToutAcheter() {
        AlertDialog.Builder(this)
            .setTitle("Confirmer l'achat")
            .setMessage("Marquer tous les produits comme achetés ?")
            .setPositiveButton("Oui") { _, _ ->
                val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                dbHelper.marquerToutAchete(date)
                loadProducts()
            }
            .setNegativeButton("Non", null)
            .show()
    }
}
