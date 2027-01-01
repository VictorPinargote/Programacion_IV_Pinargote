package com.pinargote.shopapp.presentation.ui.client.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pinargote.shopapp.domain.model.Order
import com.pinargote.shopapp.domain.model.OrderItem
import com.pinargote.shopapp.domain.model.OrderStatus
import com.pinargote.shopapp.domain.model.TAX_RATE
import com.pinargote.shopapp.domain.model.taxOf
import com.pinargote.shopapp.presentation.components.ErrorScreen
import com.pinargote.shopapp.presentation.components.LoadingScreen
import com.pinargote.shopapp.presentation.components.StatusBadge
import com.pinargote.shopapp.presentation.components.formatDate
import com.pinargote.shopapp.presentation.components.formatPrice
import com.pinargote.shopapp.presentation.viewmodel.OrderDetailUiState
import com.pinargote.shopapp.presentation.viewmodel.OrderDetailViewModel
import com.pinargote.shopapp.theme.*

private val PROGRESS_STEPS = listOf(
    OrderStatus.PENDING,
    OrderStatus.CONFIRMED,
    OrderStatus.SHIPPED,
    OrderStatus.DELIVERED,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(orderId) { viewModel.load(orderId) }

    val order = (state as? OrderDetailUiState.Success)?.order

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0),
                title = {
                    Column {
                        Text("Pedido #$orderId", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        if (order != null) {
                            Text(
                                text = formatDate(order.createdAt, withTime = true),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
                    }
                },
                actions = { if (order != null) StatusBadge(order.status, Modifier.padding(end = 16.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                OrderDetailUiState.Loading -> LoadingScreen("Cargando pedido...")
                is OrderDetailUiState.Error -> ErrorScreen(s.message, onRetry = { viewModel.load(orderId) })
                is OrderDetailUiState.Success -> OrderDetailContent(s.order)
            }
        }
    }
}

@Composable
private fun OrderDetailContent(order: Order) {
    // El backend guarda el total sin IVA, así que el impuesto se suma encima.
    val subtotal = order.total
    val tax = taxOf(subtotal)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (order.status == OrderStatus.CANCELLED) {
            Surface(
                color = Error.copy(alpha = 0.08f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Este pedido fue cancelado", color = Error, modifier = Modifier.padding(16.dp))
            }
        } else {
            SectionCard("Estado del pedido") {
                OrderProgressBar(currentStep = PROGRESS_STEPS.indexOf(order.status))
            }
        }

        SectionCard("Productos (${order.numItems})") {
            order.items.forEach { OrderItemRow(it) }
        }

        SectionCard("Resumen") {
            TotalLine("Subtotal (sin IVA)", subtotal)
            TotalLine("IVA (${(TAX_RATE * 100).toInt()}%)", tax)
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Border)
            TotalLine("Total", subtotal + tax, isFinal = true)
        }

        Text(
            text = "Actualizado: ${formatDate(order.updatedAt, withTime = true)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextFaint,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun OrderProgressBar(currentStep: Int) {
    Row(Modifier.fillMaxWidth()) {
        PROGRESS_STEPS.forEachIndexed { index, step ->
            val done = index <= currentStep
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Cada paso dibuja media línea a cada lado; los extremos van vacíos.
                    ProgressLine(visible = index > 0, done = done, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier.size(32.dp).background(if (done) Accent else Surface2, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (done) "✓" else "${index + 1}",
                            color = if (done) OnAccent else TextFaint,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    ProgressLine(
                        visible = index < PROGRESS_STEPS.lastIndex,
                        done = index < currentStep,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = step.label,
                    fontSize = 11.sp,
                    color = if (done) Accent else TextFaint,
                    fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ProgressLine(visible: Boolean, done: Boolean, modifier: Modifier) {
    val color = if (done) Accent else Border
    Box(modifier.height(2.dp).then(if (visible) Modifier.background(color) else Modifier))
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Surface, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            content()
        }
    }
}

@Composable
private fun OrderItemRow(item: OrderItem) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(item.productName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 2)
            Text(
                text = "${formatPrice(item.unitPrice)} × ${item.quantity} ud.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Text(formatPrice(item.subtotal), style = MaterialTheme.typography.titleMedium, color = Accent)
    }
}

@Composable
private fun TotalLine(label: String, value: Double, isFinal: Boolean = false) {
    val style = if (isFinal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style, color = if (isFinal) TextPrimary else TextSecondary)
        Text(formatPrice(value), style = style, color = if (isFinal) Accent else TextPrimary)
    }
}
