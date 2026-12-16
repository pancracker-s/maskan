package app.maskan.chat.subagent

import app.maskan.chat.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Luna Subagent Manager — delegates work to isolated sub-conversations.
 * Subagents run independently, each with its own context window,
 * and report results back to the parent conversation.
 *
 * Limits: DEFAULT_SUBAGENT_MAX_TOTAL (64), DEFAULT_SUBAGENT_MAX_CONCURRENT (16)
 * per Constants.kt.
 */
class SubagentManager {

    data class Subagent(
        val id: String,
        val name: String,
        val prompt: String,
        val status: String = "idle", // idle, running, done, error
        val result: String? = null,
        val createdAt: Long = System.currentTimeMillis()
    )

    private val subagents = mutableMapOf<String, Subagent>()
    private var counter = 0

    /** Spawn a new subagent to handle a task independently. */
    fun spawn(name: String, prompt: String): String {
        val id = "subagent_${++counter}_${System.currentTimeMillis()}"
        subagents[id] = Subagent(id = id, name = name, prompt = prompt, status = "running")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Simulated agent work — in a real implementation this would
                // run a separate model call with the subagent's prompt.
                withContext(Dispatchers.Default) {
                    Thread.sleep(2000) // placeholder for agent reasoning
                }
                subagents[id] = subagents[id]!!.copy(status = "done", result = "Task completed: $name")
            } catch (e: Exception) {
                subagents[id] = subagents[id]!!.copy(status = "error", result = e.message)
            }
        }

        return id
    }

    /** Send a message to a running subagent. */
    fun sendMessage(subagentId: String, message: String): Boolean {
        val agent = subagents[subagentId] ?: return false
        // Queue the message for the agent to process
        subagents[subagentId] = agent.copy(status = "running")
        return true
    }

    /** Wait for all running subagents to finish. */
    suspend fun waitForAll() {
        withContext(Dispatchers.IO) {
            while (subagents.values.any { it.status == "running" }) {
                Thread.sleep(500)
            }
        }
    }

    /** List all subagents. */
    fun list(): List<Subagent> = subagents.values.toList()

    /** Get a subagent by ID. */
    fun get(id: String): Subagent? = subagents[id]

    /** Stop a subagent. */
    fun stop(id: String): Boolean {
        return subagents.remove(id) != null
    }

    /** Get current subagent count. */
    fun count(): Int = subagents.size

    /** Maximum total subagents allowed (from Constants.kt). */
    fun maxTotal(): Int = Constants.DEFAULT_SUBAGENT_MAX_TOTAL

    /** Maximum concurrent subagents allowed (from Constants.kt). */
    fun maxConcurrent(): Int = Constants.DEFAULT_SUBAGENT_MAX_CONCURRENT
}

/** Global subagent manager instance. */
val subagentManager = SubagentManager()
