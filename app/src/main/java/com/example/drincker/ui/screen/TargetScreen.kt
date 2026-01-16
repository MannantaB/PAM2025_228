package com.example.drincker.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drincker.ui.theme.SuccessGreen
import com.example.drincker.ui.theme.WaterBlue
import com.example.drincker.ui.viewmodel.TargetViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetScreen(
    onLogout: () -> Unit = {},
    viewModel: TargetViewModel = hiltViewModel()
) {
    val targetState by viewModel.targetState.collectAsState()
    val setTargetState by viewModel.setTargetState.collectAsState()

    var newTarget by remember { mutableStateOf("") }
    var showSuccessMessage by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(setTargetState.isSuccess) {
        if (setTargetState.isSuccess) {
            showSuccessMessage = true
            viewModel.resetSetTargetState()
            newTarget = ""
        }
    }

    LaunchedEffect(showSuccessMessage) {
        if (showSuccessMessage) {
            kotlinx.coroutines.delay(2000)
            showSuccessMessage = false
        }
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with Logout button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daily Target",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = { showLogoutDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        when {
            targetState.isLoading -> {
                CircularProgressIndicator()
            }
            targetState.error != null -> {
                Text(
                    text = targetState.error!!,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.loadTarget() }) {
                    Text("Retry")
                }
            }
            else -> {
                if (!targetState.hasTarget) {
                    // No target set yet - show "Set Your First Target" UI
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = WaterBlue.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = "Target",
                                modifier = Modifier.size(48.dp),
                                tint = WaterBlue
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Set Your First Target",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = WaterBlue
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Start your hydration journey by setting a daily water intake target",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Current Target Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = WaterBlue.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = "Target",
                                modifier = Modifier.size(48.dp),
                                tint = WaterBlue
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Current Target",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${targetState.target?.targetMl ?: 0} ml",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = WaterBlue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Update Target Section
                Text(
                    text = if (targetState.hasTarget) "Update Target" else "Set Target",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = newTarget,
                    onValueChange = { newTarget = it.filter { char -> char.isDigit() } },
                    label = { Text("New Target (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    suffix = { Text("ml") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Preset targets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TargetPresetChip(amount = 2000) { newTarget = "2000" }
                    TargetPresetChip(amount = 2500) { newTarget = "2500" }
                    TargetPresetChip(amount = 3000) { newTarget = "3000" }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (setTargetState.error != null) {
                    Text(
                        text = setTargetState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                if (showSuccessMessage) {
                    Text(
                        text = "✓ Target updated successfully!",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        newTarget.toIntOrNull()?.let { viewModel.setTarget(it) }
                    },
                    enabled = !setTargetState.isLoading &&
                            newTarget.isNotBlank() &&
                            newTarget.toIntOrNull() != null &&
                            newTarget.toInt() > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (setTargetState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (targetState.hasTarget) "Update Target" else "Set Target",
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TargetPresetChip(amount: Int, onClick: () -> Unit) {
    FilterChip(
        onClick = onClick,
        label = { Text("${amount}ml") },
        selected = false
    )
}