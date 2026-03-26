package com.dadadadev.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.dadadadev.api.HomeTab

@Composable
fun FloatingAssistantNavigation(
    selectedTab: HomeTab,
    navVisible: Boolean,
    onTabSelected: (HomeTab) -> Unit,
    onAddCreditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        HomeTab.entries.map { tab ->
            FloatingNavigationItem(
                key = tab.name,
                label = tab.label,
                activeIcon = tab.activeIcon,
                inactiveIcon = tab.inactiveIcon,
            )
        }
    }

    FloatingAssistantNavigationBar(
        selectedKey = selectedTab.name,
        items = items,
        navVisible = navVisible,
        onItemSelected = { key ->
            onTabSelected(HomeTab.valueOf(key))
        },
        modifier = modifier,
        topContent = {
            AnimatedVisibility(
                visible = selectedTab != HomeTab.Credits,
                enter = fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.8f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                ),
                exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.8f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(bottom = 72.dp),
            ) {
                CompactAddCreditButton(onClick = onAddCreditClick)
            }
        },
    )
}

@Composable
private fun CompactAddCreditButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clearAndSetSemantics { contentDescription = "bp_add_credit_compact" },
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primary,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Кредит",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
