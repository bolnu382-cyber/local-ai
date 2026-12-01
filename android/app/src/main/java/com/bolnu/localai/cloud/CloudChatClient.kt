package com.bolnu.localai.cloud

/** Separate API contract for explicit cloud mode; never called by the local runtime. */
interface CloudChatClient {
    suspend fun complete(model: String, messages: List<Pair<String, String>>): String
}
