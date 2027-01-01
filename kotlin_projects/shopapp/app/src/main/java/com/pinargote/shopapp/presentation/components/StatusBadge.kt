package com.pinargote.shopapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pinargote.shopapp.domain.model.OrderStatus
import com.pinargote.shopapp.theme.StatusCancelled
import com.pinargote.shopapp.theme.StatusConfirmed
import com.pinargote.shopapp.theme.StatusDelivered
import com.pinargote.shopapp.theme.StatusPending
import com.pinargote.shopapp.theme.StatusShipped

fun orderStatusColor(status: OrderStatus): Color = when (status) {
    OrderStatus.PENDING -> StatusPending
    OrderStatus.CONFIRMED -> StatusConfirmed
    OrderStatus.SHIPPED -> StatusShipped
    OrderStatus.DELIVERED -> StatusDelivered
    OrderStatus.CANCELLED -> StatusCancelled
}

@Composable
fun StatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
    val color = orderStatusColor(status)
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.10f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Text(status.label, color = color, style = MaterialTheme.typography.labelSmall)
    }
}
