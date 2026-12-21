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
import io.github.composefluent.icons.regular.Document
import io.github.composefluent.icons.regular.Key
import io.github.composefluent.icons.regular.Link
import io.github.composefluent.icons.regular.Options
import io.github.composefluent.icons.regular.Person
import io.github.composefluent.icons.regular.ReOrder
import io.github.composefluent.icons.regular.Tag
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.settings.LauncherSettings.DatabaseType

@Composable
fun Database(vm: LauncherViewModel) {
    val databaseType by vm.databaseType.collectAsState()
    val notH2 = databaseType != DatabaseType.H2
    val hikari by vm.useHikariConnectionPool.collectAsState()
    SettingsCard {
        StateFlowEnumDropdown(
            flow = vm.databaseType,
            label = "Database Type",
            icon = Icons.Regular.Document,
            tooltip = "default: BINARY",
        )
        StateFlowTextFieldRow(
            flow = vm.databaseUrl,
            label = "Database URL",
            icon = Icons.Regular.Link,
            tooltip = "default: \"postgresql://localhost:5432/suwayomi\"",
            enabled = notH2,
        )
        StateFlowTextFieldRow(
            flow = vm.databaseUsername,
            label = "Username",
            icon = Icons.Regular.Person,
            tooltip = "default: \"\"",
            enabled = notH2,
        )
        StateFlowTextFieldRow(
            flow = vm.databasePassword,
            label = "Password",
            icon = Icons.Regular.Key,
            tooltip = "default: \"\"",
            enabled = notH2,
            password = true,
        )
        StateFlowTextFieldRow(
            flow = vm.databaseSchema,
            label = "Database Schema",
            description = "The name of the database schema that is going to be used",
            icon = Icons.Regular.Tag,
            tooltip = "default: \"suwayomi\" ; The name of the database schema that is going to be used",
            enabled = notH2,
        )
        StateFlowToggleRow(
            flow = vm.useHikariConnectionPool,
            label = "Use Hikari Connection Pool",
            description = "Use Hikari Connection Pool to connect to the database.",
            icon = Icons.Regular.Options,
            tooltip = "default: true ; Use Hikari Connection Pool to connect to the database.",
        )
        StateFlowNumberStepper(
            flow = vm.hikariMaxPoolSize,
            label = "Hikari Max Pool Size",
            description = "The maximum number of actual connections to the database",
            icon = Icons.Regular.ReOrder,
            min = 0,
            max = 9999,
            tooltip =
                "default: 6 ; range: [1, +∞] ; The maximum number of actual connections to the database ; " +
                    "See https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing",
            enabled = hikari,
        )
    }
}
