package com.restaurantapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import androidx.recyclerview.widget.RecyclerView

class MetroAdapter(
    private var produits: MutableList<MetroProduit>,
    private val dbHelper: MetroDatabaseHelper
) : RecyclerView.Adapter<MetroAdapter.MetroViewHolder>() {

    class MetroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: EditText = itemView.findViewById(R.id.editNom)
        val quantity: EditText = itemView.findViewById(R.id.editQuantite)
        val checkES: CheckBox = itemView.findViewById(R.id.checkES)
        val checkHS: CheckBox = itemView.findViewById(R.id.checkHS)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MetroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produit, parent, false) // nom du fichier corrigé
        return MetroViewHolder(view)
    }

    override fun onBindViewHolder(holder: MetroViewHolder, position: Int) {
        val produit = produits[position]

        holder.name.setText(produit.nom)
        holder.quantity.setText(produit.quantite.toString())

        // Ici je suppose que checkES correspond à "à acheter" et checkHS à autre chose
        holder.checkES.isChecked = produit.aAcheter

        holder.checkES.setOnCheckedChangeListener { _, isChecked ->
            dbHelper.updateProduitAcheter(produit.id, isChecked)
        }

        holder.btnDelete.setOnClickListener {
            dbHelper.deleteProduit(produit.id)
            updateData(dbHelper.getAllProduits().toMutableList())
        }
    }

    override fun getItemCount(): Int = produits.size

    fun updateData(newProduits: MutableList<MetroProduit>) {
        produits = newProduits
        notifyDataSetChanged()
    }
}
