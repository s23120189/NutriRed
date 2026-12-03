package com.example.nutrired.ui.donation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nutrired.R
import com.example.nutrired.ui.common.DonationCard
import com.example.nutrired.ui.common.formatDate
import java.util.Locale

enum class WindowSizeClass { COMPACT, EXPANDED }
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDonationScreen(
    viewModel: DonationViewModel,
    modifier: Modifier = Modifier,
    windowSize: WindowSizeClass
) {
    val donations by viewModel.uiState.collectAsState()

    var foodName by remember { mutableStateOf("") }
    var foodType by remember { mutableStateOf("Perishable") }
    var quantityText by remember { mutableStateOf("") }
    var expirationDate by remember { mutableStateOf("") }
    var isUrgent by remember { mutableStateOf(false) }
    var pickupTime by remember { mutableStateOf("14:00") }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val timeState = rememberTimePickerState(initialHour = 14, initialMinute = 0, is24Hour = true)
    val dateState = rememberDatePickerState()

    val quantity = quantityText.toIntOrNull() ?: 0
    val isFormValid = foodName.isNotBlank() && quantity > 0 && expirationDate.isNotBlank()

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickupTime = String.format(Locale.US, "%02d:%02d", timeState.hour, timeState.minute)
                    showTimePicker = false
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.btn_cancel)) }
            },
            text = { TimePicker(state = timeState) }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateState.selectedDateMillis != null,
                    onClick = {
                        dateState.selectedDateMillis?.let { expirationDate = formatDate(it) }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.btn_cancel)) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text(stringResource(R.string.hint_food_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        quantityText = input.filter { it.isDigit() }
                    },
                    label = { Text(stringResource(R.string.hint_quantity)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = stringResource(R.string.label_type), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = foodType == "Perishable",
                        onClick = { foodType = "Perishable" },
                        label = { Text(stringResource(R.string.label_perishable)) }
                    )
                    FilterChip(
                        selected = foodType == "Non-perishable",
                        onClick = { foodType = "Non-perishable" },
                        label = { Text(stringResource(R.string.label_non_perishable)) }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { showDatePicker = true }) {
                        Text(stringResource(R.string.btn_pick_date))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (expirationDate.isBlank()) stringResource(R.string.label_no_date)
                        else stringResource(R.string.label_expires_on, expirationDate)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isUrgent, onCheckedChange = { isUrgent = it })
                    Text(text = stringResource(R.string.label_urgent))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { showTimePicker = true }) {
                        Text(stringResource(R.string.btn_pick_time))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = stringResource(R.string.label_time_set, pickupTime))
                }

                Button(
                    onClick = {
                        viewModel.registerDonation(foodName, foodType, isUrgent, pickupTime, quantity, expirationDate)
                        foodName = ""
                        quantityText = ""
                        expirationDate = ""
                        isUrgent = false
                    },
                    enabled = isFormValid,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_save))
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(text = stringResource(R.string.title_local_queue), style = MaterialTheme.typography.titleMedium)
            }
        }

        items(donations, key = { it.id }) { item ->
            DonationCard(item = item)
        }
    }
}