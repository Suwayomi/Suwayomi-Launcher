package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Clock
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.Key
import io.github.composefluent.icons.regular.Options
import io.github.composefluent.icons.regular.Person
import io.github.composefluent.icons.regular.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import suwayomi.tachidesk.launcher.LauncherViewModel
import suwayomi.tachidesk.launcher.settings.LauncherSettings.AuthMode
import kotlin.time.Duration

@Composable
fun Auth(vm: LauncherViewModel) {
    val authMode by vm.authMode.collectAsState()
    val basicEnabled = authMode != AuthMode.NONE
    val uiLoginEnabled = authMode == AuthMode.UI_LOGIN
    SettingsCard {
        StateFlowEnumDropdown(
            flow = vm.authMode,
            label = "Auth mode",
            icon = Icons.Regular.Options,
            tooltip = "default: NONE",
        )
        StateFlowTextFieldRow(
            flow = vm.authUsername,
            label = "Username",
            icon = Icons.Regular.Person,
            tooltip = "default: \"\"",
            enabled = basicEnabled,
        )
        StateFlowTextFieldRow(
            flow = vm.authPassword,
            label = "Password",
            icon = Icons.Regular.Key,
            tooltip = "default: \"\"",
            enabled = basicEnabled,
            password = true,
        )
        StateFlowTextFieldRow(
            flow = vm.jwtAudience,
            label = "JWT Audience",
            icon = Icons.Regular.Tag,
            tooltip = "default: \"suwayomi-server-api\"",
            enabled = uiLoginEnabled,
        )
        DurationField(
            flow = vm.jwtTokenExpiry,
            label = "JWT Token Expiry",
            icon = Icons.Regular.Clock,
            tooltip = "default: 5m ; range: [0s, +∞]",
            enabled = uiLoginEnabled,
        )
        DurationField(
            flow = vm.jwtRefreshExpiry,
            label = "JWT Refresh Expiry",
            icon = Icons.Regular.History,
            tooltip = "default: 60d ; range: [0s, +∞]",
            enabled = uiLoginEnabled,
        )
    }
}

/** A text field whose value is a [Duration]; committed only when parseable. */
@Composable
private fun DurationField(
    flow: MutableStateFlow<Duration>,
    label: String,
    icon: ImageVector,
    tooltip: String,
    enabled: Boolean,
) {
    val value by flow.collectAsState()
    var text by remember { mutableStateOf(value.toString()) }
    LaunchedEffect(value) { text = value.toString() }
    TextFieldRow(
        label = label,
        value = text,
        onValueChange = {
            text = it
            it
                .trim()
                .takeIf(String::isNotBlank)
                ?.let { trimmed -> runCatching { Duration.parse(trimmed) }.getOrNull() }
                ?.let { parsed -> flow.value = parsed }
        },
        icon = icon,
        tooltip = tooltip,
        enabled = enabled,
    )
}
