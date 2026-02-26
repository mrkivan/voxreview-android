package com.tnm.voxreview.presentation.settings.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tnm.voxreview.R
import com.tnm.voxreview.sdk.core.DeepSeekModel
import com.tnm.voxreview.sdk.core.GeminiModel
import com.tnm.voxreview.sdk.core.OllamaModel
import com.tnm.voxreview.sdk.core.OpenAiModel
import com.tnm.voxreview.sdk.core.VoxVendorType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorConfigBottomSheet(
    vendor: VoxVendorType,
    apiKey: String,
    modelId: String,
    baseUrl: String,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onBaseUrlChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {

    val models = when (vendor) {
        VoxVendorType.OLLAMA -> OllamaModel.entries
        VoxVendorType.GEMINI -> GeminiModel.entries
        VoxVendorType.OPENAI -> OpenAiModel.entries
        VoxVendorType.DEEPSEEK -> DeepSeekModel.entries
    }

    var expanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = vendor.label,
                style = MaterialTheme.typography.titleLarge
            )

            // Remote vendors need API Key
            if (vendor != VoxVendorType.OLLAMA) {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = onApiKeyChange,
                    label = { Text(stringResource(R.string.label_api_key)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Ollama needs Base URL
            if (vendor == VoxVendorType.OLLAMA) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = onBaseUrlChange,
                    label = { Text(stringResource(R.string.label_server_url)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Model Dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {

                OutlinedTextField(
                    value = models.find { it.modelId == modelId }?.label.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_model)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    },
                    modifier = Modifier
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryEditable,
                            enabled = true
                        )
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    models.forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model.label) },
                            onClick = {
                                onModelChange(model.modelId)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_save))
            }
        }
    }
}