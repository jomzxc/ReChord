package com.music.bitchord

import com.music.bitchord.extension.InstallException
import com.music.bitchord.extension.InstallProblem
import com.music.bitchord.extension.InstallRequests
import com.music.bitchord.extension.InstalledExtension
import com.music.bitchord.extension.PendingInstall
import com.music.bitchord.extension.result
import com.rechord.extension.InstallResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class InstallRequestsTest {
    private val hash = "ab".repeat(32)
    private val pending = PendingInstall(
        item = InstalledExtension(
            id = "com.example.hello", name = "Hello", version = "1", entry = "com.example.hello.Hello",
            file = "a.apk", sha256 = hash, signers = setOf("aa"),
        ),
        replaces = null,
        site = "example.com",
        staged = File("staged.apk"),
    )
    private val done = mutableListOf<String>()
    private var opening: suspend () -> PendingInstall = { pending }
    private var installing: suspend () -> Unit = {}
    private val requests = InstallRequests(
        open = { opening() },
        install = { installing(); done += "install" },
        discard = { done += "discard" },
    )

    private suspend fun ask(sha256: String = hash) = requests.request("Store", "https://example.com/a.apk", sha256)

    @Test fun `nothing is installed until the user says yes`() = runTest {
        val result = async { ask() }
        runCurrent()
        assertEquals("Store", requests.asking.value?.askedBy)
        assertEquals(emptyList<String>(), done)
        requests.asking.value?.answer(true)
        assertEquals(InstallResult.ADDED, result.await())
        assertEquals("install", done.first())
        assertNull(requests.asking.value)
    }

    @Test fun `a no throws the file away`() = runTest {
        val result = async { ask() }
        runCurrent()
        requests.asking.value?.answer(false)
        assertEquals(InstallResult.DECLINED, result.await())
        assertEquals(listOf("discard"), done)
        assertNull(requests.asking.value)
    }

    @Test fun `another file than the one asked for is never offered`() = runTest {
        assertEquals(InstallResult.WRONG_HASH, ask("cd".repeat(32)))
        assertEquals(InstallResult.WRONG_HASH, ask(""))
        assertEquals(listOf("discard", "discard"), done)
    }

    @Test fun `a hash can be in capitals`() = runTest {
        val result = async { ask(hash.uppercase()) }
        runCurrent()
        requests.asking.value?.answer(true)
        assertEquals(InstallResult.ADDED, result.await())
    }

    @Test fun `one is asked for at a time`() = runTest {
        val file = CompletableDeferred<PendingInstall>()
        opening = { file.await() }
        val first = async { ask() }
        runCurrent()
        assertEquals(InstallResult.BUSY, ask())
        file.complete(pending)
        runCurrent()
        assertEquals(InstallResult.BUSY, ask())
        requests.asking.value?.answer(false)
        first.await()

        val next = async { ask() }
        runCurrent()
        requests.asking.value?.answer(true)
        assertEquals(InstallResult.ADDED, next.await())
    }

    @Test fun `the question goes away with the one who asked`() = runTest {
        val asker = launch { ask() }
        runCurrent()
        assertNotNull(requests.asking.value)
        asker.cancelAndJoin()
        assertNull(requests.asking.value)
        assertEquals(listOf("discard"), done)

        val next = async { ask() }
        runCurrent()
        requests.asking.value?.answer(false)
        assertEquals(InstallResult.DECLINED, next.await())
    }

    @Test fun `what stops an install is told to the one who asked`() = runTest {
        for (problem in InstallProblem.entries) {
            opening = { throw InstallException(problem) }
            assertEquals(problem.name, ask().name)
            assertEquals(problem.name, problem.result.name)
        }
        opening = { pending }
        installing = { throw InstallException(InstallProblem.STORAGE) }
        val result = async { ask() }
        runCurrent()
        requests.asking.value?.answer(true)
        assertEquals(InstallResult.STORAGE, result.await())
        assertEquals(listOf("discard"), done)
    }
}
