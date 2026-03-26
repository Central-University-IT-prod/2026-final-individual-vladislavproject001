package com.dadadadev.loanhub_manager.feature.catalog.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dadadadev.loanhub_manager.feature.auth.presentation.AuthUiState
import com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel.CatalogState
import com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel.CatalogViewModel
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val state by viewModel.collectAsState()

    CatalogScreen(
        state = state,
        onRetry = viewModel::bootstrap,
        onConfirm = viewModel::confirmApplication,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogState,
    onRetry: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    if (state.authState == AuthUiState.AUTHORIZING) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Авторизация гостя...")
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Заявки") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            state.errorMessage?.let { message ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(onClick = onRetry) {
                        Text("Повторить")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                items(
                    items = state.applications,
                    key = { it.id },
                ) { application ->
                    val isConfirming = application.id in state.confirmingIds
                    val canConfirm = !isConfirming && !application.status.equals("APPROVED", ignoreCase = true)

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = application.type,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(text = "ID: ${application.id}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Статус: ${application.status}")
                            Text(text = "Создано: ${application.createdAt}")

                            if (application.status.equals("APPROVED", ignoreCase = true)) {
                                Text(
                                    text = "Уже подтверждена",
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Button(
                                    onClick = { onConfirm(application.id) },
                                    enabled = canConfirm,
                                ) {
                                    if (isConfirming) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text("Подтвердить заявку")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
