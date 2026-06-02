package com.example.md_render

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

class MarkdownViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<MarkdownUiState>(MarkdownUiState.Idle)
    val uiState: StateFlow<MarkdownUiState> = _uiState.asStateFlow()

    // 新增提取函数
    private fun extractTitle(markdown: String): String {
        markdown.lines().forEach { line ->
            val trimmed = line.trimStart()
            if (trimmed.startsWith("# ") && !trimmed.startsWith("## ")) {
                return trimmed.removePrefix("# ").trim()
            }
        }
        return ""
    }

    fun loadMarkdownFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = MarkdownUiState.Loading

            try {
                val markdownContent = readFileContent(context, uri)
                val title = extractTitle(markdownContent)
                val htmlContent = MarkdownParser().parseToHtml(markdownContent)
                _uiState.value = MarkdownUiState.Success(htmlContent, title)
            } catch (e: Exception) {
                _uiState.value = MarkdownUiState.Error("Error loading file: ${e.message}")
            }
        }
    }

    fun resetState() {
        _uiState.value = MarkdownUiState.Idle
    }

    private fun readFileContent(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                val content = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    content.append(line).append("\n")
                }
                content.toString()
            }
        } ?: throw IllegalStateException("Could not read file content")
    }

    // txt
    fun loadTextFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = MarkdownUiState.Loading
            try {
                val textContent = readFileContent(context, uri)
                val rawName  = uri.lastPathSegment ?: "unknown"
                // 去除扩展名（如 "readme.txt" → "readme"）
                val fileName = rawName.substringBeforeLast('.')
                _uiState.value = MarkdownUiState.PlainText(textContent, fileName)
                _uiState.value = MarkdownUiState.PlainText(textContent, fileName)
            } catch (e: Exception) {
                _uiState.value = MarkdownUiState.Error("Error loading file: ${e.message}")
            }
        }
    }

}

sealed class MarkdownUiState {
    object Idle : MarkdownUiState()
    object Loading : MarkdownUiState()
    data class Success(val htmlContent: String, val title: String) : MarkdownUiState()
    data class PlainText(val text: String, val title: String) : MarkdownUiState()  // txt
    data class Error(val message: String) : MarkdownUiState()
}