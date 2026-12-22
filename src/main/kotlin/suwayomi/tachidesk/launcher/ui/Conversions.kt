package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import kotlinx.coroutines.flow.update
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.config.ServerConfig.DownloadConversion
import java.net.URI
import kotlin.time.Duration

@Composable
fun Conversions(vm: LauncherViewModel) {
    val conversions by vm.downloadConversions.collectAsState()
    var selected by remember { mutableStateOf<String?>(null) }
    var newKey by remember { mutableStateOf("") }
    LaunchedEffect(conversions.keys) {
        if (selected != null && selected !in conversions) {
            selected = null
        }
    }
    val addEnabled =
        newKey == "default" ||
            (newKey.startsWith("image/") && newKey.substringAfter("image/").isNotBlank())

    SettingsCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Conversions:",
                style = FluentTheme.typography.body,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newKey,
                    onValueChange = { newKey = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    isClearable = false,
                    placeholder = { Text("image/png or default") },
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        vm.downloadConversions.value =
                            conversions + (newKey to DownloadConversion("none"))
                        newKey = ""
                    },
                    disabled = !addEnabled,
                ) {
                    Text("Add")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        selected?.let { key ->
                            vm.downloadConversions.value = conversions - key
                            selected = null
                        }
                    },
                    disabled = selected == null,
                ) {
                    Text("Remove")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    conversions.keys.forEach { key ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { selected = if (selected == key) null else key }
                                    .background(
                                        if (selected == key) {
                                            FluentTheme.colors.background.layer.default
                                        } else {
                                            Color.Transparent
                                        },
                                    ).padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = key,
                                style = FluentTheme.typography.body,
                            )
                        }
                    }
                }
                val key = selected
                val conversion = key?.let { conversions[it] }
                Column(modifier = Modifier.weight(2f).padding(start = 16.dp)) {
                    if (key != null && conversion != null) {
                        ConversionEditor(key, conversion, vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversionEditor(
    key: String,
    conversion: DownloadConversion,
    vm: LauncherViewModel,
) {
    val isMime =
        conversion.target.startsWith("image/") &&
            conversion.target.substringAfter("image/").isNotBlank()
    val isUrl = runCatching { URI(conversion.target).toURL() }.isSuccess

    var targetText by remember(conversion.target) { mutableStateOf(conversion.target) }
    var targetValid by remember { mutableStateOf(true) }
    LaunchedEffect(conversion.target) { targetText = conversion.target }
    TextFieldRow(
        label = "Target",
        value = targetText,
        onValueChange = {
            targetText = it
            val valid =
                it.isNotBlank() &&
                    (
                        (it.startsWith("image/") && it.substringAfter("image/").isNotBlank()) ||
                            runCatching { URI(it).toURL() }.isSuccess
                    )
            targetValid = valid
            if (valid) {
                vm.downloadConversions.update { current ->
                    val existing = current[key] ?: return@update current
                    current + (key to existing.copy(target = it))
                }
            }
        },
        isValid = targetValid,
        tooltip = "The target's URL or the format's MimeType",
    )

    DoubleStepper(
        label = "Compression",
        value = conversion.compressionLevel ?: 0.0,
        onValueChange = { value ->
            vm.downloadConversions.update { current ->
                val existing = current[key] ?: return@update current
                current +
                    (
                        key to
                            existing.copy(
                                compressionLevel =
                                    value.takeIf { it > 0.0 }?.toString()?.toDouble(),
                            )
                    )
            }
        },
        min = 0.0,
        max = 1.0,
        step = 0.01,
        tooltip = "0 to use default - How much the image should be compressed",
        enabled = isMime,
    )

    ConversionDurationRow(
        label = "Call timeout",
        tooltip = "default: 2m ; range: [0s, +∞]",
        value = conversion.callTimeout,
        enabled = isUrl,
        onCommit = { duration ->
            vm.downloadConversions.update { current ->
                val existing = current[key] ?: return@update current
                current + (key to existing.copy(callTimeout = duration))
            }
        },
    )
    ConversionDurationRow(
        label = "Connect timeout",
        tooltip = "default: 30s ; range: [0s, +∞]",
        value = conversion.connectTimeout,
        enabled = isUrl,
        onCommit = { duration ->
            vm.downloadConversions.update { current ->
                val existing = current[key] ?: return@update current
                current + (key to existing.copy(connectTimeout = duration))
            }
        },
    )

    HeadersEditor(key, conversion, isUrl, vm)
}

@Composable
private fun ConversionDurationRow(
    label: String,
    tooltip: String,
    value: Duration?,
    enabled: Boolean,
    onCommit: (Duration?) -> Unit,
) {
    var text by remember(value) { mutableStateOf(value?.toString().orEmpty()) }
    LaunchedEffect(value) { text = value?.toString().orEmpty() }
    TextFieldRow(
        label = label,
        value = text,
        onValueChange = {
            text = it
            val trimmed = it.trim()
            if (trimmed.isBlank()) {
                onCommit(null)
            } else {
                runCatching { Duration.parse(trimmed) }.getOrNull()?.let(onCommit)
            }
        },
        tooltip = tooltip,
        enabled = enabled,
    )
}

@Composable
private fun HeadersEditor(
    key: String,
    conversion: DownloadConversion,
    isUrl: Boolean,
    vm: LauncherViewModel,
) {
    val headers = conversion.headers.orEmpty()
    var name by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var selectedHeader by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Headers",
            style = FluentTheme.typography.body,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isClearable = false,
                enabled = isUrl,
                placeholder = { Text("Name") },
            )
            Spacer(Modifier.width(8.dp))
            TextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isClearable = false,
                enabled = isUrl,
                placeholder = { Text("Value") },
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    vm.downloadConversions.update { current ->
                        val existing = current[key] ?: return@update current
                        current +
                            (
                                key to
                                    existing.copy(
                                        headers = existing.headers.orEmpty() + (name to value),
                                    )
                            )
                    }
                    name = ""
                    value = ""
                },
                disabled = !isUrl || name.isBlank(),
            ) {
                Text("Add")
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    selectedHeader?.let { header ->
                        vm.downloadConversions.update { current ->
                            val existing = current[key] ?: return@update current
                            val remaining = existing.headers.orEmpty().toMutableMap()
                            remaining.remove(header)
                            current + (key to existing.copy(headers = remaining.ifEmpty { null }))
                        }
                        selectedHeader = null
                    }
                },
                disabled = !isUrl || selectedHeader == null,
            ) {
                Text("Remove")
            }
        }
        Spacer(Modifier.height(8.dp))
        headers.forEach { [headerName, headerValue] ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedHeader =
                                if (selectedHeader == headerName) null else headerName
                        }.background(
                            if (selectedHeader == headerName) {
                                FluentTheme.colors.background.layer.default
                            } else {
                                Color.Transparent
                            },
                        ).padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$headerName: $headerValue",
                    style = FluentTheme.typography.body,
                )
            }
        }
    }
}
