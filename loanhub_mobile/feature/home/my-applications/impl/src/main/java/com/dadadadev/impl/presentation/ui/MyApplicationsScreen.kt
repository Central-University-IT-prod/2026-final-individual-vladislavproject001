package com.dadadadev.impl.presentation.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.designsystem.components.CreditAssistantSectionTopBar
import com.dadadadev.designsystem.theme.HeaderGradientEnd
import com.dadadadev.designsystem.theme.HeaderGradientStart
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.ui.components.CreditsTabContent
import com.dadadadev.impl.presentation.ui.components.FileOperationProgressCard
import com.dadadadev.impl.presentation.ui.components.GuestAuthProgressCard
import com.dadadadev.impl.presentation.ui.components.InternetWarningCard
import com.dadadadev.impl.presentation.viewmodel.ApplicationsSortOption
import com.dadadadev.impl.presentation.viewmodel.MyApplicationsSideEffect
import com.dadadadev.impl.presentation.viewmodel.MyApplicationsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
fun MyApplicationsScreen(
    scrollProvider: (NavBarScrollProvider) -> Unit,
    onNavigateToCreateApplication: () -> Unit,
    onNavigateToUserApplication: (
        applicationId: ApplicationId,
        applicationType: ApplicationType,
        status: ApplicationStatus,
    ) -> Unit,
    viewModel: MyApplicationsViewModel = koinViewModel(),
) {
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingExportBytes by remember { mutableStateOf<ByteArray?>(null) }
    var isFileIoInProgress by remember { mutableStateOf(false) }
    var fileIoMessage by remember { mutableStateOf<String?>(null) }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isFileIoInProgress = true
            fileIoMessage = "Чтение JSON…"
            val bytes = withContext(Dispatchers.IO) { readBytesFromUri(context, uri) }
            isFileIoInProgress = false
            fileIoMessage = null
            if (bytes == null) {
                snackbarHostState.showSnackbar("Не удалось прочитать JSON-файл")
            } else {
                viewModel.onImportFromFile(bytes, ImportFormat.JSON)
            }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isFileIoInProgress = true
            fileIoMessage = "Чтение CSV…"
            val bytes = withContext(Dispatchers.IO) { readBytesFromUri(context, uri) }
            isFileIoInProgress = false
            fileIoMessage = null
            if (bytes == null) {
                snackbarHostState.showSnackbar("Не удалось прочитать CSV-файл")
            } else {
                viewModel.onImportFromFile(bytes, ImportFormat.CSV)
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val bytes = pendingExportBytes
        pendingExportBytes = null
        if (uri == null || bytes == null) return@rememberLauncherForActivityResult
        scope.launch {
            isFileIoInProgress = true
            fileIoMessage = "Сохранение JSON…"
            val success = withContext(Dispatchers.IO) { writeBytesToUri(context, uri, bytes) }
            isFileIoInProgress = false
            fileIoMessage = null
            snackbarHostState.showSnackbar(
                if (success) "JSON-файл сохранён" else "Не удалось сохранить JSON-файл",
            )
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val bytes = pendingExportBytes
        pendingExportBytes = null
        if (uri == null || bytes == null) return@rememberLauncherForActivityResult
        scope.launch {
            isFileIoInProgress = true
            fileIoMessage = "Сохранение CSV…"
            val success = withContext(Dispatchers.IO) { writeBytesToUri(context, uri, bytes) }
            isFileIoInProgress = false
            fileIoMessage = null
            snackbarHostState.showSnackbar(
                if (success) "CSV-файл сохранён" else "Не удалось сохранить CSV-файл",
            )
        }
    }

    viewModel.collectSideEffect { effect ->
        when (effect) {
            is MyApplicationsSideEffect.NavigateToCreateApplication -> onNavigateToCreateApplication()
            is MyApplicationsSideEffect.NavigateToUserApplication -> onNavigateToUserApplication(
                effect.applicationId,
                effect.applicationType,
                effect.status,
            )

            is MyApplicationsSideEffect.ShowError -> {
                scope.launch { snackbarHostState.showSnackbar(effect.message) }
            }

            is MyApplicationsSideEffect.ShowMessage -> {
                scope.launch { snackbarHostState.showSnackbar(effect.message) }
            }

            is MyApplicationsSideEffect.SaveExportFile -> {
                pendingExportBytes = effect.bytes
                if (effect.format == ExportFormat.JSON) {
                    exportJsonLauncher.launch(effect.suggestedFileName)
                } else {
                    exportCsvLauncher.launch(effect.suggestedFileName)
                }
            }
        }
    }

    CreditAssistantScaffold(
        isLoading = state.isLoading,
        isRefreshing = state.isRefreshing,
        isGuestAuthInProgress = state.isGuestAuthInProgress,
        shouldShowInternetWarning = state.shouldShowInternetWarning,
        isFileOperationInProgress = state.isFileOperationInProgress || isFileIoInProgress,
        fileOperationMessage = fileIoMessage ?: state.fileOperationMessage,
        applications = state.applications,
        query = state.query,
        selectedStatus = state.selectedStatus,
        selectedType = state.selectedType,
        sortOption = state.sortOption,
        snackbarHostState = snackbarHostState,
        onHeroCreateClick = viewModel::onCreateApplicationClick,
        onImportJsonClick = { importJsonLauncher.launch(JSON_MIME_TYPES) },
        onImportCsvClick = { importCsvLauncher.launch(CSV_MIME_TYPES) },
        onExportClick = viewModel::onExportApplicationClick,
        onDeleteClick = viewModel::onDeleteApplicationClick,
        onQueryChange = viewModel::onQueryChange,
        onStatusFilterSelected = viewModel::onStatusFilterSelected,
        onTypeFilterSelected = viewModel::onTypeFilterSelected,
        onSortOptionSelected = viewModel::onSortOptionSelected,
        onResetFilters = viewModel::onResetFilters,
        onPullToRefresh = viewModel::onPullToRefresh,
        onScrollProvider = scrollProvider,
        onOpenApplication = viewModel::onUserApplicationClick,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
private fun CreditAssistantScaffold(
    isLoading: Boolean,
    isRefreshing: Boolean,
    isGuestAuthInProgress: Boolean,
    shouldShowInternetWarning: Boolean,
    isFileOperationInProgress: Boolean,
    fileOperationMessage: String?,
    applications: List<ApplicationSummary>,
    query: String,
    selectedStatus: ApplicationStatus?,
    selectedType: ApplicationType?,
    sortOption: ApplicationsSortOption,
    snackbarHostState: SnackbarHostState,
    onHeroCreateClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onImportCsvClick: () -> Unit,
    onExportClick: (ApplicationSummary, ExportFormat) -> Unit,
    onDeleteClick: (ApplicationSummary) -> Unit,
    onQueryChange: (String) -> Unit,
    onStatusFilterSelected: (ApplicationStatus?) -> Unit,
    onTypeFilterSelected: (ApplicationType?) -> Unit,
    onSortOptionSelected: (ApplicationsSortOption) -> Unit,
    onResetFilters: () -> Unit,
    onPullToRefresh: () -> Unit,
    onScrollProvider: (NavBarScrollProvider) -> Unit,
    onOpenApplication: (ApplicationSummary) -> Unit,
) {
    val creditsListState = rememberLazyListState()
    val navBarScrollProvider = remember(creditsListState) {
        object : NavBarScrollProvider {
            override val scrollState: LazyListState = creditsListState
        }
    }

    LaunchedEffect(navBarScrollProvider) {
        onScrollProvider(navBarScrollProvider)
    }

    val topBarDescriptionVisible by remember(creditsListState) {
        derivedStateOf {
            creditsListState.firstVisibleItemIndex == 0 &&
                creditsListState.firstVisibleItemScrollOffset == 0
        }
    }
    val pullToRefreshState = rememberPullToRefreshState()
    val topBarState = rememberTopAppBarState()
    val topBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)

    Scaffold(
        modifier = Modifier.nestedScroll(topBarScrollBehavior.nestedScrollConnection),
        topBar = {
            CreditAssistantSectionTopBar(
                title = "Мои кредиты",
                description = "Персональный центр ваших обязательств и платежей",
                isDescriptionVisible = topBarDescriptionVisible,
                scrollBehavior = topBarScrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(HeaderGradientStart, HeaderGradientEnd),
                    ),
                )
                .padding(innerPadding),
        ) {
            PullToRefreshBox(
                modifier = Modifier.fillMaxSize(),
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                onRefresh = onPullToRefresh,
                indicator = {
                    PullToRefreshDefaults.LoadingIndicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        state = pullToRefreshState,
                        isRefreshing = isRefreshing,
                    )
                },
            ) {
                CreditsTabContent(
                    listState = creditsListState,
                    isLoading = isLoading,
                    isFileOperationInProgress = isFileOperationInProgress,
                    fileOperationMessage = fileOperationMessage,
                    applications = applications,
                    query = query,
                    selectedStatus = selectedStatus,
                    selectedType = selectedType,
                    sortOption = sortOption,
                    onHeroCreateClick = onHeroCreateClick,
                    onImportJsonClick = onImportJsonClick,
                    onImportCsvClick = onImportCsvClick,
                    onExportClick = onExportClick,
                    onDeleteClick = onDeleteClick,
                    onQueryChange = onQueryChange,
                    onStatusFilterSelected = onStatusFilterSelected,
                    onTypeFilterSelected = onTypeFilterSelected,
                    onSortOptionSelected = onSortOptionSelected,
                    onResetFilters = onResetFilters,
                    onCardClick = onOpenApplication,
                )
            }

            AnimatedVisibility(
                visible = shouldShowInternetWarning,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { -it / 3 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 3 },
            ) {
                InternetWarningCard()
            }

            AnimatedVisibility(
                visible = isGuestAuthInProgress && !shouldShowInternetWarning,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { -it / 3 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 3 },
            ) {
                GuestAuthProgressCard()
            }

            AnimatedVisibility(
                visible = isFileOperationInProgress,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 124.dp),
                enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 3 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 3 },
            ) {
                FileOperationProgressCard(
                    message = fileOperationMessage ?: "Обрабатываем данные...",
                )
            }
        }
    }
}

private fun readBytesFromUri(context: Context, uri: Uri): ByteArray? =
    runCatching {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
    }.getOrNull()

private fun writeBytesToUri(context: Context, uri: Uri, bytes: ByteArray): Boolean =
    runCatching {
        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } != null
    }.getOrDefault(false)

private val JSON_MIME_TYPES = arrayOf(
    "application/json",
    "text/json",
    "application/*",
    "*/*",
)

private val CSV_MIME_TYPES = arrayOf(
    "text/csv",
    "application/csv",
    "text/comma-separated-values",
    "application/vnd.ms-excel",
    "text/plain",
    "*/*",
)
