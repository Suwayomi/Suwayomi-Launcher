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
import io.github.composefluent.icons.regular.ArrowForward
import io.github.composefluent.icons.regular.Clock
import io.github.composefluent.icons.regular.Cloud
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.Link
import io.github.composefluent.icons.regular.Tag
import suwayomi.tachidesk.launcher.LauncherViewModel
import java.net.URI

@Composable
fun Cloudflare(vm: LauncherViewModel) {
    SettingsCard {
        StateFlowToggleRow(
            flow = vm.flareSolverrEnabled,
            label = "Use FlareSolverr",
            description = "Use FlareSolverr instance to bypass Cloudflare.",
            icon = Icons.Regular.Cloud,
            tooltip = "default: false ; Use FlareSolverr instance to bypass Cloudflare.",
        )
        StateFlowTextFieldRow(
            flow = vm.flareSolverrUrl,
            label = "FlareSolverr URL",
            icon = Icons.Regular.Link,
            tooltip = "default: \"http://localhost:8191\"",
            validate = { runCatching { URI(it).toURL() }.isSuccess },
        )
        StateFlowNumberStepper(
            flow = vm.flareSolverrTimeout,
            label = "FlareSolverr timeout",
            description = "Time in seconds for FlareSolverr to run",
            icon = Icons.Regular.Clock,
            min = 10,
            max = Int.MAX_VALUE,
            tooltip = "default: 60 ; range: [0, +∞] ; Time in seconds for FlareSolverr to run, will fail if it goes over",
        )
        StateFlowTextFieldRow(
            flow = vm.flareSolverrSessionName,
            label = "FlareSolverr Session",
            description = "FlareSolver session name",
            icon = Icons.Regular.Tag,
            tooltip = "default: \"suwayomi\" ; FlareSolver session name",
        )
        StateFlowNumberStepper(
            flow = vm.flareSolverrSessionTtl,
            label = "FlareSolverr Session TTL",
            description = "Time in minutes for FlareSolverr session time to live",
            icon = Icons.Regular.History,
            min = 2,
            max = Int.MAX_VALUE,
            tooltip = "default: 15 ; range: [0, +∞] ; Time in minutes for FlareSolverr session time to live",
        )
        StateFlowToggleRow(
            flow = vm.flareSolverrAsResponseFallback,
            label = "FlareSolverr as fallback",
            description = "Use FlareSolverr response as fallback.",
            icon = Icons.Regular.ArrowForward,
            tooltip = "default: false ; Use FlareSolverr response as fallback.",
        )
    }
}
