package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.component.TooltipBox
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Copy
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.Wrench
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.settings.LauncherSettings
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isWritable

@OptIn(ExperimentalFluentApi::class, ExperimentalFoundationApi::class)
@Composable
fun Launcher(vm: LauncherViewModel) {
    val value by vm.rootDir.collectAsState()
    var text by remember { mutableStateOf(value.orEmpty()) }
    LaunchedEffect(value) { text = value.orEmpty() }
    SettingsCard {
        DirectoryField(
            label = "Root path",
            icon = Icons.Regular.Folder,
            value = text,
            onValueChange = {
                text = it
                if (
                    it.isBlank() ||
                    runCatching { Path(it).createDirectories().isWritable() }.getOrElse { false }
                ) {
                    vm.rootDir.value = it.ifEmpty { null }
                }
            },
            tooltip = "default: \"\"",
        )

        val jvmValue by vm.jvmArgs.collectAsState()
        var jvmText by remember { mutableStateOf(jvmValue) }
        LaunchedEffect(jvmValue) { jvmText = jvmValue }
        SettingRow(
            label = "JVM arguments",
            icon = Icons.Regular.Wrench,
            tooltip = "default: \"${LauncherSettings.DEFAULT_JVM_ARGS}\" ; Extra JVM arguments passed to the server process",
        ) {
            TextField(
                value = jvmText,
                onValueChange = {
                    jvmText = it
                    vm.jvmArgs.value = it
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                maxLines = 1,
                isClearable = false,
                placeholder = { Text(LauncherSettings.DEFAULT_JVM_ARGS, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
            Spacer(Modifier.width(8.dp))
            TooltipBox(tooltip = { Text("Copy the default flags") }) {
                Button(
                    onClick = {
                        Toolkit.getDefaultToolkit().systemClipboard.setContents(
                            StringSelection(LauncherSettings.DEFAULT_JVM_ARGS),
                            null,
                        )
                    },
                    iconOnly = true,
                ) {
                    Icon(Icons.Regular.Copy, contentDescription = "Copy default flags")
                }
            }
            Spacer(Modifier.width(8.dp))
            TooltipBox(tooltip = { Text("Clear the field to fall back to the recommended flags") }) {
                Button(
                    onClick = {
                        jvmText = ""
                        vm.jvmArgs.value = ""
                    },
                    iconOnly = true,
                ) {
                    Icon(Icons.Regular.Delete, contentDescription = "Clear JVM arguments")
                }
            }
        }
    }
}
