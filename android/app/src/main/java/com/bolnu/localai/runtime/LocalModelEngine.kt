package com.bolnu.localai.runtime

/**
 * Contract for an on-device GGUF inference engine. Implementations must not make network calls.
 * The llama.cpp Android NDK/JNI adapter is intentionally not shipped in the initial scaffold.
 */
interface LocalModelEngine {
    val isLoaded: Boolean
    suspend fun load(modelPath: String)
    suspend fun generate(prompt: String, onToken: (String) -> Unit)
    fun close()
}
