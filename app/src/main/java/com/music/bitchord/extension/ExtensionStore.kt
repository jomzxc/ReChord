package com.music.bitchord.extension

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Why an extension isn't running although it is installed. */
@Serializable
internal enum class ExtensionProblem {
    /** It threw while it was being started. */
    FAILED,

    /** ReChord closed because of it. */
    CRASHED,

    /** Its file is gone, or not the one that was installed. */
    CHANGED,
}

@Serializable
internal data class InstalledExtension(
    /** Its package name, which is also the name of its folder. */
    val id: String,
    val name: String,
    val version: String,
    /** The class to start, by its full name. */
    val entry: String,
    val file: String,
    val sha256: String,
    /** The certificates it is signed with. An update has to come with the same ones. */
    val signers: Set<String>,
    /** The ReChord version codes it says it works with. */
    val minApp: Int = 0,
    val maxApp: Int = Int.MAX_VALUE,
    val enabled: Boolean = true,
    val problem: ExtensionProblem? = null,
    /** What it threw, for whoever wrote it. */
    val problemDetail: String? = null,
    /** 0 for one that was added before this was kept. */
    val versionCode: Long = 0,
) {
    fun runsOn(appVersion: Int) = appVersion in minApp..maxApp
}

/**
 * Where installed extensions live, and the only writer of it.
 *
 * Outside every backup, Android's and ReChord's: restoring one must never put
 * code on a phone. The switch is a file of its own so that a start with
 * extensions off costs one look for it and nothing else.
 */
internal class ExtensionStore(private val root: File) {
    private val lock = Any()
    private val switch = File(root, "on")
    private val list = File(root, "installed.json")

    var isOn: Boolean
        get() = switch.exists()
        set(value) {
            if (value) {
                root.mkdirs()
                switch.createNewFile()
            } else {
                switch.delete()
            }
        }

    fun read(): List<InstalledExtension> = runCatching {
        json.decodeFromString(ListSerializer(InstalledExtension.serializer()), list.readText())
    }.getOrDefault(emptyList())

    /** Through a second file, so being killed halfway leaves the old list and not half of a new one. */
    fun write(items: List<InstalledExtension>) = synchronized(lock) {
        root.mkdirs()
        val next = File(root, "installed.json.new")
        next.writeText(json.encodeToString(ListSerializer(InstalledExtension.serializer()), items))
        Files.move(next.toPath(), list.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    fun update(id: String, change: (InstalledExtension) -> InstalledExtension) = synchronized(lock) {
        write(read().map { if (it.id == id) change(it) else it })
    }

    fun file(item: InstalledExtension) = File(folder(item.id), item.file)
    fun dataDir(id: String) = File(folder(id), "data").apply { mkdirs() }

    /**
     * A file for something not installed yet, written by [fill].
     *
     * Android 14 and up won't run code from a file that can be written to, and
     * asks for that to be so from before the first byte goes in.
     */
    fun stage(fill: (OutputStream) -> Unit): File {
        val folder = File(root, STAGED).apply { mkdirs() }
        val staged = File.createTempFile("new", ".apk", folder)
        try {
            staged.outputStream().use { out ->
                staged.setReadOnly()
                fill(out)
            }
        } catch (failure: Throwable) {
            staged.delete()
            throw failure
        }
        return staged
    }

    /** Leftovers of installs that never got an answer. */
    fun clearStaged() {
        File(root, STAGED).deleteRecursively()
    }

    /** Moves [staged] in as [item], in place of the version before it. */
    fun install(item: InstalledExtension, staged: File) {
        val folder = folder(item.id).apply { mkdirs() }
        // Also over a file of the same name: adding an extension again is how one that got damaged is repaired.
        Files.move(staged.toPath(), File(folder, item.file).toPath(), StandardCopyOption.REPLACE_EXISTING)
        write(read().filterNot { it.id == item.id } + item)
        folder.listFiles { file -> file.extension == "apk" && file.name != item.file }?.forEach(File::delete)
    }

    fun remove(id: String) {
        write(read().filterNot { it.id == id })
        folder(id).deleteRecursively()
    }

    private fun folder(id: String): File {
        require(isUsableId(id)) { "Not a package name" }
        return File(root, id)
    }

    companion object {
        /** Not a package name, so it can never be an extension's folder. */
        private const val STAGED = "new files"
        private val ID = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
        private val json = Json { ignoreUnknownKeys = true }

        /** Two parts at least and nothing a path could be made of. */
        fun isUsableId(id: String) = id.length <= 200 && ID.matches(id)
    }
}

internal fun File.sha256(): String = inputStream().use(InputStream::sha256)

internal fun InputStream.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(64 * 1024)
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        digest.update(buffer, 0, read)
    }
    return digest.digest().toHex()
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
