package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.ComboBox
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Switcher
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.component.TooltipBox
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.Subtract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.awt.FileDialog
import java.awt.Frame
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isWritable

/**
 * A settings row: a fixed-width label on the left and the control on the
 * right, mirroring the label/control layout of the old Swing panels.
 */
@OptIn(ExperimentalFluentApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingRow(
    label: String,
    tooltip: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(160.dp),
            style = FluentTheme.typography.body,
            color = FluentTheme.colors.text.text.primary,
        )
        val control = @Composable {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
        if (tooltip != null) {
            TooltipBox(
                tooltip = { Text(tooltip) },
                modifier = Modifier.weight(1f),
            ) {
                control()
            }
        } else {
            control()
        }
    }
}

/** A labelled on/off [Switcher] with the switch right-aligned. */
@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        Spacer(Modifier.weight(1f))
        Switcher(
            checked = checked,
            onCheckStateChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/** A labelled single-line [TextField]. */
@Composable
fun TextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tooltip: String? = null,
    enabled: Boolean = true,
    password: Boolean = false,
    modifier: Modifier = Modifier,
) {
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            maxLines = 1,
            isClearable = false,
            visualTransformation =
                if (password) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
        )
    }
}

/** A labelled integer stepper: minus button, numeric field, plus button. */
@Composable
fun NumberStepper(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    min: Int,
    max: Int,
    step: Int = 1,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        StepperButton(
            onClick = { onValueChange((value - step).coerceIn(min, max)) },
            enabled = enabled && value > min,
            icon = Icons.Regular.Subtract,
        )
        TextField(
            value = text,
            onValueChange = {
                text = it
                it.toIntOrNull()?.let { parsed -> onValueChange(parsed.coerceIn(min, max)) }
            },
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            maxLines = 1,
            isClearable = false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        StepperButton(
            onClick = { onValueChange((value + step).coerceIn(min, max)) },
            enabled = enabled && value < max,
            icon = Icons.Regular.Add,
        )
    }
}

/** A labelled decimal stepper with the same layout as [NumberStepper]. */
@Composable
fun DoubleStepper(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    min: Double,
    max: Double,
    step: Double,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        StepperButton(
            onClick = { onValueChange((value - step).coerceIn(min, max)) },
            enabled = enabled && value > min,
            icon = Icons.Regular.Subtract,
        )
        TextField(
            value = text,
            onValueChange = {
                text = it
                it.toDoubleOrNull()?.let { parsed -> onValueChange(parsed.coerceIn(min, max)) }
            },
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            maxLines = 1,
            isClearable = false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        StepperButton(
            onClick = { onValueChange((value + step).coerceIn(min, max)) },
            enabled = enabled && value < max,
            icon = Icons.Regular.Add,
        )
    }
}

/** A labelled enum dropdown showing the enum constant names. */
@Composable
fun <E : Enum<E>> EnumDropdown(
    label: String,
    value: E,
    onValueChange: (E) -> Unit,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val entries =
        remember {
            value::class.java.enumConstants
                ?.toList()
                .orEmpty()
        }
    val selected = entries.indexOf(value).takeIf { it >= 0 }
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        ComboBox(
            items = entries.map { it.name },
            selected = selected,
            onSelectionChange = { index, _ -> onValueChange(entries[index]) },
            disabled = !enabled,
            modifier = Modifier.weight(1f),
        )
    }
}

/** A labelled directory path field with a native folder chooser button. */
@Composable
fun DirectoryField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(label = label, tooltip = tooltip, modifier = modifier) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            maxLines = 1,
            isClearable = false,
        )
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = {
                val chooser = FileDialog(null as Frame?, "Select Directory", FileDialog.LOAD)
                if (value.isNotBlank()) {
                    chooser.directory = value
                }
                chooser.isVisible = true
                chooser.directory?.let(onValueChange)
            },
            disabled = !enabled,
            iconOnly = true,
        ) {
            Icon(Icons.Regular.Folder, contentDescription = null)
        }
    }
}

/** [ToggleRow] bound to a [StateFlow] of Boolean. */
@Composable
fun StateFlowToggleRow(
    flow: MutableStateFlow<Boolean>,
    label: String,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val checked by flow.collectAsState()
    ToggleRow(
        label = label,
        checked = checked,
        onCheckedChange = { flow.value = it },
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

/**
 * [TextFieldRow] bound to a [StateFlow] of String. The field keeps its own
 * text so partially-typed (invalid) input stays visible; the flow is only
 * updated when [validate] accepts the text.
 */
@Composable
fun StateFlowTextFieldRow(
    flow: MutableStateFlow<String>,
    label: String,
    tooltip: String? = null,
    enabled: Boolean = true,
    password: Boolean = false,
    validate: (String) -> Boolean = { it.isNotBlank() },
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    var text by remember { mutableStateOf(value) }
    LaunchedEffect(value) { text = value }
    TextFieldRow(
        label = label,
        value = text,
        onValueChange = {
            text = it
            if (validate(it)) {
                flow.value = it
            }
        },
        tooltip = tooltip,
        enabled = enabled,
        password = password,
        modifier = modifier,
    )
}

/** [NumberStepper] bound to a [StateFlow] of Int. */
@Composable
fun StateFlowNumberStepper(
    flow: MutableStateFlow<Int>,
    label: String,
    min: Int,
    max: Int,
    step: Int = 1,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    NumberStepper(
        label = label,
        value = value,
        onValueChange = { flow.value = it },
        min = min,
        max = max,
        step = step,
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

/** [DoubleStepper] bound to a [StateFlow] of Double. */
@Composable
fun StateFlowDoubleStepper(
    flow: MutableStateFlow<Double>,
    label: String,
    min: Double,
    max: Double,
    step: Double,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    DoubleStepper(
        label = label,
        value = value,
        onValueChange = { flow.value = it },
        min = min,
        max = max,
        step = step,
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

/** [EnumDropdown] bound to a [StateFlow] of an enum. */
@Composable
fun <E : Enum<E>> StateFlowEnumDropdown(
    flow: MutableStateFlow<E>,
    label: String,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    EnumDropdown(
        label = label,
        value = value,
        onValueChange = { flow.value = it },
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

/**
 * [DirectoryField] bound to a [StateFlow] of String. Mirrors the old Swing
 * panels: the flow is updated when the path is blank or an existing/writable
 * directory can be created at it.
 */
@Composable
fun StateFlowDirectoryField(
    flow: MutableStateFlow<String>,
    label: String,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    var text by remember { mutableStateOf(value) }
    LaunchedEffect(value) { text = value }
    DirectoryField(
        label = label,
        value = text,
        onValueChange = {
            text = it
            if (
                it.isBlank() ||
                runCatching { Path(it).createDirectories().isWritable() }.getOrElse { false }
            ) {
                flow.value = it
            }
        },
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

@Composable
private fun StepperButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
) {
    Button(
        onClick = onClick,
        disabled = !enabled,
        iconOnly = true,
    ) {
        Icon(icon, contentDescription = null)
    }
}
