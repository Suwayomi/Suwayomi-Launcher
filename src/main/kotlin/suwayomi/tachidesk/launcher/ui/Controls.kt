package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.graphics.SolidColor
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
import io.github.composefluent.component.TextFieldColorScheme
import io.github.composefluent.component.TextFieldDefaults
import io.github.composefluent.component.TooltipBox
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.Subtract
import io.github.composefluent.surface.Card
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.awt.FileDialog
import java.awt.Frame
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isWritable

/**
 * A rounded card that groups settings rows, mirroring the grouped cards of the
 * Windows Settings app.
 */
@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            content = content,
        )
    }
}

/**
 * A settings row in the Windows Settings style: an optional leading icon, the
 * label with an optional secondary description beneath it, and the control
 * right-aligned.
 */
@OptIn(ExperimentalFluentApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingRow(
    label: String,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(Modifier.width(12.dp))
        }
        Column {
            Text(
                text = label,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.primary,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.text.text.secondary,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (tooltip != null) {
            TooltipBox(
                tooltip = { Text(tooltip) },
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        } else {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/** A labelled on/off [Switcher] with the switch right-aligned. */
@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
        Spacer(Modifier.weight(1f))
        Switcher(
            checked = checked,
            onCheckStateChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/**
 * Colors for a field whose current text fails validation: the Fluent critical
 * red on the border and bottom line, so invalid input is visible at a glance.
 */
@Composable
private fun invalidTextFieldColors(): TextFieldColorScheme {
    val base = TextFieldDefaults.defaultTextFieldColors()
    val critical = FluentTheme.colors.system.critical
    return base.copy(
        default = base.default.copy(borderBrush = SolidColor(critical), bottomLineFillColor = critical),
        focused = base.focused.copy(borderBrush = SolidColor(critical), bottomLineFillColor = critical),
        hovered = base.hovered.copy(borderBrush = SolidColor(critical), bottomLineFillColor = critical),
        pressed = base.pressed.copy(borderBrush = SolidColor(critical), bottomLineFillColor = critical),
    )
}

/** [TextFieldColorScheme] for a [TextField] that is valid, or shows the invalid indicator. */
@Composable
private fun textFieldColors(isValid: Boolean) =
    if (isValid) {
        TextFieldDefaults.defaultTextFieldColors()
    } else {
        invalidTextFieldColors()
    }

/** A labelled single-line [TextField]. */
@Composable
fun TextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    password: Boolean = false,
    isValid: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            isClearable = false,
            colors = textFieldColors(isValid),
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
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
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
            isClearable = false,
            colors = textFieldColors(text.toIntOrNull() != null),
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
    step: Double = 0.1,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var text by remember(value) { mutableStateOf(roundDouble(value).toString()) }
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
        StepperButton(
            onClick = { onValueChange(roundDouble(value - step).coerceIn(min, max)) },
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
            isClearable = false,
            colors = textFieldColors(text.toDoubleOrNull() != null),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        StepperButton(
            onClick = { onValueChange(roundDouble(value + step).coerceIn(min, max)) },
            enabled = enabled && value < max,
            icon = Icons.Regular.Add,
        )
    }
}

/** Removes binary floating-point noise like 0.9400000000000001 from stepper arithmetic. */
private fun roundDouble(value: Double): Double = Math.round(value * 1_000_000.0) / 1_000_000.0

/** A labelled enum dropdown showing the enum constant names. */
@Composable
fun <E : Enum<E>> EnumDropdown(
    label: String,
    value: E,
    onValueChange: (E) -> Unit,
    description: String? = null,
    icon: ImageVector? = null,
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
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
        Spacer(Modifier.weight(1f))
        ComboBox(
            items = entries.map { it.name },
            selected = selected,
            onSelectionChange = { index, _ -> onValueChange(entries[index]) },
            disabled = !enabled,
            modifier = Modifier.width(160.dp),
        )
    }
}

/** A labelled directory path field with a native folder chooser button. */
@Composable
fun DirectoryField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(
        label = label,
        description = description,
        icon = icon,
        tooltip = tooltip,
        modifier = modifier,
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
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
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val checked by flow.collectAsState()
    ToggleRow(
        label = label,
        checked = checked,
        onCheckedChange = { flow.value = it },
        description = description,
        icon = icon,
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
    description: String? = null,
    icon: ImageVector? = null,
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
        description = description,
        icon = icon,
        tooltip = tooltip,
        enabled = enabled,
        password = password,
        isValid = validate(text),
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
    description: String? = null,
    icon: ImageVector? = null,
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
        description = description,
        icon = icon,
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
    step: Double = 0.1,
    description: String? = null,
    icon: ImageVector? = null,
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
        description = description,
        icon = icon,
        tooltip = tooltip,
        enabled = enabled,
        modifier = modifier,
    )
}

/** [EnumDropdown] bound to a [StateFlow] of E. */
@Composable
fun <E : Enum<E>> StateFlowEnumDropdown(
    flow: MutableStateFlow<E>,
    label: String,
    description: String? = null,
    icon: ImageVector? = null,
    tooltip: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val value by flow.collectAsState()
    EnumDropdown(
        label = label,
        value = value,
        onValueChange = { flow.value = it },
        description = description,
        icon = icon,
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
    description: String? = null,
    icon: ImageVector? = null,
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
        description = description,
        icon = icon,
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
