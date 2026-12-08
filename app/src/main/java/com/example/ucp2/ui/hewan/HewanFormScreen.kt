package com.example.ucp2.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.ui.components.ErrorView
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.util.FormatUtils
import com.example.ucp2.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    editId: Int?,
    viewModel: HewanFormViewModel,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: (String) -> Unit,
    onSessionExpired: (String) -> Unit
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    val isEditMode = editId != null

    LaunchedEffect(editId) {
        if (editId != null) {
            viewModel.loadForEdit(editId)
        }
    }

    LaunchedEffect(submitState) {
        when (val state = submitState) {
            is Resource.Success -> {
                viewModel.resetSubmitState()
                val msg = if (isEditMode) "Data hewan berhasil diperbarui" else "Data hewan berhasil ditambahkan"
                onSubmitSuccess(msg)
            }
            is Resource.Error -> {
                if (state.isUnauthorized) {
                    viewModel.resetSubmitState()
                    onSessionExpired(state.message)
                }
            }
            else -> Unit
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FormatUtils.isoDateToMillis(formState.tanggalLahir)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onTanggalLahirChange(FormatUtils.millisToIsoDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Hewan" else "Tambah Hewan") },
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
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                formState.isLoadingInitial -> {
                    LoadingView(message = "Memuat data hewan...")
                }
                formState.initialError != null -> {
                    ErrorView(
                        message = formState.initialError ?: "Gagal memuat data",
                        onRetry = { editId?.let { viewModel.loadForEdit(it) } }
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .imePadding()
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
                                OutlinedTextField(
                                    value = formState.nama,
                                    onValueChange = viewModel::onNamaChange,
                                    label = { Text("Nama Hewan *") },
                                    placeholder = { Text("Contoh: Sapi Limosin A1") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = formState.jenis,
                                    onValueChange = viewModel::onJenisChange,
                                    label = { Text("Jenis Hewan *") },
                                    placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = formState.harga,
                                    onValueChange = viewModel::onHargaChange,
                                    label = { Text("Harga (Rp) *") },
                                    placeholder = { Text("Contoh: 15000000") },
                                    prefix = { Text("Rp ") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = formState.tanggalLahir,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                                        placeholder = { Text("Pilih tanggal lahir") },
                                        leadingIcon = {
                                            IconButton(onClick = { showDatePicker = true }) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarToday,
                                                    contentDescription = "Pilih tanggal"
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            if (formState.tanggalLahir.isNotEmpty()) {
                                                IconButton(onClick = { viewModel.onTanggalLahirChange("") }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Clear,
                                                        contentDescription = "Hapus tanggal"
                                                    )
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .padding(end = if (formState.tanggalLahir.isNotEmpty()) 48.dp else 0.dp)
                                            .clickable { showDatePicker = true }
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Status Ketersediaan",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FilterChip(
                                        selected = formState.status == "tersedia",
                                        onClick = { viewModel.onStatusChange("tersedia") },
                                        label = { Text("Tersedia") }
                                    )
                                    FilterChip(
                                        selected = formState.status == "terjual",
                                        onClick = { viewModel.onStatusChange("terjual") },
                                        label = { Text("Terjual") }
                                    )
                                }

                                val errorText = formState.validationError
                                    ?: (submitState as? Resource.Error)?.message
                                if (!errorText.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = errorText,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                val isSubmitting = submitState is Resource.Loading
                                Button(
                                    onClick = { viewModel.submit(editId) },
                                    enabled = !isSubmitting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Text(
                                            text = if (isEditMode) "Simpan Perubahan" else "Simpan Hewan",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
