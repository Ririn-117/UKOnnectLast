package com.example.ukonnect2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ukonnect2.R
import com.example.ukonnect2.network.AbsensiDto
import com.example.ukonnect2.network.AbsensiUpdateRequest
import com.example.ukonnect2.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsensiScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val api = remember { RetrofitClient.instance }
    var riwayatList by remember { mutableStateOf<List<AbsensiDto>>(emptyList()) }
    
    // State untuk dialog edit
    var showEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AbsensiDto?>(null) }
    var editedTipe by remember { mutableStateOf("") }

    fun refresh() {
        scope.launch {
            try {
                riwayatList = api.getAbsensi()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(Unit) {
        refresh()
    }
    
    // Dialog Edit Nama Kegiatan
    if (showEditDialog && editingItem != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Nama Kegiatan") },
            text = {
                OutlinedTextField(
                    value = editedTipe,
                    onValueChange = { editedTipe = it },
                    label = { Text("Nama Kegiatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                api.updateAbsensi(editingItem!!.id, AbsensiUpdateRequest(editedTipe))
                                showEditDialog = false
                                refresh()
                            } catch (_: Exception) {
                            }
                        }
                    }
                ) {
                    Text("Simpan", color = Color(0xFFFF9800))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Absensi Kehadiran",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = "Kembali",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFB))
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Spacer(Modifier.height(20.dp))

            if (riwayatList.isEmpty()) {
                Text(
                    text = "Belum ada riwayat absensi.",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(riwayatList, key = { it.id }) { item ->
                        RiwayatCard(
                            item = item,
                            onEdit = {
                                editingItem = item
                                editedTipe = item.tipe
                                showEditDialog = true
                            },
                            onDelete = {
                                scope.launch {
                                    try {
                                        api.deleteAbsensi(item.id)
                                        refresh()
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// 🔹 Card Riwayat
@Composable
fun RiwayatCard(
    item: AbsensiDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF4F4F4),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar),
                    contentDescription = "Kegiatan",
                    tint = Color.Black,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.tipe} • ${item.tanggal} ${item.jam}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = item.status,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = item.qrValue,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFFF9800))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
            }
        }
    }
}
