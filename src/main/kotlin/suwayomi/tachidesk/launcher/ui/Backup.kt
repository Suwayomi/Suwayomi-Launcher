package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Clock
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.Save
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Backup(vm: LauncherViewModel) {
    SettingsCard {
        StateFlowDirectoryField(
            flow = vm.backupPath,
            label = "Backups path",
            icon = Icons.Regular.Folder,
            tooltip = "default: \"\"",
        )
        StateFlowTextFieldRow(
            flow = vm.backupTime,
            label = "Backup Time",
            description = "Daily backup time (HH:MM)",
            icon = Icons.Regular.Clock,
            tooltip = "default: \"00:00\" ; range: [00:00, 23:59]",
            validate = ::isValidBackupTime,
        )
        StateFlowNumberStepper(
            flow = vm.backupInterval,
            label = "Backup Interval",
            description = "Time in days between backups; 0 disables",
            icon = Icons.Regular.ArrowSync,
            min = 0,
            max = 14,
            tooltip = "default: 1 ; range: [0, +∞]",
        )
        StateFlowNumberStepper(
            flow = vm.backupTTL,
            label = "Backup TTL",
            description = "Backup retention in days; 0 disables",
            icon = Icons.Regular.History,
            min = 0,
            max = 30,
            tooltip = "default: 14 ; range: [0, +∞]",
        )
        StateFlowToggleRow(vm.autoBackupIncludeManga, "Auto-Backup Manga", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(vm.autoBackupIncludeCategories, "Auto-Backup Categories", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(vm.autoBackupIncludeChapters, "Auto-Backup Chapters", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(vm.autoBackupIncludeTracking, "Auto-Backup Tracking", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(vm.autoBackupIncludeHistory, "Auto-Backup History", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(vm.autoBackupIncludeClientData, "Auto-Backup Client Data", icon = Icons.Regular.Save, tooltip = "default: true")
        StateFlowToggleRow(
            vm.autoBackupIncludeServerSettings,
            "Auto-Backup Server Settings",
            icon = Icons.Regular.Save,
            tooltip = "default: true",
        )
        StateFlowToggleRow(
            vm.autoBackupIncludeUserSettings,
            "Auto-Backup User Settings",
            icon = Icons.Regular.Save,
            tooltip = "default: true",
        )
    }
}

private fun isValidBackupTime(text: String): Boolean {
    if (text.count { it == ':' } != 1) return false
    val hours = text.substringBefore(':')
    val minutes = text.substringAfter(':')
    return hours.isNotEmpty() && hours.all(Char::isDigit) && hours.toInt() in 0..23 &&
        minutes.isNotEmpty() && minutes.all(Char::isDigit) && minutes.toInt() in 0..59
}
