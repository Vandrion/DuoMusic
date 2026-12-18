package com.maxrave.simpmusic.viewModel

import com.eygraber.uri.Uri
import com.maxrave.common.DB_NAME
import com.maxrave.common.SETTINGS_FILENAME
import com.maxrave.data.io.getHomeFolderPath
import com.maxrave.domain.repository.CacheRepository
import com.maxrave.domain.repository.CommonRepository
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.extension.zipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import multiplatform.network.cmptoast.ToastGravity
import multiplatform.network.cmptoast.showToast
import org.jetbrains.compose.resources.getString
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.restore_success
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import kotlin.system.exitProcess

actual suspend fun calculateDataFraction(cacheRepository: CacheRepository): SettingsStorageSectionFraction? = null

actual suspend fun readPickedFile(uri: Uri): ByteArray = File(uri.toString()).readBytes()

actual suspend fun restoreNative(
    commonRepository: CommonRepository,
    uri: Uri,
    getData: () -> Unit,
) {
    // 上一次恢复失败可能遗留临时库:先删掉,防止下一次恢复的备份 zip 不含 DB 条目时
    // 把陈旧临时库当成本次数据换入(与 Android 端同款防护,2026-10-30 CR P2)。
    File(commonRepository.getDatabasePath() + ".restore-tmp").delete()
    ZipInputStream(
        FileInputStream(File(uri.toString())),
    ).use { inputStream ->
        var entry =
            try {
                inputStream.nextEntry
            } catch (e: Exception) {
                null
            }
        while (entry != null) {
            Logger.d("BackupRestore", "Processing entry: ${entry.name}")
            when {
                entry.name == "$SETTINGS_FILENAME.preferences_pb" -> {
                    File(getHomeFolderPath(listOf(".simpmusic")), "$SETTINGS_FILENAME.preferences_pb")
                        .outputStream()
                        .use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }
                }

                entry.name == DB_NAME -> {
                    // 先落到临时文件:关库必须压缩到退出前的最后一瞬,否则窗口期里任何
                    // 在跑的 Room 收集器都会 "Database is closed"(Android 端真机实证)
                    FileOutputStream(
                        commonRepository.getDatabasePath() + ".restore-tmp",
                    ).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
            }
            entry = inputStream.nextEntry
        }
        withContext(Dispatchers.Main) {
            showToast(getString(Res.string.restore_success), ToastGravity.Bottom)
            showToast("App will restart to apply changes", ToastGravity.Bottom)
            delay(2000)
        }
        val staged = File(commonRepository.getDatabasePath() + ".restore-tmp")
        if (staged.exists()) {
            withContext(Dispatchers.IO) {
                runBlocking {
                    commonRepository.databaseDaoCheckpoint()
                    commonRepository.closeDatabase()
                }
                FileOutputStream(commonRepository.getDatabasePath()).use { outputStream ->
                    staged.inputStream().use { it.copyTo(outputStream) }
                }
                staged.delete()
                File(commonRepository.getDatabasePath() + "-wal").delete()
                File(commonRepository.getDatabasePath() + "-shm").delete()
            }
        }
        exitProcess(0)
    }
}

actual suspend fun backupNative(
    commonRepository: CommonRepository,
    uri: Uri,
) {
    FileOutputStream(File(uri.toString())).use {
        it.buffered().zipOutputStream().use { outputStream ->
            File(getHomeFolderPath(listOf(".simpmusic")), "$SETTINGS_FILENAME.preferences_pb")
                .inputStream()
                .buffered()
                .use { inputStream ->
                    outputStream.putNextEntry(ZipEntry("$SETTINGS_FILENAME.preferences_pb"))
                    inputStream.copyTo(outputStream)
                }
            runBlocking(Dispatchers.IO) {
                commonRepository.databaseDaoCheckpoint()
            }
            FileInputStream(commonRepository.getDatabasePath()).use { inputStream ->
                outputStream.putNextEntry(ZipEntry(DB_NAME))
                inputStream.copyTo(outputStream)
            }
        }
    }
}

actual fun getPackageName(): String = ""

actual fun getFileDir(): String = ""

private val INITIAL_SYSTEM_LOCALE: Locale = Locale.getDefault()
private val ANDROID_REGION_SUBTAG_REGEX = Regex("-r([A-Za-z]{2})(?=-|$)")

internal fun resolveDesktopLocale(
    storedLanguage: String?,
    systemDefault: Locale = INITIAL_SYSTEM_LOCALE,
): Locale {
    val primaryTag =
        storedLanguage
            ?.substringBefore(',')
            ?.trim()
            .orEmpty()
    if (primaryTag.isEmpty()) {
        return systemDefault
    }
    val normalized =
        primaryTag
            .replace('_', '-')
            .replace(ANDROID_REGION_SUBTAG_REGEX, "-$1")
    val mapped =
        if (normalized.equals("id-ID", ignoreCase = true)) {
            "in-ID"
        } else {
            normalized
        }
    val parsed = Locale.forLanguageTag(mapped)
    if (parsed.language.isBlank() || parsed.language.equals("und", ignoreCase = true)) {
        return systemDefault
    }
    return parsed
}

actual fun changeLanguageNative(code: String) {
    Locale.setDefault(resolveDesktopLocale(code))
}
actual suspend fun resolveBackupTargetUri(fileName: String): Uri? = null
