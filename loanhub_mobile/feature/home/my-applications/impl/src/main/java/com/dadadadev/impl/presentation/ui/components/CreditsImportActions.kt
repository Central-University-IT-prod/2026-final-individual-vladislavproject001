package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dadadadev.designsystem.components.CreditAssistantFormatButtons

@Composable
fun CreditsImportActions(
    isFileOperationInProgress: Boolean,
    fileOperationMessage: String?,
    onImportJsonClick: () -> Unit,
    onImportCsvClick: () -> Unit,
) {
    var showImportFormats by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = { showImportFormats = !showImportFormats },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
        ) {
            androidx.compose.material3.Icon(Icons.Outlined.FileUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Импортировать", style = MaterialTheme.typography.labelLarge)
        }

        AnimatedVisibility(
            visible = showImportFormats,
            enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 3 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 3 },
        ) {
            CreditAssistantFormatButtons(
                onJsonClick = onImportJsonClick,
                onCsvClick = onImportCsvClick,
                enabled = !isFileOperationInProgress,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (fileOperationMessage != null && isFileOperationInProgress) {
            Text(
                text = fileOperationMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
