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
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.settings.LauncherSettings.DatabaseType

@Composable
fun Database(vm: LauncherViewModel) {
    val databaseType by vm.databaseType.collectAsState()
    val notH2 = databaseType != DatabaseType.H2
    val hikari by vm.useHikariConnectionPool.collectAsState()
    StateFlowEnumDropdown(
        flow = vm.databaseType,
        label = "Database Type",
        tooltip = "default: BINARY",
    )
    StateFlowTextFieldRow(
        flow = vm.databaseUrl,
        label = "Database URL",
        tooltip = "default: \"postgresql://localhost:5432/suwayomi\"",
        enabled = notH2,
    )
    StateFlowTextFieldRow(
        flow = vm.databaseUsername,
        label = "Username",
        tooltip = "default: \"\"",
        enabled = notH2,
    )
    StateFlowTextFieldRow(
        flow = vm.databasePassword,
        label = "Password",
        tooltip = "default: \"\"",
        enabled = notH2,
        password = true,
    )
    StateFlowTextFieldRow(
        flow = vm.databaseSchema,
        label = "Database Schema",
        tooltip = "default: \"suwayomi\" ; The name of the database schema that is going to be used",
        enabled = notH2,
    )
    StateFlowToggleRow(
        flow = vm.useHikariConnectionPool,
        label = "Use Hikari Connection Pool",
        tooltip = "default: true ; Use Hikari Connection Pool to connect to the database.",
    )
    StateFlowNumberStepper(
        flow = vm.hikariMaxPoolSize,
        label = "Hikari Max Pool Size",
        min = 0,
        max = 9999,
        tooltip =
            "default: 6 ; range: [1, +∞] ; The maximum number of actual connections to the database ; " +
                "See https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing",
        enabled = hikari,
    )
}
