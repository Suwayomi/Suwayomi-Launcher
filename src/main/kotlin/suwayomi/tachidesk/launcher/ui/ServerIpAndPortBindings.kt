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

@Composable
fun ServerIpAndPortBindings(vm: LauncherViewModel) {
    StateFlowTextFieldRow(
        flow = vm.ip,
        label = "IP",
        tooltip = "default: \"0.0.0.0\" ; Where to expose the server",
        validate = {
            it.count { c -> c == '.' } == 3 &&
                it.split('.').all { part ->
                    part.toIntOrNull()?.let { octet -> octet in 0..255 } == true
                }
        },
    )
    StateFlowNumberStepper(
        flow = vm.port,
        label = "Port",
        min = 1,
        max = 65535,
        tooltip = "default: 4567 ; range: [1, 65535]",
    )
}
