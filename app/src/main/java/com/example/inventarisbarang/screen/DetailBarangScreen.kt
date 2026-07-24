package com.example.inventarisbarang.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.inventarisbarang.data.BarangRepository
import com.example.inventarisbarang.model.Barang

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBarangScreen(
    barangId: String,
    repository: BarangRepository,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit
) {
    val barang = remember { repository.getBarangById(barangId) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (barang == null) {
        Text("Barang tidak ditemukan")
        return
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Barang") },
            text = { Text("Apakah Anda yakin ingin menghapus ${barang.nama}?") },
            confirmButton = {
                TextButton(onClick = {
                    repository.deleteBarang(barang.id)
                    showDeleteDialog = false
                    onNavigateBack()
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Barang") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEdit(barang.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AsyncImage(
                model = barang.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(16.dp))
            DetailRow("Nama", barang.nama)
            DetailRow("Kategori", barang.kategori)
            DetailRow("Harga", "Rp ${barang.harga}")
            DetailRow("Stok", barang.stok.toString())
            DetailRow("SKU", barang.sku)
            DetailRow("Berat", "${barang.berat} kg")
            Spacer(modifier = Modifier.height(16.dp))
            Text("Deskripsi:", fontWeight = FontWeight.Bold)
            Text(barang.deskripsi)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("$label: ", fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
        Text(value)
    }
}
