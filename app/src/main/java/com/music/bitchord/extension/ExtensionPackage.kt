package com.music.bitchord.extension

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.pm.PackageInfoCompat
import com.rechord.extension.ExtensionHost
import java.io.File
import java.io.IOException
import java.security.MessageDigest

internal enum class InstallProblem {
    /** The link didn't work, or the file couldn't be read. */
    UNREACHABLE,
    TOO_LARGE,
    NOT_AN_EXTENSION,
    UNSIGNED,

    /** Made for a newer ReChord. */
    TOO_NEW,

    /** Not made for this version of ReChord. */
    WRONG_VERSION,

    /** Something else is installed under the same name and signed by someone else. */
    OTHER_SIGNER,
    STORAGE,
}

internal class InstallException(val problem: InstallProblem, cause: Throwable? = null) : IOException(problem.name, cause)

/** What an extension's file says about itself, before any of its code is touched. */
internal object ExtensionPackage {
    const val META_ENTRY = "rechord.extension.entry"
    const val META_API = "rechord.extension.api"
    const val META_MIN_APP = "rechord.extension.minApp"
    const val META_MAX_APP = "rechord.extension.maxApp"

    /** Throws [InstallException] for a file that isn't an extension this ReChord can run. */
    fun read(context: Context, apk: File, appVersion: Int): InstalledExtension {
        val packages = context.packageManager
        val info = packages.archiveInfo(apk) ?: throw InstallException(InstallProblem.NOT_AN_EXTENSION)
        val app = info.applicationInfo ?: throw InstallException(InstallProblem.NOT_AN_EXTENSION)
        app.sourceDir = apk.path
        app.publicSourceDir = apk.path
        val hash = apk.sha256()
        return check(
            id = info.packageName,
            name = app.loadLabel(packages).toString(),
            version = info.versionName.orEmpty(),
            meta = app.metaData ?: Bundle.EMPTY,
            signers = info.signers(),
            appVersion = appVersion,
        ).copy(
            file = "${hash.take(16)}.apk",
            sha256 = hash,
            versionCode = PackageInfoCompat.getLongVersionCode(info),
        )
    }

    private fun check(
        id: String,
        name: String,
        version: String,
        meta: Bundle,
        signers: Set<String>,
        appVersion: Int,
    ): InstalledExtension = checked(
        id = id,
        name = name,
        version = version,
        entry = meta.getString(META_ENTRY),
        api = meta.getInt(META_API, 0),
        minApp = meta.getInt(META_MIN_APP, 0),
        maxApp = meta.getInt(META_MAX_APP, Int.MAX_VALUE),
        signers = signers,
        appVersion = appVersion,
    )

    internal fun checked(
        id: String,
        name: String,
        version: String,
        entry: String?,
        api: Int,
        minApp: Int,
        maxApp: Int,
        signers: Set<String>,
        appVersion: Int,
    ): InstalledExtension {
        fun refuse(problem: InstallProblem): Nothing = throw InstallException(problem)
        if (entry.isNullOrBlank() || api < 1 || !ExtensionStore.isUsableId(id)) refuse(InstallProblem.NOT_AN_EXTENSION)
        if (signers.isEmpty()) refuse(InstallProblem.UNSIGNED)
        if (api > ExtensionHost.API_VERSION) refuse(InstallProblem.TOO_NEW)
        val item = InstalledExtension(
            id = id,
            name = name.ifBlank { id }.take(60),
            version = version.take(30),
            entry = if (entry.startsWith(".")) id + entry else entry,
            file = "",
            sha256 = "",
            signers = signers,
            minApp = minApp,
            maxApp = maxApp,
        )
        if (!item.runsOn(appVersion)) refuse(InstallProblem.WRONG_VERSION)
        return item
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.archiveInfo(apk: File): PackageInfo? {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        return getPackageArchiveInfo(apk.path, PackageManager.GET_META_DATA or signatures)
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.signers(): Set<String> {
        val certificates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            signingInfo?.apkContentsSigners
        } else {
            signatures
        }
        return certificates.orEmpty()
            .map { MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).toHex() }
            .toSet()
    }
}
