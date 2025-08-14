package com.restaurantapp

import android.view.View
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import android.widget.Toast
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class FruitsLegumesActivity : AppCompatActivity() {

    private lateinit var layoutLegumes: LinearLayout
    private lateinit var layoutFruits: LinearLayout
    private lateinit var layoutAutres: LinearLayout

    private val prefsName = "FruitsLegumesPrefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fruits_legumes)

        // Initialisation des layouts
        layoutLegumes = findViewById(R.id.layoutLegumes)
        layoutFruits = findViewById(R.id.layoutFruits)
        layoutAutres = findViewById(R.id.layoutAutres)

        // Récupération des boutons
        val btnAddLegume: Button = findViewById(R.id.btnAddLegume)
        val btnAddFruit: Button = findViewById(R.id.btnAddFruit)
        val btnAddAutre: Button = findViewById(R.id.btnAddAutre)

        // Actions des boutons
        btnAddLegume.setOnClickListener { addItem(layoutLegumes) }
        btnAddFruit.setOnClickListener { addItem(layoutFruits) }
        btnAddAutre.setOnClickListener { addItem(layoutAutres) }

        // Charger les données sauvegardées
        loadData()
    }

    private fun addItem(container: LinearLayout) {
        // Vérifie si une ligne vide existe déjà
        val hasEmpty = (0 until container.childCount).any { index ->
            val child = container.getChildAt(index)
            val editNom = child.findViewById<EditText>(R.id.editNom)
            val editQuantite = child.findViewById<EditText>(R.id.editQuantite)
            editNom.text.isBlank() && editQuantite.text.isBlank()
        }
        if (hasEmpty) {
            Toast.makeText(this, "Une ligne vide existe déjà", Toast.LENGTH_SHORT).show()
            return
        }

        val itemView = layoutInflater.inflate(R.layout.item_produit, container, false)
        setupDeleteButton(itemView, container)
        setupCheckBoxes(itemView)
        setupFocus(itemView)

        container.addView(itemView)
    }

    // Gère le bouton de suppression
    private fun setupDeleteButton(itemView: View, container: LinearLayout) {
        val btnDelete = itemView.findViewById<ImageButton>(R.id.btnDelete)
        val editNom = itemView.findViewById<EditText>(R.id.editNom)
        val editQuantite = itemView.findViewById<EditText>(R.id.editQuantite)

        btnDelete.setOnClickListener {
            val nom = editNom.text.toString().trim()
            val quantite = editQuantite.text.toString().trim()

            if (nom.isNotEmpty() || quantite.isNotEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Supprimer cet élément ?")
                    .setMessage("La ligne contient du texte, voulez-vous vraiment la supprimer ?")
                    .setPositiveButton("Oui") { _, _ -> container.removeView(itemView) }
                    .setNegativeButton("Non", null)
                    .show()
            } else {
                container.removeView(itemView)
            }
        }
    }

    // Gère les cases ES / HS exclusives
    private fun setupCheckBoxes(itemView: View) {
        val checkES = itemView.findViewById<CheckBox>(R.id.checkES)
        val checkHS = itemView.findViewById<CheckBox>(R.id.checkHS)

        checkES.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) checkHS.isChecked = false
        }
        checkHS.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) checkES.isChecked = false
        }
    }

    // Met le curseur automatiquement dans le champ Nom
    private fun setupFocus(itemView: View) {
        val editNom = itemView.findViewById<EditText>(R.id.editNom)
        editNom.requestFocus()
    }



    private fun saveData() {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val allData = JSONObject()

        fun saveLayoutData(layout: LinearLayout): JSONArray {
            val array = JSONArray()
            for (i in 0 until layout.childCount) {
                val view = layout.getChildAt(i)
                val name = view.findViewById<EditText>(R.id.editNom).text.toString()
                val es = view.findViewById<CheckBox>(R.id.checkES).isChecked
                val hs = view.findViewById<CheckBox>(R.id.checkHS).isChecked
                val quantite = view.findViewById<EditText>(R.id.editQuantite).text.toString()
                val obj = JSONObject()
                obj.put("nom", name)
                obj.put("es", es)
                obj.put("hs", hs)
                obj.put("quantite", quantite)
                array.put(obj)
            }
            return array
        }

        allData.put("legumes", saveLayoutData(layoutLegumes))
        allData.put("fruits", saveLayoutData(layoutFruits))
        allData.put("autres", saveLayoutData(layoutAutres))

        editor.putString("data", allData.toString())
        editor.apply()
    }

    private fun loadData() {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val dataString = prefs.getString("data", null) ?: return
        val allData = JSONObject(dataString)

        fun loadLayoutData(layout: LinearLayout, array: JSONArray) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val itemView = layoutInflater.inflate(R.layout.item_produit, layout, false)

                itemView.findViewById<EditText>(R.id.editNom).setText(obj.getString("nom"))
                itemView.findViewById<CheckBox>(R.id.checkES).isChecked = obj.getBoolean("es")
                itemView.findViewById<CheckBox>(R.id.checkHS).isChecked = obj.getBoolean("hs")
                itemView.findViewById<EditText>(R.id.editQuantite).setText(obj.getString("quantite"))

                layout.addView(itemView)
            }
        }

        loadLayoutData(layoutLegumes, allData.getJSONArray("legumes"))
        loadLayoutData(layoutFruits, allData.getJSONArray("fruits"))
        loadLayoutData(layoutAutres, allData.getJSONArray("autres"))
    }

    override fun onPause() {
        super.onPause()
        saveData()
    }
}
