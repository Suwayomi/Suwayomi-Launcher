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
import androidx.compose.runtime.remember
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun WebUI(vm: LauncherViewModel) {
    val webUIEnabled by vm.webUIEnabled.collectAsState()
    val interval by vm.webUIUpdateCheckInterval.collectAsState()
    val updatesEnabled = interval != 0.0
    val subpathRegex = remember { "^(/[a-zA-Z0-9._-]+)*$".toRegex() }

    StateFlowToggleRow(
        flow = vm.webUIEnabled,
        label = "WebUI",
        tooltip = "default: true",
    )
    StateFlowEnumDropdown(
        flow = vm.webUIFlavor,
        label = "WebUI Flavor",
        tooltip = "default: WEBUI",
        enabled = webUIEnabled,
    )
    StateFlowToggleRow(
        flow = vm.initialOpenInBrowserEnabled,
        label = "Open in browser",
        tooltip = "default: true ; Open client on startup",
        enabled = webUIEnabled,
    )
    StateFlowEnumDropdown(
        flow = vm.webUIInterface,
        label = "WebUI Interface",
        tooltip = "default: BROWSER",
        enabled = webUIEnabled,
    )
    StateFlowDirectoryField(
        flow = vm.electronPath,
        label = "Electron path",
        tooltip = "default: \"\"",
        enabled = webUIEnabled,
    )
    StateFlowEnumDropdown(
        flow = vm.webUIChannel,
        label = "WebUI Channel",
        tooltip =
            "default: STABLE ; \"BUNDLED\" (the version bundled with the server release), " +
                "\"STABLE\" or \"PREVIEW\" - the WebUI version that should be used",
        enabled = webUIEnabled,
    )
    ToggleRow(
        label = "WebUI Updates",
        checked = updatesEnabled,
        onCheckedChange = { checked ->
            vm.webUIUpdateCheckInterval.value = if (checked) interval.coerceIn(1.0, 23.0) else 0.0
        },
        tooltip = "default: 23.0 ; range: [0.0, 23.0] ; 0.0 == disabled ; Time in hours",
    )
    DoubleStepper(
        label = "WebUI Update Interval",
        value = interval,
        onValueChange = { vm.webUIUpdateCheckInterval.value = it },
        min = 1.0,
        max = 23.0,
        step = 0.5,
        tooltip = "default: 23.0 ; range: [0.0, 23.0] ; 0.0 == disabled ; Time in hours",
        enabled = updatesEnabled,
    )
    StateFlowTextFieldRow(
        flow = vm.webUISubpath,
        label = "WebUI SubPath",
        tooltip =
            "default: \"\" ; Serve WebUI under a subpath (e.g., /manga). Leave empty for root path. " +
                "Must start with / if specified.",
        validate = { subpathRegex.matches(it) },
    )
}
