package com.maxrave.simpmusic

import com.maxrave.logger.Logger

internal enum class ProtocolRegistrationDecision {
    REGISTER,
    SKIP_MSIX_AND_CLEANUP,
    SKIP_DEV_OR_JAVA,
}

/**
 * Registers the app's custom URI protocol handlers in Windows Registry under HKEY_CURRENT_USER
 * (no admin rights required).
 *
 * Registry structure (per scheme):
 * ```
 * HKCU\Software\Classes\<scheme>
 *     (Default) = "URL:DuoMusic Protocol"
 *     URL Protocol = ""
 *     \DefaultIcon
 *         (Default) = "\"<exe_path>\",0"
 *     \shell\open\command
 *         (Default) = "\"<exe_path>\" \"%1\""
 * ```
 *
 * "duomusic" is the scheme since the 2026-11 rebrand; "simpmusic" stays registered so
 * pre-rebrand links keep resolving.
 */
object WindowsProtocolRegistrar {
    private const val TAG = "WindowsProtocolRegistrar"
    private const val SCHEME = "duomusic"
    private const val LEGACY_SCHEME = "simpmusic"

    /**
     * The Last.fm auth callback. Its scheme is fixed by the callback URL registered on the Last.fm
     * API account, so it cannot be folded into the app scheme.
     */
    private const val LASTFM_SCHEME = "wordbyword"

    private fun regKeyOf(scheme: String) = "HKCU\\Software\\Classes\\$scheme"

    fun register() {
        if (!System.getProperty("os.name", "").contains("Windows", ignoreCase = true)) return

        val exePath = resolveExePath() ?: run {
            Logger.e(TAG, "Could not resolve executable path, skipping protocol registration")
            return
        }

        // 上游 2.7.0(#2894/#2919):MSIX 包内注册被 HKCU 遮蔽且引发深链竞态——WindowsApps
        // 目录下跳过注册并清残留 HKCU 键;dev/java 进程同样跳过。fork 的三 scheme 全走此门
        when (decideRegistration(exePath)) {
            ProtocolRegistrationDecision.SKIP_MSIX_AND_CLEANUP -> {
                Logger.d(
                    TAG,
                    "Running inside MSIX WindowsApps; AppxManifest handles $SCHEME:// and $LEGACY_SCHEME:// and $LASTFM_SCHEME://, cleaning up stale HKCU entries",
                )
                cleanupStaleHkcuIfNeeded(SCHEME)
                cleanupStaleHkcuIfNeeded(LEGACY_SCHEME)
                cleanupStaleHkcuIfNeeded(LASTFM_SCHEME)
                return
            }

            ProtocolRegistrationDecision.SKIP_DEV_OR_JAVA -> {
                Logger.d(TAG, "Skipping protocol registration for dev/java executable: $exePath")
                cleanupStaleHkcuIfNeeded(SCHEME)
                cleanupStaleHkcuIfNeeded(LEGACY_SCHEME)
                cleanupStaleHkcuIfNeeded(LASTFM_SCHEME)
                return
            }

            ProtocolRegistrationDecision.REGISTER -> {
                register(SCHEME, "URL:DuoMusic Protocol", exePath)
                register(LEGACY_SCHEME, "URL:DuoMusic Protocol (legacy)", exePath)
                register(LASTFM_SCHEME, "URL:DuoMusic Last.fm Callback", exePath)
            }
        }
    }

    internal fun decideRegistration(
        exePath: String,
        isDevBuild: Boolean = System.getProperty("simpmusic.dev") == "true",
    ): ProtocolRegistrationDecision {
        val normalized = exePath.trim().trim('"').replace('\\', '/').lowercase()
        if (normalized.contains("/windowsapps/")) {
            return ProtocolRegistrationDecision.SKIP_MSIX_AND_CLEANUP
        }
        val exeName = normalized.substringAfterLast('/')
        if (isDevBuild || exeName == "java.exe" || exeName == "javaw.exe") {
            return ProtocolRegistrationDecision.SKIP_DEV_OR_JAVA
        }
        return ProtocolRegistrationDecision.REGISTER
    }

    internal fun shouldDeleteStaleHkcuCommand(commandValue: String?): Boolean {
        if (commandValue.isNullOrBlank()) return false
        val normalized = commandValue.replace('\\', '/').lowercase()
        return normalized.contains("/windowsapps/") ||
            normalized.contains("/java.exe") ||
            normalized.contains("/javaw.exe")
    }

