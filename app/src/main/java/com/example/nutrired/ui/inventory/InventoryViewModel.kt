package com.example.nutrired.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrired.data.DonationItem
import com.example.nutrired.data.DonationRepository
import com.example.nutrired.ui.common.daysUntil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: DonationRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _onlyUrgent = MutableStateFlow(false)
    val onlyUrgent: StateFlow<Boolean> = _onlyUrgent

    val items: StateFlow<List<DonationItem>> = combine(
        repository.getLocalDonations(), _searchQuery, _onlyUrgent
    ) { all, query, urgent ->
        all.filter { item ->
            (query.isBlank() || item.name.contains(query, ignoreCase = true)) &&
                (!urgent || item.isUrgent)
        }.sortedWith(
            compareByDescending<DonationItem> { it.isUrgent }
                .thenBy { daysUntil(it.expirationDate) ?: Int.MAX_VALUE }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onToggleOnlyUrgent() {
        _onlyUrgent.value = !_onlyUrgent.value
    }
}