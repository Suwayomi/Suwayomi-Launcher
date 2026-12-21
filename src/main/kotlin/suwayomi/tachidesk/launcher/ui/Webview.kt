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
import io.github.composefluent.icons.regular.Open
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Webview(vm: LauncherViewModel) {
    SettingsCard {
        StateFlowToggleRow(
            flow = vm.kcefEnabled,
            label = "KCEF Enabled",
            description = "Enable the WebView via CEF (Chromium)",
            icon = Icons.Regular.Open,
            tooltip = "default: true ; Enable the WebView via CEF (Chromium)",
        )
    }
}
