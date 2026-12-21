package suwayomi.tachidesk.launcher

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import ca.gosyer.appdirs.AppDirs
import io.github.config4k.registerCustomType
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import suwayomi.tachidesk.launcher.config.ConfigManager
import suwayomi.tachidesk.launcher.config.DownloadConversionType
import suwayomi.tachidesk.launcher.config.DurationType
import suwayomi.tachidesk.launcher.config.MutableStateFlowType
import suwayomi.tachidesk.launcher.config.ServerConfig
import suwayomi.tachidesk.launcher.settings.LauncherPreference
import suwayomi.tachidesk.launcher.settings.LauncherSettings
import suwayomi.tachidesk.launcher.settings.LauncherSettings.DatabaseType
import suwayomi.tachidesk.launcher.util.checkIfPortInUse
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.notExists
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

class LauncherViewModel {
    private val scope = MainScope()

    init {
        require(tachideskServer.exists()) {
            "Could not find Suwayomi-Server.jar at '${tachideskServer.absolutePathString()}'"
        }
        registerCustomType(MutableStateFlowType())
        registerCustomType(DurationType())
        registerCustomType(DownloadConversionType())
    }

    private val settings = LauncherSettings()
    val rootDir = settings.rootDir().asStateFlow(scope)
    val jvmArgs = settings.jvmArgs().asStateFlow(scope)
    private val config =
        rootDir
            .drop(1)
            .map(::getServerConfig)
            .stateIn(scope, SharingStarted.Eagerly, getServerConfig(settings.rootDir().get()))

    // Server ip and port bindings
    val ip = config.asStateFlow { it.ip }
    val port = config.asStateFlow { it.port }

    // Socks5 proxy
    val socksProxyEnabled = config.asStateFlow { it.socksProxyEnabled }
    val socksProxyVersion = config.asStateFlow { it.socksProxyVersion }
    val socksProxyHost = config.asStateFlow { it.socksProxyHost }
    val socksProxyPort = config.asStateFlow { it.socksProxyPort }
    val socksProxyUsername = config.asStateFlow { it.socksProxyUsername }
    val socksProxyPassword = config.asStateFlow { it.socksProxyPassword }

    // WebUI
    val webUIEnabled = config.asStateFlow { it.webUIEnabled }
    val webUIFlavor = config.asStateFlow { it.webUIFlavor }
    val initialOpenInBrowserEnabled = config.asStateFlow { it.initialOpenInBrowserEnabled }
    val webUIInterface = config.asStateFlow { it.webUIInterface }
    val electronPath = config.asStateFlow { it.electronPath }
    val webUIChannel = config.asStateFlow { it.webUIChannel }
    val webUIUpdateCheckInterval = config.asStateFlow { it.webUIUpdateCheckInterval }
    val webUISubpath = config.asStateFlow { it.webUISubpath }

    // Downloader
    val downloadAsCbz = config.asStateFlow { it.downloadAsCbz }
    val downloadsPath = config.asStateFlow { it.downloadsPath }
    val downloadConversions = config.asStateFlow { it.downloadConversions }

    // Extension/Source
    val extensionStores = config.asStateFlow { it.extensionStores }
    val maxSourcesInParallel = config.asStateFlow { it.maxSourcesInParallel }

    // Updater
    val globalUpdateInterval = config.asStateFlow { it.globalUpdateInterval }

    // Authentication
    val authMode = config.asStateFlow { it.authMode }
    val authUsername = config.asStateFlow { it.authUsername }
    val authPassword = config.asStateFlow { it.authPassword }
    val jwtAudience = config.asStateFlow { it.jwtAudience }
    val jwtTokenExpiry = config.asStateFlow { it.jwtTokenExpiry }
    val jwtRefreshExpiry = config.asStateFlow { it.jwtRefreshExpiry }

    // Misc
    val debug = config.asStateFlow { it.debugLogsEnabled }
    val systemTray = config.asStateFlow { it.systemTrayEnabled }
    val maxLogFiles = config.asStateFlow { it.maxLogFiles }
    val maxLogFileSize = config.asStateFlow { it.maxLogFileSize }
    val maxLogFolderSize = config.asStateFlow { it.maxLogFolderSize }

