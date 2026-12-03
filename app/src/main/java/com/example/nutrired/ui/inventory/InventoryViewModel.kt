package com.example.nutrired.ui.inventory

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrired.NutriRedApp
import com.example.nutrired.data.model.DonationItem
import com.example.nutrired.ui.common.daysUntil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as NutriRedApp).repository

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