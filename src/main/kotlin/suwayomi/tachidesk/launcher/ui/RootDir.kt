package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.settings.LauncherSettings
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isWritable

@Composable
fun RootDir(vm: LauncherViewModel) {
    val value by vm.rootDir.collectAsState()
    var text by remember { mutableStateOf(value.orEmpty()) }
    LaunchedEffect(value) { text = value.orEmpty() }
    DirectoryField(
        label = "Root path",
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
    StateFlowTextFieldRow(
        flow = vm.jvmArgs,
        label = "JVM arguments",
        tooltip = "default: \"${LauncherSettings.DEFAULT_JVM_ARGS}\" ; Extra JVM arguments passed to the server process",
        validate = { true },
    )
}
