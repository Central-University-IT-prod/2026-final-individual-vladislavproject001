package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dadadadev.domain.model.ApplicationType

private data class ProductMeta(
    val icon: ImageVector,
    val subtitle: String,
    val badge: String,
)

@Composable
fun ApplicationTypeCard(
    type: ApplicationType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "application_type_scale_${type.name}",
    )

    val meta = type.toProductMeta()
    val profileTag = when (type) {
        ApplicationType.CONSUMER_CREDIT -> "bp_product_consumer_credit"
        ApplicationType.CREDIT_CARD -> "bp_product_credit_card"
        ApplicationType.MORTGAGE -> "bp_product_mortgage"
        ApplicationType.AUTO_LOAN -> "bp_product_auto_loan"
        ApplicationType.LEASING -> "bp_product_leasing"
    }

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }.clearAndSetSemantics { contentDescription = profileTag },
        shape = RoundedCornerShape(22.dp),
        onClick = onClick,
        interactionSource = interactionSource,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(40.dp)
                        .padding(9.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = type.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                ) {
                    Text(
                        text = meta.badge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun ApplicationType.toProductMeta(): ProductMeta = when (this) {
    ApplicationType.CONSUMER_CREDIT -> ProductMeta(
        icon = Icons.Filled.ShoppingBag,
        subtitle = "Покупки и личные цели",
        badge = "Популярно",
    )

    ApplicationType.CREDIT_CARD -> ProductMeta(
        icon = Icons.Filled.CreditCard,
        subtitle = "Лимит и удобные платежи",
        badge = "Гибкий лимит",
    )

    ApplicationType.MORTGAGE -> ProductMeta(
        icon = Icons.Filled.Home,
        subtitle = "Покупка или рефинансирование жилья",
        badge = "Долгий срок",
    )

    ApplicationType.AUTO_LOAN -> ProductMeta(
        icon = Icons.Filled.DirectionsCar,
        subtitle = "Новый или подержанный автомобиль",
        badge = "Быстрый расчёт",
    )

    ApplicationType.LEASING -> ProductMeta(
        icon = Icons.Filled.BusinessCenter,
        subtitle = "Транспорт и оборудование для бизнеса",
        badge = "Новый продукт",
    )
}
