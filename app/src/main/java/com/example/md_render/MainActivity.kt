package com.example.md_render

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.md_render.ui.theme.Md_renderTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    private val viewModel: MarkdownViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 处理初始 Intent
        handleIntent(intent)

        setContent {
            Md_renderTheme {
                MarkdownApp(
                    viewModel = viewModel,
                    onIntentReceived = { intent -> handleIntent(intent) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleIntent(it) }
    }

    private fun handleIntent(intent: Intent) {
        when (intent.action) {
            Intent.ACTION_VIEW -> {
                val uri = intent.data
                if (uri != null) {
                    viewModel.loadMarkdownFromUri(this, uri)
                }
            }
            else -> {
                // 没有文件打开时的默认状态
                viewModel.resetState()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkdownApp(
    viewModel: MarkdownViewModel,
    onIntentReceived: (Intent) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 显示错误消息
    LaunchedEffect(uiState.value) {
        if (uiState.value is MarkdownUiState.Error) {
            val errorState = uiState.value as MarkdownUiState.Error
            snackbarHostState.showSnackbar(
                message = errorState.message,
                duration = SnackbarDuration.Long
            )
        }
    }

    // 在 MarkdownApp 中提取当前标题
    val currentTitle = when (val state = uiState.value) {
        is MarkdownUiState.Success -> state.title
        else -> ""
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
//                title = { Text("Markdown Viewer") }
                title = {
                    if (currentTitle.isNotEmpty()) {
                        Text(
                            text = currentTitle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val currentState = uiState.value) {
                is MarkdownUiState.Idle -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Open a .md file to view its content")
                    }
                }
                is MarkdownUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is MarkdownUiState.Success -> {
                    ComposeWebView(
                        htmlContent = currentState.htmlContent,
                        modifier = Modifier.fillMaxSize(),
                        onPageLoaded = {
                            // 页面加载完成后的回调
                        }
                    )
                }
                is MarkdownUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(currentState.message)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MarkdownAppPreview() {
    Md_renderTheme {
        MarkdownApp(viewModel = MarkdownViewModel())
    }
}