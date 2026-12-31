package com.music.bitchord.extension

import com.rechord.extension.InstallResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex

/** An extension wants another one added, and the user hasn't said yet. */
internal class InstallRequest(val pending: PendingInstall, val askedBy: String) {
    private val reply = CompletableDeferred<Boolean>()

    fun answer(yes: Boolean) {
        reply.complete(yes)
    }

    suspend fun await(): Boolean = reply.await()
}

/** Installs that extensions ask for. One at a time, so they can't bury the user in questions. */
internal class InstallRequests(
    private val open: suspend (link: String) -> PendingInstall,
    private val install: suspend (PendingInstall) -> Unit,
    private val discard: (PendingInstall) -> Unit,
) {
    private val one = Mutex()
    private val _asking = MutableStateFlow<InstallRequest?>(null)

    /** What to ask the user, for `ExtensionAlertsHost`. */
    val asking = _asking.asStateFlow()

    suspend fun request(askedBy: String, link: String, sha256: String): InstallResult {
        if (!one.tryLock()) return InstallResult.BUSY
        try {
            val pending = open(link)
            try {
                if (!pending.item.sha256.equals(sha256.trim(), ignoreCase = true)) return InstallResult.WRONG_HASH
                if (!ask(InstallRequest(pending, askedBy))) return InstallResult.DECLINED
                install(pending)
                return InstallResult.ADDED
            } finally {
                // Once installed the file has moved, and there is nothing left to discard.
                discard(pending)
            }
        } catch (failure: InstallException) {
            return failure.problem.result
        } finally {
            one.unlock()
        }
    }

    private suspend fun ask(request: InstallRequest): Boolean {
        _asking.value = request
        try {
            return request.await()
        } finally {
            _asking.value = null
        }
    }
}

internal val InstallProblem.result: InstallResult
    get() = when (this) {
        InstallProblem.UNREACHABLE -> InstallResult.UNREACHABLE
        InstallProblem.TOO_LARGE -> InstallResult.TOO_LARGE
        InstallProblem.NOT_AN_EXTENSION -> InstallResult.NOT_AN_EXTENSION
        InstallProblem.UNSIGNED -> InstallResult.UNSIGNED
        InstallProblem.TOO_NEW -> InstallResult.TOO_NEW
        InstallProblem.WRONG_VERSION -> InstallResult.WRONG_VERSION
        InstallProblem.OTHER_SIGNER -> InstallResult.OTHER_SIGNER
        InstallProblem.STORAGE -> InstallResult.STORAGE
    }
