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
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.Image
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Downloader(vm: LauncherViewModel) {
    SettingsCard {
        StateFlowToggleRow(
            flow = vm.downloadAsCbz,
            label = "Download as CBZ",
            description = "Download chapters as CBZ files.",
            icon = Icons.Regular.Image,
            tooltip = "default: false ; Download chapters as CBZ files.",
        )
        StateFlowDirectoryField(
            flow = vm.downloadsPath,
            label = "Downloads path",
            icon = Icons.Regular.Folder,
            tooltip = "default: \"\"",
        )
    }
}
