package com.example.ucp2.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.ui.components.DeleteConfirmDialog
import com.example.ucp2.ui.components.EmptyView
import com.example.ucp2.ui.components.ErrorView
import com.example.ucp2.ui.components.HewanCard
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.ui.components.SearchAndFilterBar
import com.example.ucp2.ui.theme.StatusTerjualText
import com.example.ucp2.ui.theme.StatusTersediaText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanListViewModel,
    shouldRefresh: Boolean,
    feedbackMessage: String?,
    onConsumeRefresh: () -> Unit,
    onConsumeFeedback: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSessionExpired: (String) -> Unit,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val username by viewModel.username.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.loadHewan(isRefresh = true)
            onConsumeRefresh()
        }
    }

    LaunchedEffect(feedbackMessage) {
        if (!feedbackMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onConsumeFeedback()
        }
    }

    LaunchedEffect(uiState.isUnauthorized) {
        if (uiState.isUnauthorized) {
            val msg = uiState.errorMessage ?: "Sesi berakhir, silakan login kembali."
            viewModel.consumeUnauthorized()
            onSessionExpired(msg)
        }
    }

    if (showLogoutDialog) {
        DeleteConfirmDialog(
            title = "Keluar dari Akun",
            message = "Apakah Anda yakin ingin logout dari TernakKU?",
            confirmLabel = "Logout",
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TernakKU",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (!username.isNullOrBlank()) {
                            Text(
                                text = "Halo, $username",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Hewan")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadHewan(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                SummaryStatsRow(
                    total = uiState.totalCount,
                    tersedia = uiState.tersediaCount,
                    terjual = uiState.terjualCount
                )

                Spacer(modifier = Modifier.height(14.dp))

                SearchAndFilterBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    selectedStatus = uiState.selectedStatus,
                    onStatusSelected = viewModel::onStatusSelected
                )

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    uiState.isLoading && uiState.allHewan.isEmpty() -> {
                        LoadingView(message = "Mengambil katalog ternak...")
                    }
                    uiState.errorMessage != null && uiState.allHewan.isEmpty() -> {
                        ErrorView(
                            message = uiState.errorMessage ?: "Terjadi kesalahan",
                            onRetry = { viewModel.loadHewan() }
                        )
                    }
                    uiState.filteredHewan.isEmpty() -> {
                        val isSearching = uiState.searchQuery.isNotBlank() || uiState.selectedStatus != "semua"
                        EmptyView(
                            title = if (isSearching) "Hewan tidak ditemukan" else "Belum ada data ternak",
                            subtitle = if (isSearching) {
                                "Coba ubah kata kunci pencarian atau filter status."
                            } else {
                                "Tekan tombol + di kanan bawah untuk menambahkan katalog ternak pertama."
                            }
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.filteredHewan,
                                key = { it.id }
                            ) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onClick = { onHewanClick(hewan.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatsRow(
    total: Int,
    tersedia: Int,
    terjual: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            label = "Total",
            value = total.toString(),
            valueColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Tersedia",
            value = tersedia.toString(),
            valueColor = StatusTersediaText,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Terjual",
            value = terjual.toString(),
            valueColor = StatusTerjualText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
