package com.bolnu.localai.runtime

import android.content.Context
import java.io.File

/**
 * Placeholder native bridge. The real implementation loads libllama JNI and GGUF assets.
 * This prevents UI/network code from assuming any inference is available.
 */
class LlamaCppEngine(private val context: Context) : LocalModelEngine {
    override var isLoaded: Boolean = false
        private set

    override suspend fun load(modelPath: String) {
        require(File(modelPath).isFile) { "GGUF model file not found" }
        // TODO: llama.cpp JNI adapter is loaded here.
        isLoaded = true
    }

    override suspend fun generate(prompt: String, onToken: (String) -> Unit) {
        check(isLoaded) { "No GGUF model loaded" }
        onToken("[Native llama.cpp runtime not linked yet]")
    }

    override fun close() {
        isLoaded = false
    }
}
