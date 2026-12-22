package suwayomi.tachidesk.launcher.ui

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import suwayomi.tachidesk.launcher.LauncherViewModel

@Composable
fun Extension(vm: LauncherViewModel) {
    val stores by vm.extensionStores.collectAsState()
    var selected by remember { mutableStateOf<String?>(null) }
    var newStore by remember { mutableStateOf("") }
    val addEnabled =
        newStore.startsWith("http") &&
            (newStore.endsWith("json") || newStore.endsWith("pb") || newStore.endsWith("pb.gz"))

    SettingsCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Extension stores",
                style = FluentTheme.typography.body,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newStore,
                    onValueChange = { newStore = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    isClearable = false,
                    placeholder = {
                        Text("https://github.com/MY_ACCOUNT/MY_EXTENSION_STORE", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        vm.extensionStores.value = (stores + newStore).distinct()
                        newStore = ""
                    },
                    disabled = !addEnabled,
                ) {
                    Text("Add")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        selected?.let {
                            vm.extensionStores.value = (stores - it).distinct()
                            selected = null
                        }
                    },
                    disabled = selected == null,
                ) {
                    Text("Remove")
                }
            }
            Spacer(Modifier.height(8.dp))
            stores.forEach { store ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { selected = if (selected == store) null else store }
                            .background(
                                if (selected == store) {
                                    FluentTheme.colors.background.layer.default
                                } else {
                                    Color.Transparent
                                },
                            ).padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = store,
                        style = FluentTheme.typography.body,
                    )
                }
            }
        }
    }
}