    // Backup
    val backupPath = config.asStateFlow { it.backupPath }
    val backupTime = config.asStateFlow { it.backupTime }
    val backupInterval = config.asStateFlow { it.backupInterval }
    val backupTTL = config.asStateFlow { it.backupTTL }
    val autoBackupIncludeManga = config.asStateFlow { it.autoBackupIncludeManga }
    val autoBackupIncludeCategories = config.asStateFlow { it.autoBackupIncludeCategories }
    val autoBackupIncludeChapters = config.asStateFlow { it.autoBackupIncludeChapters }
    val autoBackupIncludeTracking = config.asStateFlow { it.autoBackupIncludeTracking }
    val autoBackupIncludeHistory = config.asStateFlow { it.autoBackupIncludeHistory }
    val autoBackupIncludeClientData = config.asStateFlow { it.autoBackupIncludeClientData }
    val autoBackupIncludeServerSettings = config.asStateFlow { it.autoBackupIncludeServerSettings }
    val autoBackupIncludeUserSettings = config.asStateFlow { it.autoBackupIncludeUserSettings }

    // Local Source
    val localSourcePath = config.asStateFlow { it.localSourcePath }

    // Cloudflare bypass
    val flareSolverrEnabled = config.asStateFlow { it.flareSolverrEnabled }
    val flareSolverrUrl = config.asStateFlow { it.flareSolverrUrl }
    val flareSolverrTimeout = config.asStateFlow { it.flareSolverrTimeout }
    val flareSolverrSessionName = config.asStateFlow { it.flareSolverrSessionName }
    val flareSolverrSessionTtl = config.asStateFlow { it.flareSolverrSessionTtl }
    val flareSolverrAsResponseFallback = config.asStateFlow { it.flareSolverrAsResponseFallback }

    // Database
    val databaseType: MutableStateFlow<DatabaseType> = config.asStateFlow { it.databaseType }
    val databaseUrl: MutableStateFlow<String> = config.asStateFlow { it.databaseUrl }
    val databaseUsername: MutableStateFlow<String> = config.asStateFlow { it.databaseUsername }
    val databasePassword: MutableStateFlow<String> = config.asStateFlow { it.databasePassword }
    val useHikariConnectionPool: MutableStateFlow<Boolean> = config.asStateFlow { it.useHikariConnectionPool }
    val hikariMaxPoolSize: MutableStateFlow<Int> = config.asStateFlow { it.hikariMaxPoolSize }
    val databaseSchema: MutableStateFlow<String> = config.asStateFlow { it.databaseSchema }

    // WebView
    val kcefEnabled: MutableStateFlow<Boolean> = config.asStateFlow { it.kcefEnabled }

    val theme = settings.theme().asStateFlow(scope)

    // Port-in-use state, observed by the UI to show a dialog (replaces the old
    // blocking JOptionPane that used to live inside launch()).
    val portInUse = MutableStateFlow(false)
    private var pendingForceElectron = false

    fun launch(forceElectron: Boolean = false) {
        scope.launch(Dispatchers.Main.immediate) {
            if (checkIfPortInUse(ip.value, port.value)) {
                pendingForceElectron = forceElectron
                portInUse.value = true
                return@launch
            }
            doLaunch(forceElectron)
        }
    }

    /** Continue launching after the user dismisses the port-in-use dialog. */
    fun confirmLaunch() {
        portInUse.value = false
        doLaunch(pendingForceElectron)
    }

