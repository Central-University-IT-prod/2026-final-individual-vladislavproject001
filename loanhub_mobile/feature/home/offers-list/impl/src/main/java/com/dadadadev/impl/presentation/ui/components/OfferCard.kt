package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.api.domain.model.PartnerProductPlaceholder
import com.dadadadev.designsystem.components.CreditAssistantCardSurface
import com.dadadadev.designsystem.components.CreditAssistantOutlinedActionButton
import com.dadadadev.designsystem.components.shimmer
import java.text.DecimalFormat

@Composable
fun OfferCard(
    offer: PartnerProduct,
    onTakeInCreditClick: () -> Unit,
) {
    val amountRub = offer.toCreditAmountRub()

    CreditAssistantCardSurface(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OfferImage(
                placeholder = offer.placeholder,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = offer.brand?.ifBlank { "Партнёр" } ?: "Партнёр",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = offer.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = formatPrice(offer.currentPriceU),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                val currentPrice = offer.currentPriceU
                val basicPrice = offer.basicPriceU
                if (currentPrice != null && basicPrice != null && basicPrice > currentPrice) {
                    Text(
                        text = formatPrice(basicPrice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
            }
            offer.placeholder?.productUrl?.let { url ->
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            CreditAssistantOutlinedActionButton(
                text = "Взять в кредит",
                onClick = onTakeInCreditClick,
                enabled = amountRub != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun OfferImage(
    placeholder: PartnerProductPlaceholder?,
    modifier: Modifier = Modifier,
) {
    val urls = remember(placeholder) { resolveOfferImageUrls(placeholder) }
    var imageIndex by remember(urls) { mutableIntStateOf(0) }
    var aspectRatio by remember(urls) { mutableFloatStateOf(1.35f) }
    val url = urls.getOrNull(imageIndex)
    val imageShape = RoundedCornerShape(16.dp)
    BoxWithConstraints(modifier = modifier) {
        val imageHeight = (maxWidth / aspectRatio).coerceIn(220.dp, 620.dp)
        CreditAssistantCardSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight),
            shape = imageShape,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        ) {
            if (url == null) {
                OfferImageFallback()
                return@CreditAssistantCardSurface
            }

            val context = LocalContext.current
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { OfferImageLoading() },
                error = {
                    if (imageIndex < urls.lastIndex) {
                        imageIndex += 1
                    } else {
                        OfferImageFallback()
                    }
                },
                onSuccess = { success ->
                    val drawable = success.result.drawable
                    val width = drawable.intrinsicWidth
                    val height = drawable.intrinsicHeight
                    if (width > 0 && height > 0) {
                        aspectRatio = width.toFloat() / height.toFloat()
                    }
                },
            )
        }
    }
}

private fun resolveOfferImageUrls(placeholder: PartnerProductPlaceholder?): List<String> {
    if (placeholder == null) return emptyList()
    return sequenceOf(
        placeholder.imageUrl,
        placeholder.thumbUrl,
        placeholder.fallbackImageUrl,
    ).mapNotNull { normalizeImageUrl(it) }
        .distinct()
        .toList()
}

private fun normalizeImageUrl(raw: String?): String? {
    val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return when {
        value.startsWith("https://", ignoreCase = true) -> value
        value.startsWith("http://", ignoreCase = true) -> "https://${value.removePrefix("http://")}"
        value.startsWith("//") -> "https:$value"
        value.startsWith("data:", ignoreCase = true) -> value
        else -> "https://$value"
    }
}

@Composable
private fun OfferImageLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .shimmer(cornerRadius = 16.dp),
    )
}

@Composable
private fun OfferImageFallback() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Изображение недоступно",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatPrice(priceU: Long?): String {
    if (priceU == null) return "Цена по запросу"
    val formatter = DecimalFormat("#,###")
    val value = priceU / 100.0
    return "${formatter.format(value)} ₽"
}

fun PartnerProduct.toCreditAmountRub(): Long? {
    val priceMinorUnits = currentPriceU ?: basicPriceU ?: return null
    if (priceMinorUnits <= 0L) return null
    return (priceMinorUnits + 50L) / 100L
}
