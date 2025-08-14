package com.restaurantapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Associer chaque bouton à son activité
        setupButton(R.id.btnFruitsLegumes, FruitsLegumesActivity::class.java)
        setupButton(R.id.btnMetro, MetroActivity::class.java)
        setupButton(R.id.btnSaisons, SaisonsActivity::class.java)
    }

    private fun setupButton(buttonId: Int, activityClass: Class<*>) {
        findViewById<Button>(buttonId).setOnClickListener {
            startActivity(Intent(this, activityClass))
        }
    }
}
