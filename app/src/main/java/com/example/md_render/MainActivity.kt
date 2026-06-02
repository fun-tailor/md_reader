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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.md_render.ui.theme.Md_renderTheme
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.foundation.background
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.CompositionLocalProvider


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
                    val fileName = uri.lastPathSegment?.lowercase() ?: ""
                    if (fileName.endsWith(".txt") || intent.type == "text/plain") {
                        viewModel.loadTextFromUri(this, uri)
                    } else {
                        viewModel.loadMarkdownFromUri(this, uri)
                    }
                } else {
                    viewModel.resetState()
                }
            }
            else -> viewModel.resetState()
        }
    }

        private fun isTextFile(uri: Uri): Boolean {
            val fileName = uri.lastPathSegment?.lowercase() ?: ""
            return fileName.endsWith(".txt") || intent.type == "text/plain"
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
        is MarkdownUiState.PlainText -> state.title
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
                modifier = Modifier.shadow(elevation = 2.dp),   // 增加底部阴影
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
                is MarkdownUiState.PlainText -> {
                    PlainTextContent(
                        text = currentState.text,
                        modifier = Modifier.fillMaxSize()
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

@Composable
fun PlainTextContent(text: String, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    // 自定义选中背景淡蓝色（保持系统默认感觉）
    val customSelectionColors = TextSelectionColors(
        handleColor = Color(0xFF2196F3),          // 蓝色拖拽手柄
        backgroundColor = Color(0x4D1A73E8)       // 半透明淡蓝背景
    )
    CompositionLocalProvider(LocalTextSelectionColors provides customSelectionColors) {
        SelectionContainer {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .background(Color.White)      // 确保白色背景
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = text,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = Color(0xFF333333),
                    softWrap = true   // 自动折行
                )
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