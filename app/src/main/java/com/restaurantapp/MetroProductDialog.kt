package com.restaurantapp

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.widget.CheckBox
import android.widget.EditText
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MetroProductDialog(
    private val context: Context,
    private val onProductAdded: (name: String, quantity: Int, toBuy: Boolean) -> Unit
) {

    fun show(defaultName: String? = null, defaultQuantity: Int? = null, defaultToBuy: Boolean = true) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_add_product, null)

        val etName = view.findViewById<TextInputEditText>(R.id.etProductName)
        val etQuantity = view.findViewById<TextInputEditText>(R.id.etQuantity)
        val cbToBuy = view.findViewById<CheckBox>(R.id.cbToBuy)

        // Valeurs par défaut
        etName.setText(defaultName ?: "")
        etQuantity.setText(defaultQuantity?.toString() ?: "")
        cbToBuy.isChecked = defaultToBuy

        // Navigation : Entrée dans le nom → focus sur quantité
        etName.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                etQuantity.requestFocus()
                true
            } else false
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("Ajouter un produit")
            .setView(view)
            .setPositiveButton("Valider") { _, _ ->
                val name = etName.text?.toString()?.trim() ?: ""
                val qty = etQuantity.text?.toString()?.toIntOrNull() ?: 0
                val toBuy = cbToBuy.isChecked

                if (name.isNotEmpty() && qty > 0) {
                    onProductAdded(name, qty, toBuy)
                }
            }
            .setNegativeButton("Annuler", null)
            .create()

        dialog.show()
    }
}
