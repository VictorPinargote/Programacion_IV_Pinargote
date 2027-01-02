package com.pinargote.shopapp.presentation.ui.client.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pinargote.shopapp.presentation.components.StudentBanner
import com.pinargote.shopapp.presentation.viewmodel.AuthViewModel
import com.pinargote.shopapp.theme.*

/** Al cerrar sesión, NavGraph detecta el cambio y vuelve a Login. */
@Composable
fun ProfileScreen(authViewModel: AuthViewModel) {
    val user by authViewModel.currentUser.collectAsState()
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudentBanner()
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(80.dp).background(Accent, CircleShape), Alignment.Center) {
            Text(
                text = user?.username?.take(1)?.uppercase() ?: "?",
                style = MaterialTheme.typography.displayLarge,
                color = OnAccent,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(user?.username ?: "—", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text(user?.email ?: "—", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(24.dp))

        Surface(color = Surface, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Información de la cuenta", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                InfoRow("ID de usuario", user?.id?.toString() ?: "—")
                HorizontalDivider(color = BorderLight)
                InfoRow("Usuario", user?.username ?: "—")
                HorizontalDivider(color = BorderLight)
                InfoRow("Email", user?.email ?: "—")
                HorizontalDivider(color = BorderLight)
                InfoRow("Rol", if (user?.isStaff == true) "Administrador" else "Cliente")
            }
        }
        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = { showConfirm = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Error),
            border = BorderStroke(1.dp, Error),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Cerrar sesión")
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = Surface,
            title = { Text("¿Cerrar sesión?", color = TextPrimary) },
            text = { Text("Tu sesión se cerrará en este dispositivo.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    authViewModel.logout()
                }) { Text("Cerrar sesión", color = Error) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancelar", color = TextSecondary) }
            },
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}
