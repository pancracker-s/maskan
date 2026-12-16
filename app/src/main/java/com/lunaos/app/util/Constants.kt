package com.lunaos.app.util

/** Raised ceilings for Luna — every limit pushed to the maximum. */
object Constants {
    /** Max characters per embedded text chunk */
    const val MAX_EMBEDDING_TEXT_LENGTH = 1_000_000
    /** Max characters stored per embedding chunk for display */
    const val MAX_CHUNK_TEXT_LENGTH = 10_000
    /** Max file content to read from user-attached text files */
    const val MAX_FILE_CONTENT_READ_LENGTH = 2_000_000
    /** Browser-like User-Agent for web fetch */
    const val WEB_FETCH_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    /** Upper bound on raw HTML processed by web fetch */
    const val MAX_WEB_FETCH_HTML_LENGTH = 2_000_000
    /** Max characters per tool result */
    const val MAX_TOOL_RESULT_LENGTH = 500_000
    /** UTF-8 byte budget for serialized segments */
    const val MAX_PERSISTED_SEGMENTS_BYTES = 2_000_000
    /** Max UTF-16 code units persisted in messages.text or messages.thoughts */
    const val MAX_PERSISTED_TEXT_CHARS = 500_000
    /** Timeout for fetching models from a provider (ms) */
    const val MODEL_FETCH_TIMEOUT_MS = 10_000L
    /** Connection establishment timeout (ms) */
    const val NETWORK_CONNECT_TIMEOUT_MS = 30_000L
    /** Total budget for short remote operations (ms) */
    const val NETWORK_TOOL_TIMEOUT_MS = 120_000L
    /** Wall-clock budget for a single tool execution (ms) */
    const val TOOL_EXECUTION_TIMEOUT_MS = 300_000L
    /** Image generation timeout (ms) */
    const val IMAGE_GENERATION_TIMEOUT_MS = 600_000L
    /** Shell command confirmation timeout (ms) */
    const val SHELL_CONFIRM_TIMEOUT_MS = 600_000L
    /** Default subagent max total */
    const val DEFAULT_SUBAGENT_MAX_TOTAL = 64
    /** Default subagent max concurrent */
    const val DEFAULT_SUBAGENT_MAX_CONCURRENT = 16
    /** Subagent max total range */
    const val SUBAGENT_MAX_TOTAL_MIN = 1
    const val SUBAGENT_MAX_TOTAL_MAX = 64
    /** Subagent max concurrent range */
    const val SUBAGENT_MAX_CONCURRENT_MIN = 1
    const val SUBAGENT_MAX_CONCURRENT_MAX = 16
}
