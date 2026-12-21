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

@Composable
fun Socks5(vm: LauncherViewModel) {
    val proxyEnabled by vm.socksProxyEnabled.collectAsState()
    StateFlowToggleRow(
        flow = vm.socksProxyEnabled,
        label = "Socks Proxy",
        tooltip = "default: false",
    )
    StateFlowNumberStepper(
        flow = vm.socksProxyVersion,
        label = "Socks Version",
        min = 4,
        max = 5,
        tooltip = "default: 5 ; range: [4, 5]",
        enabled = proxyEnabled,
    )
    StateFlowTextFieldRow(
        flow = vm.socksProxyHost,
        label = "Socks Host",
        tooltip = "default: \"\"",
        enabled = proxyEnabled,
    )
    StateFlowTextFieldRow(
        flow = vm.socksProxyPort,
        label = "Socks Port",
        tooltip = "default: \"\" ; 0 == empty",
        enabled = proxyEnabled,
        validate = { it.toIntOrNull() != null },
    )
    StateFlowTextFieldRow(
        flow = vm.socksProxyUsername,
        label = "Username",
        tooltip = "default: \"\"",
        enabled = proxyEnabled,
    )
    StateFlowTextFieldRow(
        flow = vm.socksProxyPassword,
        label = "Password",
        tooltip = "default: \"\"",
        enabled = proxyEnabled,
        password = true,
    )
}
