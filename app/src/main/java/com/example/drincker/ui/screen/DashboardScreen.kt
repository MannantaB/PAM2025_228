package com.example.drincker.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drincker.ui.theme.SuccessGreen
import com.example.drincker.ui.theme.WarningOrange
import com.example.drincker.ui.theme.WaterBlue
import com.example.drincker.ui.theme.WaterBlueLight
import com.example.drincker.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    onNavigateToAddDrink: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val dashboardState by viewModel.dashboardState.collectAsState()
    val quickAddState by viewModel.quickAddState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(quickAddState.isSuccess) {
        if (quickAddState.isSuccess) {

            viewModel.resetQuickAddState()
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
                text = "Today's Progress",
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

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = dashboardState.dashboardData?.date ?: "",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (dashboardState.isLoading) {
            CircularProgressIndicator()
        } else if (dashboardState.error != null) {
            Text(
                text = dashboardState.error!!,
                color = MaterialTheme.colorScheme.error
            )
            Button(onClick = { viewModel.loadDashboard() }) {
                Text("Retry")
            }
        } else {
            dashboardState.dashboardData?.let { data ->
                // Circular Progress
                CircularProgressRing(
                    percentage = data.getPercentageAsInt().coerceIn(0, 100),
                    totalDrink = data.getTotalDrinkMlAsInt(),
                    target = data.targetMl
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Status Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (data.status == "Achieved") SuccessGreen.copy(alpha = 0.1f)
                        else WarningOrange.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (data.status == "Achieved") "🎉 " else "💪 ",
                            fontSize = 24.sp
                        )
                        Text(
                            text = data.status,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (data.status == "Achieved") SuccessGreen else WarningOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Quick Add Buttons
                Text(
                    text = "Quick Add",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickAddButton(amount = 100, onClick = { viewModel.quickAddDrink(100) })
                    QuickAddButton(amount = 250, onClick = { viewModel.quickAddDrink(250) })
                    QuickAddButton(amount = 500, onClick = { viewModel.quickAddDrink(500) })
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Custom Add Button
                Button(
                    onClick = onNavigateToAddDrink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Custom Amount", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun CircularProgressRing(
    percentage: Int,
    totalDrink: Int,
    target: Int
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage.toFloat(),
        animationSpec = tween(durationMillis = 1000),
        label = "progress"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(220.dp)
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            // Background circle
            drawArc(
                color = WaterBlueLight.copy(alpha = 0.3f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
            )

            // Progress arc
            drawArc(
                color = WaterBlue,
                startAngle = -90f,
                sweepAngle = (animatedPercentage / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${percentage}%",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = WaterBlue
            )
            Text(
                text = "$totalDrink / $target ml",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuickAddButton(amount: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(width = 100.dp, height = 48.dp)
    ) {
        Text("+${amount}ml", fontSize = 14.sp)
    }
}