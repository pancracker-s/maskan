package app.maskan.chat.mcp

import app.maskan.chat.BuildConfig
import app.maskan.chat.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Luna MCP Client — connects the AI to any MCP server you add in Settings.
 * Supports stdio and HTTP(S) MCP servers (GitHub, Luna voice pack, shell bridges, etc.).
 */
class McpClient(private val okHttpClient: OkHttpClient) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = BuildConfig.DEBUG
    }

    data class McpTool(
        val name: String,
        val description: String? = null,
        val inputSchema: Map<String, Any>? = null
    )

    data class McpCallResult(
        val success: Boolean,
        val content: String,
        val error: String? = null
    )

    /** List available tools from an MCP server endpoint. */
    suspend fun listTools(serverUrl: String, apiKey: String? = null): List<McpTool> {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$serverUrl/tools")
                    .header("Content-Type", "application/json")
                    .let { if (apiKey != null) it.header("Authorization", "Bearer $apiKey") else it }
                    .get()
                    .build()
                val response = okHttpClient.newCall(request).execute()
                val body = response.body()?.string() ?: ""
                val parsed = json.decodeFromJsonElement<Map<String, Any>>(json.parseToJsonElement(body))
                val tools = parsed["tools"] as? List<*> ?: emptyList()
                tools.mapNotNull { tool ->
                    val map = tool as? Map<String, *> ?: continue
                    McpTool(
                        name = map["name"]?.toString() ?: "unknown",
                        description = map["description"]?.toString(),
                        inputSchema = map["inputSchema"] as? Map<String, Any>
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    /** Call a tool on an MCP server and return the result. */
    suspend fun callTool(
        serverUrl: String,
        toolName: String,
        arguments: Map<String, Any>,
        apiKey: String? = null
    ): McpCallResult {
        return withContext(Dispatchers.IO) {
            try {
                val payload = mapOf(
                    "name" to toolName,
                    "arguments" to arguments
                )
                val requestBody = encodeToString(payload).toRequestBody(toMediaTypeOrNull("application/json")!!)
                val request = Request.Builder()
                    .url("$serverUrl/call")
                    .header("Content-Type", "application/json")
                    .let { if (apiKey != null) it.header("Authorization", "Bearer $apiKey") else it }
                    .post(requestBody)
                    .build()
                val response = okHttpClient.newCall(request).execute()
                val body = response.body()?.string() ?: ""
                if (response.isSuccessful) {
                    McpCallResult(success = true, content = body)
                } else {
                    McpCallResult(success = false, content = body, error = "HTTP ${response.code}")
                }
            } catch (e: Exception) {
                McpCallResult(success = false, content = "", error = e.message ?: e.toString())
            }
        }
    }

    companion object {
        val MAX_TOOL_RESULT_LENGTH = Constants.MAX_TOOL_RESULT_LENGTH
    }
}
