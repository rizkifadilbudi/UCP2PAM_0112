package com.example.ucp2.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoadingInitial: Boolean = false,
    val initialError: String? = null,
    val validationError: String? = null
)

class HewanFormViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(HewanFormUiState())
    val formState: StateFlow<HewanFormUiState> = _formState.asStateFlow()

    private val _submitState = MutableStateFlow<Resource<Hewan>>(Resource.Idle)
    val submitState: StateFlow<Resource<Hewan>> = _submitState.asStateFlow()

    private var loadedId: Int? = null

    fun loadForEdit(id: Int) {
        if (loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            _formState.update { it.copy(isLoadingInitial = true, initialError = null) }
            when (val result = hewanRepository.getHewanById(id)) {
                is Resource.Success -> {
                    val item = result.data
                    _formState.update {
                        it.copy(
                            nama = item.nama,
                            jenis = item.jenis,
                            tanggalLahir = item.tanggalLahir?.take(10).orEmpty(),
                            harga = item.harga.toString(),
                            status = item.status.lowercase(),
                            isLoadingInitial = false
                        )
                    }
                }
                is Resource.Error -> {
                    _formState.update {
                        it.copy(
                            isLoadingInitial = false,
                            initialError = result.message
                        )
                    }
                    if (result.isUnauthorized) {
                        _submitState.value = result
                    }
                }
                else -> Unit
            }
        }
    }

    fun onNamaChange(value: String) {
        _formState.update { it.copy(nama = value, validationError = null) }
    }

    fun onJenisChange(value: String) {
        _formState.update { it.copy(jenis = value, validationError = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _formState.update { it.copy(tanggalLahir = value, validationError = null) }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _formState.update { it.copy(harga = digitsOnly, validationError = null) }
    }

    fun onStatusChange(value: String) {
        _formState.update { it.copy(status = value, validationError = null) }
    }

    fun submit(editId: Int?) {
        val current = _formState.value
        val nama = current.nama.trim()
        val jenis = current.jenis.trim()
        val hargaInt = current.harga.toIntOrNull()
        val tanggal = current.tanggalLahir.trim().ifBlank { null }

        when {
            nama.isEmpty() -> {
                _formState.update { it.copy(validationError = "Nama hewan wajib diisi") }
                return
            }
            jenis.isEmpty() -> {
                _formState.update { it.copy(validationError = "Jenis hewan wajib diisi") }
                return
            }
            hargaInt == null || hargaInt <= 0 -> {
                _formState.update { it.copy(validationError = "Harga harus berupa angka lebih dari 0") }
                return
            }
            tanggal != null && !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(tanggal) -> {
                _formState.update { it.copy(validationError = "Format tanggal lahir harus YYYY-MM-DD") }
                return
            }
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tanggal,
            harga = hargaInt!!,
            status = current.status
        )

        viewModelScope.launch {
            _submitState.value = Resource.Loading
            _submitState.value = if (editId == null) {
                hewanRepository.createHewan(request)
            } else {
                hewanRepository.updateHewan(editId, request)
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = Resource.Idle
    }

    class Factory(private val hewanRepository: HewanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HewanFormViewModel(hewanRepository) as T
        }
    }
}
