package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Backup(vm: LauncherViewModel) {
    StateFlowDirectoryField(
        flow = vm.backupPath,
        label = "Backups path",
        tooltip = "default: \"\"",
    )
    StateFlowTextFieldRow(
        flow = vm.backupTime,
        label = "Backup Time",
        tooltip = "default: \"00:00\" ; Daily backup time (HH:MM) ; range: [00:00, 23:59]",
        validate = ::isValidBackupTime,
    )
    StateFlowNumberStepper(
        flow = vm.backupInterval,
        label = "Backup Interval",
        min = 0,
        max = 14,
        tooltip = "default: 1 ; range: [0, +∞] ; 0 == disabled ; Time in days",
    )
    StateFlowNumberStepper(
        flow = vm.backupTTL,
        label = "Backup TTL",
        min = 0,
        max = 30,
        tooltip = "default: 14 ; range: [0, +∞] ; 0 == disabled ; Backup retention in days",
    )
    StateFlowToggleRow(vm.autoBackupIncludeManga, "Auto-Backup Manga", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeCategories, "Auto-Backup Categories", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeChapters, "Auto-Backup Chapters", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeTracking, "Auto-Backup Tracking", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeHistory, "Auto-Backup History", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeClientData, "Auto-Backup Client Data", "default: true")
    StateFlowToggleRow(vm.autoBackupIncludeServerSettings, "Auto-Backup Server Settings", "default: true")
}

private fun isValidBackupTime(text: String): Boolean {
    if (text.count { it == ':' } != 1) return false
    val hours = text.substringBefore(':')
    val minutes = text.substringAfter(':')
    return hours.isNotEmpty() && hours.all(Char::isDigit) && hours.toInt() in 0..23 &&
        minutes.isNotEmpty() && minutes.all(Char::isDigit) && minutes.toInt() in 0..59
}
