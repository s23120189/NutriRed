package com.example.nutrired.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nutrired.R
import com.example.nutrired.data.model.DonationItem

@Composable
fun DonationCard(item: DonationItem, modifier: Modifier = Modifier) {
    val days = daysUntil(item.expirationDate)
    val expiringSoon = days != null && days <= 2

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                expiringSoon -> MaterialTheme.colorScheme.errorContainer
                item.isUrgent -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.name, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.label_type_time, item.type, item.scheduledTime),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.label_quantity_value, item.quantity),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.label_expires_on, item.expirationDate),
                style = MaterialTheme.typography.bodyMedium
            )
            if (days != null && days <= 2) {
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            if (days < 0) stringResource(R.string.label_expired)
                            else stringResource(R.string.label_expiring_soon, days)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (days < 0) Icons.Default.EventBusy else Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        labelColor = MaterialTheme.colorScheme.onError,
                        leadingIconContentColor = MaterialTheme.colorScheme.onError
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.isUrgent) {
                    AssistChip(
                        onClick = {},
                        label = { Text(stringResource(R.string.label_priority_critical)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PriorityHigh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            stringResource(
                                if (item.isSynced) R.string.label_synced
                                else R.string.label_pending_sync
                            )
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (item.isSynced) Icons.Default.CloudDone else Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}