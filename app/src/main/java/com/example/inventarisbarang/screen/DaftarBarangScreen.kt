package com.example.inventarisbarang.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.inventarisbarang.model.Barang
import com.example.inventarisbarang.data.BarangRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarBarangScreen(
    repository: BarangRepository,
    onNavigateToTambah: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val allBarang = remember { mutableStateListOf<Barang>() }
    
    LaunchedEffect(Unit) {
        allBarang.clear()
        allBarang.addAll(repository.getAllBarang())
    }

    val filteredList = allBarang.filter {
        it.nama.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Inventaris Barang") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToTambah) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Barang")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Cari nama atau SKU...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList) { barang ->
                    BarangItem(barang = barang, onClick = { onNavigateToDetail(barang.id) })
                }
            }
        }
    }
}

@Composable
fun BarangItem(barang: Barang, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = barang.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .padding(end = 8.dp),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(text = barang.nama, style = MaterialTheme.typography.titleMedium)
                Text(text = "SKU: ${barang.sku}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Stok: ${barang.stok}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Rp ${barang.harga}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
