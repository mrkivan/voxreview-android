package com.tnm.voxreview.presentation.settings.widgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.tnm.android.core.ui.view.spinner.config.SmartSpinnerConfig
import com.tnm.android.core.ui.view.spinner.containers.SpinnerBottomSheet
import com.tnm.voxreview.R
import com.tnm.voxreview.domain.model.AppTheme

@Composable
fun appThemeSpinner(
    defaultTheme: AppTheme,
    onSelected: (AppTheme) -> Unit,
): MutableState<Boolean> {

    val showDialog = remember { mutableStateOf(false) }
    val selectedItem =
        remember(defaultTheme) { mutableStateOf(setOf(defaultTheme)) }

    if (showDialog.value) {
        SpinnerBottomSheet(
            config = SmartSpinnerConfig(
                widgetTitle = stringResource(R.string.widget_choose_theme),
                widgetPlaceholder = "",
            ),
            dataItems = AppTheme.entries.toList(),
            selectedItems = selectedItem.value,
            onDismiss = {
                if (selectedItem.value.first() != it.first()) {
                    selectedItem.value = it
                    onSelected(it.first())
                }
                showDialog.value = false
            }
        )
    }

    return showDialog
}
