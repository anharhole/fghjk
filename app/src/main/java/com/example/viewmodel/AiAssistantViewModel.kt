package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAssistantRepository
import com.example.model.CustomerLocation
import com.example.model.WorkerWithDistance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val matchedWorkers: List<WorkerWithDistance> = emptyList(),
    val isError: Boolean = false
)

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

class AiAssistantViewModel(
    private val aiRepository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome_ai",
                isUser = false,
                text = "Hello! I am the KERA LOCAL Service Assistant. Tell me what household or local task you need help with, and I will match you with actual demo professionals near your selected Kerala location, explain indicative ₹ budgets, or help prepare a service request."
            )
        )
    )
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val streamState: StateFlow<AiStreamState> = _streamState.asStateFlow()

    fun sendMessage(
        userText: String,
        customerLocation: CustomerLocation,
        radiusKm: Int,
        nearbyWorkers: List<WorkerWithDistance>
    ) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _streamState.value is AiStreamState.Loading || _streamState.value is AiStreamState.Streaming) {
            return
        }

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        _messages.value = _messages.value + userMsg

        val relevantWorkers = findRelevantWorkers(trimmed, nearbyWorkers)
        val historyText = _messages.value.takeLast(6).joinToString("\n") { msg ->
            if (msg.isUser) "Customer: ${msg.text}" else "Assistant: ${msg.text}"
        }

        viewModelScope.launch {
            _streamState.value = AiStreamState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiRepository.streamGroundedAdvice(
                        userQuery = trimmed,
                        customerLocation = customerLocation,
                        radiusKm = radiusKm,
                        nearbyWorkers = relevantWorkers.ifEmpty { nearbyWorkers.take(12) },
                        conversationContext = historyText
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        _streamState.value = AiStreamState.Streaming(accumulated.toString())
                    }
                }
                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    _messages.value = _messages.value + AiChatMessage(
                        id = "a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = finalText,
                        matchedWorkers = relevantWorkers.take(3)
                    )
                    _streamState.value = AiStreamState.Idle
                } else {
                    _streamState.value = AiStreamState.Error("The AI assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Assistant timed out", e)
                _streamState.value = AiStreamState.Error("Request timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _streamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "AI Assistant is temporarily unavailable. Check network connection."
                )
            }
        }
    }

    fun dismissError() {
        _streamState.value = AiStreamState.Idle
    }

    private fun findRelevantWorkers(query: String, nearbyWorkers: List<WorkerWithDistance>): List<WorkerWithDistance> {
        val tokens = query.lowercase().split(Regex("\\W+")).filter { it.length >= 3 }
        if (tokens.isEmpty()) return nearbyWorkers.take(6)
        val scored = nearbyWorkers.map { item ->
            val w = item.worker
            val text = "${w.name} ${w.profession} ${w.categoryGroup.title} ${w.subcategories.joinToString(" ")} ${w.specialisations.joinToString(" ")}".lowercase()
            val hits = tokens.count { text.contains(it) }
            hits to item
        }.filter { it.first > 0 }
            .sortedWith(compareByDescending<Pair<Int, WorkerWithDistance>> { it.first }.thenBy { it.second.distanceKm })
            .map { it.second }
        return if (scored.isNotEmpty()) scored.take(6) else nearbyWorkers.take(6)
    }

    private companion object {
        const val TAG = "AiAssistantVM"
    }
}
