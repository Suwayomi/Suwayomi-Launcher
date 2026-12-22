package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Clock
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Updater(vm: LauncherViewModel) {
    val interval by vm.globalUpdateInterval.collectAsState()
    val enabled = interval != 0.0
    SettingsCard {
        ToggleRow(
            label = "Global Update",
            checked = enabled,
            onCheckedChange = { checked ->
                vm.globalUpdateInterval.value = if (checked) interval.coerceIn(6.0, 168.0) else 0.0
            },
            icon = Icons.Regular.ArrowSync,
            tooltip = "default: 12.0 ; range: [6.0, +∞] ; 0.0 == disabled ; Time in hours",
        )
        DoubleStepper(
            label = "Global Update Interval",
            value = interval,
            onValueChange = { vm.globalUpdateInterval.value = it },
            min = 6.0,
            max = 168.0,
            step = 0.5,
            icon = Icons.Regular.Clock,
            tooltip = "default: 12.0 ; range: [6.0, +∞] ; 0.0 == disabled ; Time in hours",
            enabled = enabled,
        )
    }
}
