package com.dadadadev.impl

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlin.math.abs

@Composable
fun ObserveScrollAwareNav(
    listState: LazyListState,
    onVisibilityChange: (Boolean) -> Unit,
) {
    LaunchedEffect(listState) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousOffset = listState.firstVisibleItemScrollOffset

        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val previous = previousIndex * 10_000 + previousOffset
                val current = index * 10_000 + offset
                val delta = current - previous

                if (abs(delta) > 6) {
                    onVisibilityChange(delta < 0 || (index == 0 && offset < 8))
                }

                previousIndex = index
                previousOffset = offset
            }
    }
}