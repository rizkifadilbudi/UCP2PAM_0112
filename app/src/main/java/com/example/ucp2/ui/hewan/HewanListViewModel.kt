package com.example.ucp2.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HewanListUiState(
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "semua",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isUnauthorized: Boolean = false
) {
    val totalCount: Int get() = allHewan.size
    val tersediaCount: Int get() = allHewan.count { it.status.equals("tersedia", ignoreCase = true) }
    val terjualCount: Int get() = allHewan.count { it.status.equals("terjual", ignoreCase = true) }
}

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _allHewan = MutableStateFlow<List<Hewan>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedStatus = MutableStateFlow("semua")
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _isUnauthorized = MutableStateFlow(false)

    val username: StateFlow<String?> = authRepository.usernameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val uiState: StateFlow<HewanListUiState> = combine(
        _allHewan,
        _searchQuery,
        _selectedStatus,
        _isLoading,
        _isRefreshing
    ) { list, query, status, loading, refreshing ->
        val filtered = list.filter { item ->
            val matchQuery = query.isBlank() ||
                item.nama.contains(query, ignoreCase = true) ||
                item.jenis.contains(query, ignoreCase = true)
            val matchStatus = status == "semua" ||
                item.status.equals(status, ignoreCase = true)
            matchQuery && matchStatus
        }
        HewanListUiState(
            allHewan = list,
            filteredHewan = filtered,
            searchQuery = query,
            selectedStatus = status,
            isLoading = loading,
            isRefreshing = refreshing
        )
    }.combine(_errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.combine(_isUnauthorized) { state, unauthorized ->
        state.copy(isUnauthorized = unauthorized)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HewanListUiState(isLoading = true)
    )

    init {
        loadHewan()
    }

    fun loadHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else {
                _isLoading.value = true
            }
            _errorMessage.value = null

            when (val result = hewanRepository.getAllHewan()) {
                is Resource.Success -> {
                    _allHewan.value = result.data
                }
                is Resource.Error -> {
                    _errorMessage.value = result.message
                    if (result.isUnauthorized) {
                        _isUnauthorized.value = true
                    }
                }
                else -> Unit
            }

            _isLoading.value = false
            _isRefreshing.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusSelected(status: String) {
        _selectedStatus.value = status
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }

    fun consumeUnauthorized() {
        _isUnauthorized.value = false
    }

    class Factory(
        private val hewanRepository: HewanRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HewanListViewModel(hewanRepository, authRepository) as T
        }
    }
}