    private fun doLaunch(forceElectron: Boolean) {
        scope.launch(Dispatchers.Main.immediate) {
            val os = System.getProperty("os.name").lowercase()
            val javaPath =
                if (os.startsWith("mac os x")) {
                    homeDir / "jre/bin/java"
                } else if (os.startsWith("windows")) {
                    if (debug.value) {
                        homeDir / "jre/bin/java.exe"
                    } else {
                        homeDir / "jre/bin/javaw.exe"
                    }
                } else {
                    // Probably linux.
                    val javaPath = homeDir / "jre/bin/java"
                    if (javaPath.exists()) {
                        javaPath
                    } else {
                        Path("/usr/bin/java")
                    }
                }
            val java =
                if (!javaPath.exists()) {
                    logger.info { "Java executable was not found! Defaulting to 'java'" }
                    "java"
                } else {
                    javaPath.absolutePathString()
                }

            logger.info { "Java path: $java" }

            val jarFile = tachideskServer.absolutePathString()
            val properties = settings.getProperties().toMutableList()
            if (
                (forceElectron || webUIInterface.value == LauncherSettings.WebUIInterface.Electron) &&
                (electronPath.value.isBlank() || Path(electronPath.value).notExists())
            ) {
                val electronPath =
                    if (os.startsWith("mac os x")) {
                        homeDir / "electron/Electron.app/Contents/MacOS/Electron"
                    } else if (os.startsWith("windows")) {
                        homeDir / "electron/electron.exe"
                    } else {
                        // Probably linux.
                        val electronPath = homeDir / "electron/electron"
                        if (electronPath.exists()) {
                            electronPath
                        } else {
                            Path("/usr/bin/electron")
                        }
                    }
                logger.info { "Electron path: ${electronPath.absolutePathString()}" }
                if (electronPath.exists()) {
                    this@LauncherViewModel.electronPath.value = electronPath.absolutePathString()
                } else {
                    logger.info { "Electron executable was not found! Disabling Electron" }
                    this@LauncherViewModel.webUIInterface.value =
                        LauncherSettings.WebUIInterface.Browser
                }
            }

            if (forceElectron) {
                properties.add(LauncherPreference.ARG_PREFIX + "webUIInterface=electron")
            }

            logger.debug { "Properties:\n" + properties.joinToString(separator = "\n") }
            delay(100.milliseconds)
            val jvmArgList = parseJvmArgs(jvmArgs.value.ifBlank { LauncherSettings.DEFAULT_JVM_ARGS })
            logger.debug { "JVM arguments: ${jvmArgList.joinToString(" ")}" }
            ProcessBuilder(
                java,
                *jvmArgList.toTypedArray(),
                *properties.toTypedArray(),
                "--add-exports=java.desktop/sun.awt=ALL-UNNAMED",
                "-jar",
                jarFile,
            ).start()
            exitProcess(0)
        }
    }

    private fun getServerConfig(rootDir: String?): ServerConfig {
        val resolvedRootDir =
            rootDir
                ?: AppDirs { appName = "Tachidesk" }.getUserDataDir()

        val configManager = ConfigManager(tachideskServer, resolvedRootDir)

        return ServerConfig(scope, configManager)
    }

    private fun <T> StateFlow<ServerConfig>.asStateFlow(flow: (ServerConfig) -> MutableStateFlow<T>): MutableStateFlow<T> {
        val stateFlow = MutableStateFlow(flow(value).value)
        scope.launch {
            val latestFlow = map { flow(it) }.stateIn(this, SharingStarted.Eagerly, flow(value))
            stateFlow.collect {
                latestFlow.value.value = it
            }
        }
        return stateFlow
    }

    companion object {
        private val homeDir: Path by lazy {
            Paths
                .get(
                    this::class.java.protectionDomain.codeSource.location
                        .toURI(),
                ).parent
        }
        private val tachideskServer by lazy {
            homeDir / "bin" / "Suwayomi-Server.jar"
        }

        private fun getRootDir(rootDir: String?): String = rootDir ?: AppDirs { appName = "Tachidesk" }.getUserDataDir()

        /** Splits a JVM argument string on whitespace, honouring single/double quotes. */
        private fun parseJvmArgs(args: String): List<String> {
            val result = mutableListOf<String>()
            val current = StringBuilder()
            var quote: Char? = null
            for (c in args) {
                when {
                    quote != null -> {
                        if (c == quote) quote = null else current.append(c)
                    }

                    c == '"' || c == '\'' -> {
                        quote = c
                    }

                    c.isWhitespace() -> {
                        if (current.isNotEmpty()) {
                            result.add(current.toString())
                            current.clear()
                        }
                    }

                    else -> {
                        current.append(c)
                    }
                }
            }
            if (current.isNotEmpty()) result.add(current.toString())
            return result
        }

        fun reset() {
            val settings = LauncherSettings()

            try {
                ConfigManager.resetConfig(tachideskServer, getRootDir(settings.rootDir().get()))
            } catch (_: Exception) {
                val rootDir = settings.rootDir().get()
                if (rootDir != null) {
                    settings.rootDir().set(null)
                }
            }
        }

        private val logger = KotlinLogging.logger {}
    }
}
