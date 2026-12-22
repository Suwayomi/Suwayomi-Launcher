package suwayomi.tachidesk.launcher

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import dev.nucleusframework.application.nucleusApplication
import dev.nucleusframework.window.fluent.FluentDecoratedWindow
import dev.nucleusframework.window.fluent.FluentTitleBar
import dev.nucleusframework.window.styling.LocalTitleBarStyle
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme
import io.github.composefluent.FluentThemeConfiguration
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.ContentDialog
import io.github.composefluent.component.ContentDialogButton
import io.github.composefluent.component.ContentDialogHostState
import io.github.composefluent.component.Icon
import io.github.composefluent.component.MenuItem
import io.github.composefluent.component.NavigationView
import io.github.composefluent.component.Text
import io.github.composefluent.darkColors
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowDownload
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Cloud
import io.github.composefluent.icons.regular.Document
import io.github.composefluent.icons.regular.Eye
import io.github.composefluent.icons.regular.Flash
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.Home
import io.github.composefluent.icons.regular.Key
import io.github.composefluent.icons.regular.Link
import io.github.composefluent.icons.regular.Navigation
import io.github.composefluent.icons.regular.Open
import io.github.composefluent.icons.regular.ReOrder
import io.github.composefluent.icons.regular.Save
import io.github.composefluent.icons.regular.Send
import io.github.composefluent.icons.regular.Wrench
import io.github.composefluent.lightColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import suwayomi.tachidesk.launcher.settings.LauncherSettings
import suwayomi.tachidesk.launcher.ui.Auth
import suwayomi.tachidesk.launcher.ui.Backup
import suwayomi.tachidesk.launcher.ui.Cloudflare
import suwayomi.tachidesk.launcher.ui.Conversions
import suwayomi.tachidesk.launcher.ui.Database
import suwayomi.tachidesk.launcher.ui.Downloader
import suwayomi.tachidesk.launcher.ui.Extension
import suwayomi.tachidesk.launcher.ui.Launcher
import suwayomi.tachidesk.launcher.ui.LocalSource
import suwayomi.tachidesk.launcher.ui.Misc
import suwayomi.tachidesk.launcher.ui.Requests
import suwayomi.tachidesk.launcher.ui.ServerIpAndPortBindings
import suwayomi.tachidesk.launcher.ui.Socks5
import suwayomi.tachidesk.launcher.ui.Updater
import suwayomi.tachidesk.launcher.ui.WebUI
import suwayomi.tachidesk.launcher.ui.Webview
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalFluentApi::class)
fun main(args: Array<String>) {
    val vm = LauncherViewModel()

    // Headless launch path (unchanged): start the server and block forever.
    if (args.contains("--launch")) {
        vm.launch(forceElectron = args.contains("--electron"))
        runBlocking { delay(Long.MAX_VALUE.milliseconds) }
        return
    }

    // Uncaught-exception state, observed by the UI to show a dialog (replaces
    // the old blocking JOptionPane that used to live here).
    val uncaughtException = MutableStateFlow<Throwable?>(null)
    Thread.setDefaultUncaughtExceptionHandler { _, e ->
        e.printStackTrace()
        uncaughtException.value = e
    }

    val settings = LauncherSettings()

    nucleusApplication {
        // FluentThemeConfiguration only provides the theme locals; the full
        // FluentTheme (with its layout nodes) is re-provided inside the window
        // by FluentDecoratedWindow, which also picks up these colors for the
        // native chrome.
        FluentThemeConfiguration(
            colors = if (isSystemInDarkTheme()) darkColors() else lightColors(),
            contentDialogHostState = remember { ContentDialogHostState() },
        ) {
            val savedBounds = parseWindowBounds(settings.windowBounds().get())
            val windowState =
                rememberWindowState(
                    position =
                        savedBounds?.let { WindowPosition.Absolute(it.x.dp, it.y.dp) }
                            ?: WindowPosition.PlatformDefault,
                    size =
                        savedBounds?.let { DpSize(it.width.dp, it.height.dp) }
                            ?: DpSize(900.dp, 640.dp),
                )
            FluentDecoratedWindow(
                onCloseRequest = { exitProcess(0) },
                state = windowState,
                title = "Suwayomi-Server Launcher",
            ) {
                // tao keeps WindowState.position/size in sync with user moves
                // and resizes, so persisting the flow saves the last bounds.
                LaunchedEffect(windowState) {
                    snapshotFlow { windowState.position to windowState.size }
                        .collect { (position, size) ->
                            val absolute = position as? WindowPosition.Absolute
                            if (absolute != null && size != DpSize.Unspecified) {
                                settings.windowBounds().set(
                                    "${absolute.x.value.toInt()},${absolute.y.value.toInt()}," +
                                        "${size.width.value.toInt()},${size.height.value.toInt()}",
                                )
                            }
                        }
                }
                FluentTitleBar {
                    Text("Suwayomi-Server Launcher")
                }
                LauncherContent(vm, uncaughtException)
            }
        }
    }
}

