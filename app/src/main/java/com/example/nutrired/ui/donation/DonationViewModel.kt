package com.example.nutrired.ui.donation
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrired.NutriRedApp
import com.example.nutrired.data.model.DonationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.nutrired.sync.SyncScheduler
class DonationViewModel(application: Application) :
    AndroidViewModel(application) {
    private val repository = (application as NutriRedApp).repository
    private val _uiState = MutableStateFlow<List<DonationItem>>(emptyList())
    val uiState: StateFlow<List<DonationItem>> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getLocalDonations().collect { donations ->
                _uiState.value = donations
            }
        }
    }

    fun registerDonation(
        name: String,
        type: String,
        isUrgent: Boolean,
        time: String,
        quantity: Int = 1,
        expirationDate: String = ""
    ) {
        viewModelScope.launch {
            val newDonation = DonationItem(
                name = name,
                type = type,
                isUrgent = isUrgent,
                scheduledTime = time,
                quantity = quantity,
                expirationDate = expirationDate
            )
            repository.saveDonationLocally(newDonation)
            SyncScheduler.enqueue(getApplication())
        }
    }
}