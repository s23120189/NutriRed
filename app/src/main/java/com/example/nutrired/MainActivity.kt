package com.example.nutrired
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.nutrired.ui.donation.DonationViewModel
import com.example.nutrired.ui.donation.WindowSizeClass
import com.example.nutrired.ui.inventory.InventoryViewModel
import com.example.nutrired.ui.login.LoginScreen
import com.example.nutrired.ui.login.LoginViewModel
import com.example.nutrired.ui.navigation.NutriNavGraph
class MainActivity : ComponentActivity() {
    private val donationViewModel: DonationViewModel by viewModels()
    private val inventoryViewModel: InventoryViewModel by viewModels()
    private val loginViewModel: LoginViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val metrics = resources.displayMetrics
                    val widthDp = metrics.widthPixels / metrics.density
                    val windowSize = if (widthDp > 600)
                        WindowSizeClass.EXPANDED else WindowSizeClass.COMPACT
                    val estado by loginViewModel.uiState.collectAsState()
                    when {
                        estado.cargandoSesion -> Box(Modifier.fillMaxSize())
                        estado.sesionIniciada -> NutriNavGraph(
                            viewModel = donationViewModel,
                            inventoryViewModel = inventoryViewModel,
                            windowSize = windowSize,
                            rol = estado.rolSeleccionado,
                            onLogout = { loginViewModel.cerrarSesion() }
                        )
                        else -> LoginScreen(viewModel = loginViewModel)
                    }
                }
            }
        }
    }
}