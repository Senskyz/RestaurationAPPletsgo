package com.restaurantapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MetroDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "metro.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_PRODUITS = "produits"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NOM = "nom"
        private const val COLUMN_QUANTITE = "quantite"
        private const val COLUMN_A_ACHETER = "aAcheter"
        private const val COLUMN_DATE_ACHAT = "dateAchat"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_PRODUITS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOM TEXT NOT NULL,
                $COLUMN_QUANTITE INTEGER NOT NULL,
                $COLUMN_A_ACHETER INTEGER NOT NULL DEFAULT 1,
                $COLUMN_DATE_ACHAT TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUITS")
        onCreate(db)
    }

    fun addProduit(nom: String, quantite: Int, aAcheter: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOM, nom)
            put(COLUMN_QUANTITE, quantite)
            put(COLUMN_A_ACHETER, if (aAcheter) 1 else 0)
        }
        db.insert(TABLE_PRODUITS, null, values)
        db.close()
    }

    fun getAllProduits(): List<MetroProduct> {
        val produits = mutableListOf<MetroProduct>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUITS", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM))
                val quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE))
                val aAcheter = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_A_ACHETER)) == 1
                val dateAchat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_ACHAT))
                produits.add(MetroProduct(id, nom, quantite, aAcheter, dateAchat))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return produits
    }

    fun updateProduit(id: Int, nom: String, quantite: Int, aAcheter: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOM, nom)
            put(COLUMN_QUANTITE, quantite)
            put(COLUMN_A_ACHETER, if (aAcheter) 1 else 0)
        }
        db.update(TABLE_PRODUITS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun updateProduitAcheter(id: Int, aAcheter: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_A_ACHETER, if (aAcheter) 1 else 0)
        }
        db.update(TABLE_PRODUITS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun deleteProduit(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_PRODUITS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}
