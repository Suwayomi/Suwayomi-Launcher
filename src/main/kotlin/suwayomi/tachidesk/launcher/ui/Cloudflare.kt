package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import suwayomi.tachidesk.launcher.LauncherViewModel
import java.net.URI

@Composable
fun Cloudflare(vm: LauncherViewModel) {
    StateFlowToggleRow(
        flow = vm.flareSolverrEnabled,
        label = "Use FlareSolverr",
        tooltip = "default: false ; Use FlareSolverr instance to bypass Cloudflare.",
    )
    StateFlowTextFieldRow(
        flow = vm.flareSolverrUrl,
        label = "FlareSolverr URL",
        tooltip = "default: \"http://localhost:8191\"",
        validate = { runCatching { URI(it).toURL() }.isSuccess },
    )
    StateFlowNumberStepper(
        flow = vm.flareSolverrTimeout,
        label = "FlareSolverr timeout",
        min = 10,
        max = Int.MAX_VALUE,
        tooltip = "default: 60 ; range: [0, +∞] ; Time in seconds for FlareSolverr to run, will fail if it goes over",
    )
    StateFlowTextFieldRow(
        flow = vm.flareSolverrSessionName,
        label = "FlareSolverr Session",
        tooltip = "default: \"suwayomi\" ; FlareSolver session name",
    )
    StateFlowNumberStepper(
        flow = vm.flareSolverrSessionTtl,
        label = "FlareSolverr Session TTL",
        min = 2,
        max = Int.MAX_VALUE,
        tooltip = "default: 15 ; range: [0, +∞] ; Time in minutes for FlareSolverr session time to live",
    )
    StateFlowToggleRow(
        flow = vm.flareSolverrAsResponseFallback,
        label = "FlareSolverr as fallback",
        tooltip = "default: false ; Use FlareSolverr response as fallback.",
    )
}
