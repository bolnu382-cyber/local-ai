package com.bolnu.localai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ChatMessage(val role: String, val text: String)

@Composable
fun ChatScreen() {
    var cloudMode by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Local AI", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { cloudMode = false }) { Text(if (!cloudMode) "✓ Локально" else "Локально") }
            TextButton(onClick = { cloudMode = true }) { Text(if (cloudMode) "✓ Облако" else "Облако") }
        }
        Text(
            if (cloudMode) "Облачный режим: запросы могут отправляться настроенному провайдеру."
            else "Локальный режим: сообщения остаются на устройстве. Подключите локальную GGUF-модель после установки runtime.",
            style = MaterialTheme.typography.bodySmall
        )
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { message ->
                Text("${if (message.role == "user") "Вы" else "ИИ"}: ${message.text}")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                label = { Text("Сообщение") }
            )
            Button(onClick = {
                val text = input.trim()
                if (text.isNotEmpty()) {
                    messages.add(ChatMessage("user", text))
                    messages.add(ChatMessage("assistant", if (cloudMode) "Облачный API ещё не подключён в приложении." else "Локальный runtime llama.cpp пока не подключён. Ваше сообщение не отправлено на сервер."))
                    input = ""
                }
            }) { Text("Отправить") }
        }
    }
}
