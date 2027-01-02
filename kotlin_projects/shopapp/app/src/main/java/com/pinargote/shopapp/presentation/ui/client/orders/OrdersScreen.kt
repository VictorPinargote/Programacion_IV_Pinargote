package com.pinargote.shopapp.presentation.ui.client.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pinargote.shopapp.domain.model.Order
import com.pinargote.shopapp.domain.model.OrderStatus
import com.pinargote.shopapp.domain.model.taxOf
import com.pinargote.shopapp.presentation.components.ErrorScreen
import com.pinargote.shopapp.presentation.components.LoadingScreen
import com.pinargote.shopapp.presentation.components.StatusBadge
import com.pinargote.shopapp.presentation.components.StudentBanner
import com.pinargote.shopapp.presentation.components.formatDate
import com.pinargote.shopapp.presentation.components.formatPrice
import com.pinargote.shopapp.presentation.viewmodel.OrdersViewModel
import com.pinargote.shopapp.theme.*

private val STATUS_FILTERS =
    listOf("" to "Todos") + OrderStatus.entries.map { it.value to it.label }

@Composable
fun OrdersScreen(
    onOrderClick: (Int) -> Unit,
    viewModel: OrdersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    // Se recarga al entrar para incluir los pedidos recién confirmados.
    LaunchedEffect(Unit) { viewModel.refresh() }

    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= 0 && last >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(nearEnd, state.orders.size) {
        if (nearEnd) viewModel.loadMore()
    }

    Column(Modifier.fillMaxSize().background(Background)) {
        Surface(color = Surface) {
            Column(Modifier.padding(16.dp)) {
                StudentBanner()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Mis pedidos", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            text = if (state.isLoading) "Cargando..." else "${state.total} pedidos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = TextSecondary)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(STATUS_FILTERS) { (value, label) ->
                        FilterChip(
                            selected = state.statusFilter == value,
                            onClick = { viewModel.setStatusFilter(value) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Accent,
                                selectedLabelColor = OnAccent,
                                containerColor = Surface2,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }
            }
        }

        val error = state.error
        when {
            state.isLoading && state.orders.isEmpty() -> LoadingScreen("Cargando pedidos...")
            error != null && state.orders.isEmpty() -> ErrorScreen(error, onRetry = viewModel::refresh)
            state.orders.isEmpty() -> EmptyOrders(filtered = state.statusFilter.isNotBlank())
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.orders, key = { it.id }) { order ->
                    OrderCard(order = order, onClick = { onOrderClick(order.id) })
                }
                if (state.isLoadingMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                            CircularProgressIndicator(color = Accent, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOrders(filtered: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("📦", fontSize = 52.sp)
        Text(
            text = if (filtered) "Sin pedidos con este estado" else "Sin pedidos",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )
        Text("Tus pedidos aparecerán aquí", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Pedido #${order.id}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(formatDate(order.createdAt), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                StatusBadge(order.status)
            }
            Spacer(Modifier.height(12.dp))

            order.items.take(3).forEach { item ->
                Text(
                    text = "${item.quantity} × ${item.productName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (order.items.size > 3) {
                Text(
                    text = "+${order.items.size - 3} más",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextFaint,
                )
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp), color = BorderLight)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (order.numItems == 1) "1 producto" else "${order.numItems} productos",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                // El total del backend no incluye IVA; se suma igual que en el detalle.
                Text(
                    text = formatPrice(order.total + taxOf(order.total)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                )
            }
        }
    }
}