private data class WindowBounds(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
)

private fun parseWindowBounds(raw: String?): WindowBounds? {
    val parts = raw?.split(",")?.map { it.trim().toIntOrNull() } ?: return null
    if (parts.size != 4 || parts.any { it == null }) return null
    return WindowBounds(parts[0]!!, parts[1]!!, parts[2]!!, parts[3]!!)
}

/**
 * The launcher body: a vertical navigation list of settings tabs, the selected
 * tab's migrated composable, and the Launch/Electron action buttons. Also
 * hosts the port-in-use and uncaught-exception dialogs.
 */
@Composable
private fun LauncherContent(
    vm: LauncherViewModel,
    uncaughtException: StateFlow<Throwable?>,
) {
    val portInUse by vm.portInUse.collectAsState()
    val exception by uncaughtException.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs =
        remember {
            listOf(
                "Extension" to Icons.Regular.Flash,
                "Server Bindings" to Icons.Regular.Link,
                "SOCKS Proxy" to Icons.Regular.Navigation,
                "Authentication" to Icons.Regular.Key,
                "WebUI" to Icons.Regular.Eye,
                "Updater" to Icons.Regular.ArrowSync,
                "Downloader" to Icons.Regular.ArrowDownload,
                "Conversions" to Icons.Regular.ReOrder,
                "Misc" to Icons.Regular.Wrench,
                "Backup" to Icons.Regular.Save,
                "Local Source" to Icons.Regular.Folder,
                "Requests" to Icons.Regular.Send,
                "Cloudflare" to Icons.Regular.Cloud,
                "Database" to Icons.Regular.Document,
                "Webview" to Icons.Regular.Open,
                "Launcher" to Icons.Regular.Home,
            )
        }

    // The Fluent title bar is an overlay; inset the content so the page header
    // and nav header clear it.
    val titleBarHeight = LocalTitleBarStyle.current.metrics.height
    Box(modifier = Modifier.fillMaxSize().padding(top = titleBarHeight)) {
        NavigationView(
            modifier = Modifier.fillMaxSize(),
            menuItems = {
                items(tabs.size) { index ->
                    val [label, icon] = tabs[index]
                    MenuItem(
                        selected = index == selectedTab,
                        onClick = { selectedTab = index },
                        text = { Text(label) },
                        icon = { Icon(imageVector = icon, contentDescription = null) },
                    )
                }
            },
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Text(
                    text = tabs[selectedTab].first,
                    style = FluentTheme.typography.title,
                )

                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                ) {
                    when (selectedTab) {
                        0 -> Extension(vm)
                        1 -> ServerIpAndPortBindings(vm)
                        2 -> Socks5(vm)
                        3 -> Auth(vm)
                        4 -> WebUI(vm)
                        5 -> Updater(vm)
                        6 -> Downloader(vm)
                        7 -> Conversions(vm)
                        8 -> Misc(vm)
                        9 -> Backup(vm)
                        10 -> LocalSource(vm)
                        11 -> Requests(vm)
                        12 -> Cloudflare(vm)
                        13 -> Database(vm)
                        14 -> Webview(vm)
                        else -> Launcher(vm)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AccentButton(
                        onClick = { vm.launch() },
                    ) {
                        Text("Launch")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { vm.launch(forceElectron = true) },
                    ) {
                        Text("Electron")
                    }
                }
            }
        }
    }

    // Port-in-use dialog (replaces the old JOptionPane in LauncherViewModel.launch()).
    ContentDialog(
        title = "Server found",
        visible = portInUse,
        content = {
            Text(
                "The server is already running in the background. " +
                    "If you try to start it again, any changes you made won't be saved. " +
                    "Please close the current server before you click Continue. " +
                    "Or, you can continue without saving your changes.",
            )
        },
        primaryButtonText = "Continue",
        secondaryButtonText = "Cancel",
        onButtonClick = {
            when (it) {
                ContentDialogButton.Primary -> vm.confirmLaunch()
                else -> vm.portInUse.value = false
            }
        },
    )

    // Uncaught-exception dialog (replaces the old JOptionPane in main()).
    exception?.let { e ->
        ContentDialog(
            title = "Uncaught exception",
            visible = true,
            content = { Text(e.message ?: "Unknown error") },
            primaryButtonText = "Copy",
            secondaryButtonText = "Reset",
            closeButtonText = "Close",
            onButtonClick = {
                when (it) {
                    ContentDialogButton.Primary -> copyToClipboard(e)
                    ContentDialogButton.Secondary -> LauncherViewModel.reset()
                    ContentDialogButton.Close -> Unit
                }
                exitProcess(100)
            },
        )
    }
}

private fun copyToClipboard(e: Throwable) {
    val error = StringSelection(e.message + ":\n" + e.stackTraceToString())
    Toolkit.getDefaultToolkit().systemClipboard.setContents(error, error)
}
