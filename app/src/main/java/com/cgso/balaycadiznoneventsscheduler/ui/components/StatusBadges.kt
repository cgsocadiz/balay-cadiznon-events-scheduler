package com.cgso.balaycadiznoneventsscheduler.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.MemberRole
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BadgeStyle
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale

@Composable
fun StatusBadge(
    text: String,
    style: BadgeStyle,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = style.container,
        border = BorderStroke(1.dp, style.border)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = style.content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = uiScale.dp(9.dp),
                vertical = uiScale.dp(3.dp)
            )
        )
    }
}

@Composable
fun EventStatusBadge(
    status: EventStatus,
    modifier: Modifier = Modifier
) {
    val colors = LocalStatusColors.current
    val style = when (status) {
        EventStatus.CONFIRMED -> colors.confirmed
        EventStatus.TENTATIVE -> colors.tentative
        EventStatus.CANCELLED -> colors.cancelled
    }
    StatusBadge(text = status.label, style = style, modifier = modifier)
}

@Composable
fun EventCategoryBadge(
    category: EventCategory,
    modifier: Modifier = Modifier
) {
    val colors = LocalStatusColors.current
    val style = when (category) {
        EventCategory.GOVERNMENT -> colors.government
        EventCategory.PRIVATE -> colors.privateEvent
    }
    StatusBadge(text = category.label, style = style, modifier = modifier)
}

@Composable
fun PaymentStatusBadge(
    paymentStatus: PaymentStatus,
    modifier: Modifier = Modifier
) {
    val colors = LocalStatusColors.current
    val style = when (paymentStatus) {
        PaymentStatus.PAID -> colors.paid
        PaymentStatus.PARTIAL -> colors.partial
        PaymentStatus.UNPAID -> colors.unpaid
        PaymentStatus.EXEMPT -> colors.exempt
        PaymentStatus.WAIVED -> colors.waived
    }
    StatusBadge(text = paymentStatus.label, style = style, modifier = modifier)
}

@Composable
fun MemberRoleBadge(
    role: MemberRole,
    modifier: Modifier = Modifier
) {
    val colors = LocalStatusColors.current
    val style = when (role) {
        MemberRole.ADMIN -> colors.privateEvent
        MemberRole.MANAGER -> colors.government
        MemberRole.STAFF -> colors.waived
    }
    StatusBadge(text = role.label, style = style, modifier = modifier)
}
