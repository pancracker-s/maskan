package app.maskan.chat.shell

import app.maskan.chat.util.Constants
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.concurrent.thread

/**
 * Luna Shell Tool — lets the AI run shell commands from chat.
 * Commands run on the local device (Termux-compatible environment) or remote SSH host.
 * All results are capped at Constants.MAX_TOOL_RESULT_LENGTH for safety.
 */
class ShellToolProvider {

    data class ShellResult(
        val exitCode: Int,
        val stdout: String,
        val stderr: String,
        val durationMs: Long
    )

    /** Execute a shell command locally. */
    fun exec(command: String, timeoutSeconds: Int = 30): ShellResult {
        val start = System.currentTimeMillis()
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/bin/sh", "-c", command))
            val stdout = readFully(process.inputStream)
            val stderr = readFully(process.errorStream)
            val exitCode = process.waitFor(timeoutSeconds.toLong(), java.util.concurrent.TimeUnit.SECONDS)
                .takeIf { it } ?: false
            ShellResult(
                exitCode = if (exitCode) 0 else -1,
                stdout = truncate(stdout),
                stderr = truncate(stderr),
                durationMs = System.currentTimeMillis() - start
            )
        } catch (e: Exception) {
            ShellResult(-1, "", "${e.message ?: e.toString()}", System.currentTimeMillis() - start)
        }
    }

    /** Check if a command is available on the device. */
    fun which(cmd: String): String {
        return exec("which $cmd").stdout.trim()
    }

    private fun readFully(input: java.io.InputStream): String {
        return BufferedReader(InputStreamReader(input)).use { it.readText() }
    }

    private fun truncate(text: String): String {
        return if (text.length > Constants.MAX_TOOL_RESULT_LENGTH) {
            text.substring(0, Constants.MAX_TOOL_RESULT_LENGTH) + "\n…[truncated]"
        } else text
    }
}
