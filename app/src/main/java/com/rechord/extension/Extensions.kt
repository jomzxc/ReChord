package com.rechord.extension

import kotlinx.coroutines.flow.Flow

/** What is installed, and a way to ask for more. Since API 3. */
interface Extensions {
    /** Starts with what is installed now, and follows every change. */
    val installed: Flow<List<ExtensionInfo>>

    /**
     * Fetches the APK at [link], an `https://` address, and asks the user whether to add it, or to update the one
     * they have. ReChord asks every time, and names the extension that wanted it.
     *
     * Nothing is asked if the file's SHA-256 isn't [sha256], in 64 hex digits. Cancelling the caller before there is
     * an answer takes the question away. An extension that updates itself is stopped to do so, and gets no result.
     */
    suspend fun requestInstall(link: String, sha256: String): InstallResult
}

/** An installed extension, whether or not it is running. */
interface ExtensionInfo {
    /** Its package name. */
    val id: String
    val name: String
    val version: String

    /** Goes up with every version. 0 when it isn't known. */
    val versionCode: Long

    /** Of its APK. */
    val sha256: String
    val isEnabled: Boolean
}

/** How [Extensions.requestInstall] ended. More may be added, so keep an `else` for those. */
enum class InstallResult {
    /** In place. It can still turn out not to start, which [ExtensionInfo.isEnabled] then shows. */
    ADDED,

    /** The user said no. */
    DECLINED,

    /** Another request is being fetched or waits for an answer. */
    BUSY,

    /** The file isn't the one that was asked for. */
    WRONG_HASH,

    /** The link didn't work, or isn't `https://`. */
    UNREACHABLE,

    /** Over 64 MB. */
    TOO_LARGE,
    NOT_AN_EXTENSION,
    UNSIGNED,

    /** Made for a newer ReChord. */
    TOO_NEW,

    /** Not made for this version of ReChord. */
    WRONG_VERSION,

    /** The one that is installed was signed by someone else. */
    OTHER_SIGNER,

    /** Couldn't be saved. */
    STORAGE,
}
