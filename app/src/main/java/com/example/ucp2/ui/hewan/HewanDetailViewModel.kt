package com.example.ucp2.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HewanDetailViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _detailState = MutableStateFlow<Resource<Hewan>>(Resource.Loading)
    val detailState: StateFlow<Resource<Hewan>> = _detailState.asStateFlow()

    private val _deleteState = MutableStateFlow<Resource<String>>(Resource.Idle)
    val deleteState: StateFlow<Resource<String>> = _deleteState.asStateFlow()

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = Resource.Loading
            _detailState.value = hewanRepository.getHewanById(id)
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading
            _deleteState.value = hewanRepository.deleteHewan(id)
        }
    }

    fun resetDeleteState() {
        _deleteState.value = Resource.Idle
    }

    class Factory(private val hewanRepository: HewanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HewanDetailViewModel(hewanRepository) as T
        }
    }
}
