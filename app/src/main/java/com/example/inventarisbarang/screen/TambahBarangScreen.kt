package com.example.inventarisbarang.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.inventarisbarang.data.BarangRepository
import com.example.inventarisbarang.model.Barang

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahBarangScreen(
    barangId: String? = null,
    repository: BarangRepository,
    onNavigateBack: () -> Unit
) {
    val existingBarang = barangId?.let { repository.getBarangById(it) }
    
    var nama by remember { mutableStateOf(existingBarang?.nama ?: "") }
    var kategori by remember { mutableStateOf(existingBarang?.kategori ?: "Elektronik") }
    var harga by remember { mutableStateOf(existingBarang?.harga?.toString() ?: "") }
    var stok by remember { mutableStateOf(existingBarang?.stok?.toString() ?: "") }
    var sku by remember { mutableStateOf(existingBarang?.sku ?: "") }
    var berat by remember { mutableStateOf(existingBarang?.berat?.toString() ?: "") }
    var deskripsi by remember { mutableStateOf(existingBarang?.deskripsi ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(existingBarang?.imageUri?.let { Uri.parse(it) }) }

    val categories = listOf("Elektronik", "Pakaian", "Makanan", "Alat Rumah Tangga", "Lainnya")
    var expanded by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (barangId == null) "Tambah Barang" else "Edit Barang") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Crop
            )
            Button(onClick = { launcher.launch("image/*") }) {
                Text("Pilih Gambar")
            }

            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Barang") }, modifier = Modifier.fillMaxWidth())
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = kategori,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                kategori = selectionOption
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Harga") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = stok, onValueChange = { stok = it }, label = { Text("Stok") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = berat, onValueChange = { berat = it }, label = { Text("Berat (kg)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val barang = Barang(
                        id = existingBarang?.id ?: java.util.UUID.randomUUID().toString(),
                        nama = nama,
                        kategori = kategori,
                        harga = harga.toLongOrNull() ?: 0L,
                        stok = stok.toIntOrNull() ?: 0,
                        sku = sku,
                        berat = berat.toDoubleOrNull() ?: 0.0,
                        deskripsi = deskripsi,
                        imageUri = imageUri?.toString()
                    )
                    repository.saveBarang(barang)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan")
            }
        }
    }
}
