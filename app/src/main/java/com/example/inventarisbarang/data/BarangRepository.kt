package com.example.inventarisbarang.data

import android.content.Context
import android.content.SharedPreferences
import com.example.inventarisbarang.model.Barang
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class BarangRepository(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("inventaris_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAllBarang(): List<Barang> {
        val json = sharedPreferences.getString("barang_list", null) ?: return emptyList()
        val type = object : TypeToken<List<Barang>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getBarangById(id: String): Barang? {
        return getAllBarang().find { it.id == id }
    }

    fun saveBarang(barang: Barang) {
        val list = getAllBarang().toMutableList()
        val index = list.indexOfFirst { it.id == barang.id }
        if (index != -1) {
            list[index] = barang
        } else {
            list.add(barang)
        }
        val json = gson.toJson(list)
        sharedPreferences.edit().putString("barang_list", json).apply()
    }

    fun deleteBarang(id: String) {
        val list = getAllBarang().toMutableList()
        list.removeAll { it.id == id }
        val json = gson.toJson(list)
        sharedPreferences.edit().putString("barang_list", json).apply()
    }
}
