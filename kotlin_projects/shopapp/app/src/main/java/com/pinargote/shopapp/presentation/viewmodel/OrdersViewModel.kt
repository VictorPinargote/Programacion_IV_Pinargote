package com.pinargote.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinargote.shopapp.domain.model.Order
import com.pinargote.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrdersUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val statusFilter: String = "",
    val page: Int = 1,
)

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val repository: OrderRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersUiState())
    val state: StateFlow<OrdersUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun refresh() = load(reset = true)

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return
        load(reset = false)
    }

    fun setStatusFilter(status: String) {
        _state.update { it.copy(statusFilter = status, orders = emptyList()) }
        refresh()
    }

    private fun load(reset: Boolean) {
        // Una recarga cancela la anterior para no mezclar resultados de otro filtro.
        loadJob?.cancel()
        _state.update {
            it.copy(isLoading = reset, isLoadingMore = !reset, error = null)
        }
        val page = if (reset) 1 else _state.value.page + 1
        val status = _state.value.statusFilter.ifBlank { null }

        loadJob = viewModelScope.launch {
            repository.getOrders(page = page, status = status)
                .onSuccess { (newOrders, total) ->
                    _state.update { s ->
                        val orders = if (reset) newOrders else (s.orders + newOrders).distinctBy { it.id }
                        s.copy(
                            orders = orders,
                            total = total,
                            hasMore = newOrders.isNotEmpty() && orders.size < total,
                            page = page,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            hasMore = false,
                            error = e.message ?: "No se pudieron cargar los pedidos",
                        )
                    }
                }
        }
    }
}
