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
import io.github.composefluent.icons.regular.ArrowForward
import io.github.composefluent.icons.regular.Key
import io.github.composefluent.icons.regular.Link
import io.github.composefluent.icons.regular.Navigation
import io.github.composefluent.icons.regular.Person
import io.github.composefluent.icons.regular.Settings
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Socks5(vm: LauncherViewModel) {
    val proxyEnabled by vm.socksProxyEnabled.collectAsState()
    SettingsCard {
        StateFlowToggleRow(
            flow = vm.socksProxyEnabled,
            label = "Socks Proxy",
            icon = Icons.Regular.Navigation,
            tooltip = "default: false",
        )
        StateFlowNumberStepper(
            flow = vm.socksProxyVersion,
            label = "Socks Version",
            icon = Icons.Regular.Settings,
            min = 4,
            max = 5,
            tooltip = "default: 5 ; range: [4, 5]",
            enabled = proxyEnabled,
        )
        StateFlowTextFieldRow(
            flow = vm.socksProxyHost,
            label = "Socks Host",
            icon = Icons.Regular.Link,
            tooltip = "default: \"\"",
            enabled = proxyEnabled,
        )
        StateFlowTextFieldRow(
            flow = vm.socksProxyPort,
            label = "Socks Port",
            icon = Icons.Regular.ArrowForward,
            tooltip = "default: \"\" ; 0 == empty",
            enabled = proxyEnabled,
            validate = { it.toIntOrNull() != null },
        )
        StateFlowTextFieldRow(
            flow = vm.socksProxyUsername,
            label = "Username",
            icon = Icons.Regular.Person,
            tooltip = "default: \"\"",
            enabled = proxyEnabled,
        )
        StateFlowTextFieldRow(
            flow = vm.socksProxyPassword,
            label = "Password",
            icon = Icons.Regular.Key,
            tooltip = "default: \"\"",
            enabled = proxyEnabled,
            password = true,
        )
    }
}
