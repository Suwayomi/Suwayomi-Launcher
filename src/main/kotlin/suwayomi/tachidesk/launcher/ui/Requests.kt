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
import io.github.composefluent.icons.regular.ReOrder
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Requests(vm: LauncherViewModel) {
    SettingsCard {
        StateFlowNumberStepper(
            flow = vm.maxSourcesInParallel,
            label = "Max Parallel Source Requests",
            description = "How many different sources can do requests in parallel",
            icon = Icons.Regular.ReOrder,
            min = 6,
            max = 20,
            tooltip =
                "default: 6 ; range: [1, 20] ; How many different sources can do requests " +
                    "(library update, downloads) in parallel. Library update/downloads are " +
                    "grouped by source and all manga of a source are updated/downloaded synchronously",
        )
    }
}
