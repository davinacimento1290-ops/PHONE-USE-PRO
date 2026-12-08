package com.phoneuse.ui.code

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.phoneuse.code.CodePreviewState
import com.phoneuse.code.CodeWorkspace
import com.phoneuse.code.PythonCodeRunner
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream

@Composable
fun CodeLabScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state by CodeWorkspace.state.collectAsState()
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableStateOf("HTML") }
    var python by rememberSaveable { mutableStateOf("") }
    var html by rememberSaveable { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.revision, state.mode) {
        if (state.revision > 0L) {
            tab = state.mode
            if (state.pythonSource.isNotBlank()) python = state.pythonSource
            if (state.htmlSource.isNotBlank()) html = state.htmlSource
        }
    }
    BackHandler(onBack = onBack)
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack) { Text("Voltar") }
            Text("Code Lab", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text("LOCAL", color = MaterialTheme.colorScheme.primary)
        }
        Row {
            TextButton(onClick = { tab = "HTML" }) { Text(if (tab == "HTML") "● HTML" else "HTML") }
            TextButton(onClick = { tab = "PYTHON" }) { Text(if (tab == "PYTHON") "● Python" else "Python") }
        }
        Text(if (tab == "HTML") "Prévia HTML/CSS/JS interna; rede externa bloqueada." else "Python local; servidores HTTP somente em localhost.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = if (tab == "HTML") html else python,
            onValueChange = { if (tab == "HTML") html = it else python = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp, max = 230.dp),
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            label = { Text(if (tab == "HTML") "HTML" else "Python 3") },
            minLines = 6,
            maxLines = 10,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(enabled = !running, onClick = {
                error = null
                if (tab == "HTML") CodeWorkspace.showHtml(html)
                else {
                    running = true
                    scope.launch {
                        try {
                            val result = PythonCodeRunner.run(context, python)
                            error = result.error
                            CodeWorkspace.showPython(python, result.output.ifBlank { result.error ?: "Python concluído." }, result.url)
                        } catch (e: Exception) {
                            error = e.message ?: "Falha ao executar Python."
                        } finally {
                            running = false
                        }
                    }
                }
            }) {
                if (running) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(if (tab == "HTML") "Pré-visualizar" else "Executar Python")
            }
            if (state.url != null) TextButton(onClick = {
                scope.launch {
                    PythonCodeRunner.stop(context)
                    CodeWorkspace.showPython(python, "Servidor local parado.", null)
                }
            }) { Text("Parar servidor") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.output.isNotBlank()) {
            Text("Console", style = MaterialTheme.typography.titleSmall)
            Card(Modifier.fillMaxWidth()) { Text(state.output, Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)) }
        }
        Text(state.title, style = MaterialTheme.typography.titleSmall)
        Card(Modifier.fillMaxWidth().weight(1f)) {
            if (state.html.isBlank() && state.url == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("A prévia aparecerá aqui.") }
            } else PreviewWebView(state, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun PreviewWebView(state: CodePreviewState, modifier: Modifier = Modifier) {
    var view: WebView? by remember { mutableStateOf(null) }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                settings.safeBrowsingEnabled = true
                webViewClient = object : WebViewClient() {
                    private fun local(host: String?) = host == "127.0.0.1" || host == "localhost" || host == "phoneuse.local"
                    override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest) = !local(r.url.host)
                    override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest): WebResourceResponse? {
                        if (local(r.url.host)) return null
                        return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                    }
                }
                tag = -1L
                view = this
            }
        },
        update = { web ->
            if (web.tag != state.revision) {
                web.tag = state.revision
                val url = state.url
                if (url != null && (url.startsWith("http://127.0.0.1:") || url.startsWith("http://localhost:"))) web.loadUrl(url)
                else if (state.html.isNotBlank()) web.loadDataWithBaseURL("https://phoneuse.local/", state.html, "text/html", "UTF-8", null)
            }
        },
    )
    DisposableEffect(Unit) {
        onDispose { view?.stopLoading(); view?.destroy(); view = null }
    }
}
