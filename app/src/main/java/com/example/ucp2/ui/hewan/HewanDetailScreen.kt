package com.example.ucp2.ui.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.ui.components.DeleteConfirmDialog
import com.example.ucp2.ui.components.ErrorView
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.ui.components.StatusBadge
import com.example.ucp2.util.FormatUtils
import com.example.ucp2.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    hewanId: Int,
    viewModel: HewanDetailViewModel,
    shouldRefresh: Boolean,
    onConsumeRefresh: () -> Unit,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteSuccess: (String) -> Unit,
    onSessionExpired: (String) -> Unit
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        viewModel.loadDetail(hewanId)
    }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.loadDetail(hewanId)
            onConsumeRefresh()
        }
    }

    LaunchedEffect(detailState) {
        if (detailState is Resource.Error && (detailState as Resource.Error).isUnauthorized) {
            onSessionExpired((detailState as Resource.Error).message)
        }
    }

    LaunchedEffect(deleteState) {
        when (val state = deleteState) {
            is Resource.Success -> {
                viewModel.resetDeleteState()
                onDeleteSuccess(state.data)
            }
            is Resource.Error -> {
                if (state.isUnauthorized) {
                    viewModel.resetDeleteState()
                    onSessionExpired(state.message)
                } else {
                    snackbarHostState.showSnackbar(state.message)
                    viewModel.resetDeleteState()
                }
            }
            else -> Unit
        }
    }

    val currentHewan = (detailState as? Resource.Success)?.data
    if (showDeleteDialog && currentHewan != null) {
        DeleteConfirmDialog(
            message = "Apakah Anda yakin ingin menghapus \"${currentHewan.nama}\" dari katalog ternak?",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteHewan(hewanId)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = detailState) {
                is Resource.Loading, Resource.Idle -> {
                    LoadingView(message = "Memuat detail hewan...")
                }
                is Resource.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadDetail(hewanId) }
                    )
                }
                is Resource.Success -> {
                    DetailContent(
                        hewan = state.data,
                        isDeleting = deleteState is Resource.Loading,
                        onEditClick = { onEditClick(state.data.id) },
                        onDeleteClick = { showDeleteDialog = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusBadge(status = hewan.status)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                DetailRow(label = "ID Katalog", value = "#${hewan.id}")
                DetailRow(label = "Jenis Hewan", value = hewan.jenis)
                DetailRow(
                    label = "Harga",
                    value = FormatUtils.formatRupiah(hewan.harga),
                    highlight = true
                )
                DetailRow(
                    label = "Tanggal Lahir",
                    value = FormatUtils.formatDateDisplay(hewan.tanggalLahir)
                )
                DetailRow(
                    label = "Ditambahkan",
                    value = FormatUtils.formatDateTimeDisplay(hewan.createdAt)
                )
                DetailRow(
                    label = "Diperbarui",
                    value = FormatUtils.formatDateTimeDisplay(hewan.updatedAt)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onEditClick,
                enabled = !isDeleting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Data")
            }

            OutlinedButton(
                onClick = onDeleteClick,
                enabled = !isDeleting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hapus")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
        )
    }
}