    private fun cleanupStaleHkcuIfNeeded(scheme: String) {
        try {
            val existing = regQuery("${regKeyOf(scheme)}\\shell\\open\\command", null)
            if (shouldDeleteStaleHkcuCommand(existing)) {
                val regKey = regKeyOf(scheme)
                val process = ProcessBuilder("reg", "delete", regKey, "/f")
                    .redirectErrorStream(true)
                    .start()
                val output = process.inputStream.bufferedReader().readText()
                val exitCode = process.waitFor()
                if (exitCode == 0) {
                    Logger.d(TAG, "Removed stale HKCU protocol key $regKey")
                } else {
                    Logger.e(TAG, "Failed to remove stale HKCU protocol key $regKey (exit=$exitCode): $output")
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to check/cleanup stale HKCU protocol key for $scheme://: ${e.message}")
        }
    }

    private fun register(
        scheme: String,
        description: String,
        exePath: String,
    ) {
        val regKey = regKeyOf(scheme)
        try {
            if (isAlreadyRegistered(scheme, exePath)) {
                Logger.d(TAG, "$scheme:// already registered with correct path")
                return
            }

            Logger.d(TAG, "Registering $scheme:// protocol handler -> $exePath")

            // Main key with protocol description
            regAdd(regKey, null, description)
            regAdd(regKey, "URL Protocol", "")

            // DefaultIcon
            regAdd("$regKey\\DefaultIcon", null, "\"$exePath\",0")

            // shell\open\command
            regAdd("$regKey\\shell\\open\\command", null, "\"$exePath\" \"%1\"")

            Logger.d(TAG, "$scheme:// registered successfully")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to register $scheme:// handler: ${e.message}")
        }
    }

    private fun isAlreadyRegistered(
        scheme: String,
        currentExePath: String,
    ): Boolean {
        return try {
            val result = regQuery("${regKeyOf(scheme)}\\shell\\open\\command", null)
            // Registry stores path with quotes: "C:\path\to\SimpMusic.exe" "%1"
            // Normalize both for comparison
            val normalizedExe = currentExePath.replace("\\", "/").lowercase()
            result?.replace("\\", "/")?.lowercase()?.contains(normalizedExe) == true
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveExePath(): String? {
        // JPackage directory structure:
        //   <app>/runtime/...  (java.home points here)
        //   <app>/DuoMusic.exe  (pre-rebrand builds: SimpMusic.exe)
        // So we go: java.home → parent (runtime) → parent (app) → the exe
        val javaHome = System.getProperty("java.home") ?: return null
        val javaHomeDir = java.io.File(javaHome)

        // Try JPackage layout: java.home is <app>/runtime/... or <app>/runtime
        val appDir = if (javaHomeDir.name == "runtime") {
            javaHomeDir.parentFile
        } else {
            // java.home might be deeper, e.g., <app>/runtime/conf/...
            generateSequence(javaHomeDir) { it.parentFile }
                .firstOrNull { it.name == "runtime" }
                ?.parentFile
        }

        if (appDir != null) {
            // Current name first; pre-rebrand installs still register via their old exe.
            val exe =
                listOf("DuoMusic.exe", "SimpMusic.exe", "simpmusic.exe")
                    .map { java.io.File(appDir, it) }
                    .firstOrNull { it.exists() }
            if (exe != null) {
                return exe.absolutePath
            }
        }

        // Fallback: running from IDE/dev environment, use current process
        return ProcessHandle.current().info().command().orElse(null)
    }

    private fun regAdd(key: String, valueName: String?, data: String) {
        // Build command as a single string for cmd.exe to avoid
        // ProcessBuilder double-escaping embedded quotes in data
        val valueFlag = if (valueName != null) "/v \"$valueName\"" else "/ve"
        val escapedData = data.replace("\"", "\\\"")
        val cmdString = "reg add \"$key\" /f $valueFlag /t REG_SZ /d \"$escapedData\""

        val process = ProcessBuilder("cmd.exe", "/c", cmdString)
            .redirectErrorStream(true)
            .start()
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            val output = process.inputStream.bufferedReader().readText()
            Logger.e(TAG, "reg add failed (exit=$exitCode): $output")
        }
    }

    private fun regQuery(key: String, valueName: String?): String? {
        val command = mutableListOf("reg", "query", key)
        if (valueName != null) {
            command.addAll(listOf("/v", valueName))
        } else {
            command.add("/ve")
        }

        val process = ProcessBuilder(command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        return if (exitCode == 0) output else null
    }
}
