package com.pinargote.shopapp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinargote.shopapp.presentation.components.StudentBanner
import com.pinargote.shopapp.theme.Accent
import com.pinargote.shopapp.theme.Background
import com.pinargote.shopapp.theme.Border
import com.pinargote.shopapp.theme.BorderLight
import com.pinargote.shopapp.theme.Error
import com.pinargote.shopapp.theme.Info
import com.pinargote.shopapp.theme.ShopAppTheme
import com.pinargote.shopapp.theme.Success
import com.pinargote.shopapp.theme.Surface
import com.pinargote.shopapp.theme.TextFaint
import com.pinargote.shopapp.theme.TextPrimary
import com.pinargote.shopapp.theme.TextSecondary
import com.pinargote.shopapp.theme.Warning

/** Pantalla temporal del módulo 1: comprueba tema, configuración y modelos. */
@Composable
fun VerificationScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("ShopApp", style = MaterialTheme.typography.displayLarge, color = Accent)
        Text(
            "Módulo 1 · Android + Jetpack Compose",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        StudentBanner(Modifier.padding(top = 8.dp, bottom = 24.dp))

        InfoCard(
            title = "Estado del entorno",
            items = listOf(
                "Kotlin" to "2.0.21",
                "Compose BOM" to "2024.10.01",
                "Hilt" to "2.52",
                "Retrofit" to "2.11.0",
                "API URL" to BuildConfig.API_BASE_URL,
            ),
        )
        Spacer(Modifier.height(24.dp))

        SectionTitle("Sistema de diseño", Modifier.align(Alignment.Start))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ColorChip("Accent", Accent, Modifier.weight(1f))
            ColorChip("Success", Success, Modifier.weight(1f))
            ColorChip("Warning", Warning, Modifier.weight(1f))
            ColorChip("Error", Error, Modifier.weight(1f))
            ColorChip("Info", Info, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))

        InfoCard(
            title = "Modelos de dominio",
            items = listOf("Auth.kt", "Category.kt", "Product.kt", "Order.kt", "User.kt")
                .map { "domain/model/$it" to "✓" },
        )
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        modifier = modifier.padding(bottom = 12.dp),
    )
}

@Composable
private fun ColorChip(label: String, color: Color, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(Modifier.size(44.dp).background(color, MaterialTheme.shapes.small))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextFaint,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun InfoCard(title: String, items: List<Pair<String, String>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, MaterialTheme.shapes.medium)
            .border(1.dp, Border, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        SectionTitle(title)
        items.forEachIndexed { index, (label, value) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (index < items.lastIndex) HorizontalDivider(color = BorderLight)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerificationScreenPreview() {
    ShopAppTheme { VerificationScreen() }
}
