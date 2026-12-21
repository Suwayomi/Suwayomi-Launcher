package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Misc(vm: LauncherViewModel) {
    StateFlowToggleRow(
        flow = vm.debug,
        label = "Debug logging",
        tooltip = "default: false ; Use this to enable extra logging to the console window to help debug issues.",
    )
    StateFlowToggleRow(
        flow = vm.systemTray,
        label = "System Tray",
        tooltip = "default: true ; Use this to toggle Suwayomi showing in the system tray.",
    )
    StateFlowNumberStepper(
        flow = vm.maxLogFiles,
        label = "Max log files",
        min = 0,
        max = Int.MAX_VALUE,
        tooltip = "default: 31 ; range: [0, +∞] ; The max number of days to keep files before they get deleted",
    )
    val sizeRegex = remember { "([0-9]+)\\s*(|kb|mb|gb)s?".toRegex(RegexOption.IGNORE_CASE) }
    val validSize: (String) -> Boolean = { sizeRegex.matches(it.trim()) && it.isNotBlank() }
    StateFlowTextFieldRow(
        flow = vm.maxLogFileSize,
        label = "Max Log File Size",
        tooltip = "default: \"10mb\" ; Maximum log file size - values: 1 (bytes), 1KB (kilobytes), 1MB (megabytes), 1GB (gigabytes)",
        validate = validSize,
    )
    StateFlowTextFieldRow(
        flow = vm.maxLogFolderSize,
        label = "Max Log Folder Size",
        tooltip = "default: \"100mb\" ; Maximum log folder size - values: 1 (bytes), 1KB (kilobytes), 1MB (megabytes), 1GB (gigabytes)",
        validate = validSize,
    )
}
