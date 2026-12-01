package com.bolnu.localai.runtime

object ModelCatalog {
    data class ModelOption(
        val id: String,
        val name: String,
        val url: String,
        val estimatedSize: String
    )

    val options = listOf(
        ModelOption("smollm2-360m-q8", "SmolLM2 360M Q8", "", "~390 MB"),
        ModelOption("qwen2.5-1.5b-q4", "Qwen2.5 1.5B Q4", "", "~1.1 GB"),
        ModelOption("llama-3.2-3b-q4", "Llama 3.2 3B Q4", "", "~2.0 GB")
    )
}
