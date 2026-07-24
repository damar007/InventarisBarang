package com.example.inventarisbarang.model

import java.util.UUID

data class Barang(
    val id: String = UUID.randomUUID().toString(),
    val nama: String,
    val kategori: String,
    val harga: Long,
    val stok: Int,
    val sku: String,
    val berat: Double,
    val deskripsi: String,
    val imageUri: String? = null
)
