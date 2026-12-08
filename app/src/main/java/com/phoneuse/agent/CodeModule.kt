package com.phoneuse.agent

import android.content.Context
import com.phoneuse.code.CodeWorkspace
import com.phoneuse.code.PythonCodeRunner
import com.phoneuse.i18n.tr
import com.phoneuse.model.ToolSpec
import com.phoneuse.risk.RiskCategory
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonObject

internal class CodeModule(
    context: Context,
    private val gate: UserGate,
) : ToolModule {
    private val app = context.applicationContext
    override val specs: List<ToolSpec> = listOf(
        ToolSpec(
            "preview_html",
            "Render user-requested HTML inside Phone Use's built-in Code Lab preview. Use a complete standalone HTML document. External network requests are blocked in the preview.",
            schema(required = listOf("source"), props = mapOf("source" to prop("string", "Complete HTML document, maximum 180 KB."))),
        ),
        ToolSpec(
            "run_python_preview",
            "Run a user-requested Python script in the bundled Python runtime. Use for Python examples and local HTTP servers. HTTP servers must bind only to 127.0.0.1 or localhost and use a literal port. The app asks the user to confirm execution. Assign the HTTPServer or ThreadingHTTPServer instance to a variable before calling serve_forever; use a literal localhost address. When detected, its page opens in Code Lab.",
            schema(required = listOf("source"), props = mapOf("source" to prop("string", "Python 3 source code, maximum 32 KB."))),
        ),
    )

    override suspend fun run(name: String, args: JsonObject, context: ToolContext): ToolResult {
        return try {
            when (name) {
            "preview_html" -> {
                val source = args.requireStr("source")
                if (source.length > MAX_HTML_CHARS) return fail("HTML exceeds the 180 KB preview limit.")
                if (!source.contains("<html", ignoreCase = true) && !source.contains("<!doctype", ignoreCase = true)) {
                    return fail("Provide a complete HTML document.")
                }
                CodeWorkspace.showHtml(source)
                ok("HTML preview is ready in Code Lab.")
            }
            "run_python_preview" -> {
                val source = args.requireStr("source")
                if (source.length > MAX_PYTHON_CHARS) return fail("Python source exceeds the 32 KB limit.")
                if (!gate.confirm(RiskCategory.SECURITY, tr("Run this Python code locally in Phone Use?", "Executar este código Python localmente no Phone Use?"))) {
                    ToolResult("Python execution cancelled by the user.", null, null, null)
                } else {
                    val result = PythonCodeRunner.run(app, source)
                    if (result.error != null) {
                        CodeWorkspace.showPython(source, result.output + "\n" + result.error, null)
                        fail(result.error)
                    } else {
                        CodeWorkspace.showPython(source, result.output.ifBlank { "Python finished successfully." }, result.url)
                        ok(if (result.url != null) "Python server is running locally. Preview: " + result.url
                        else "Python finished. Output is available in Code Lab.")
                    }
                }
            }
            else -> fail("Unknown code tool.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            fail(e.message ?: "Code execution failed.")
        }
    }

    private fun ok(message: String) = ToolResult(message, null, null, null)
    private fun fail(message: String) = ToolResult("ERROR: $message", null, null, null)

    private companion object {
        const val MAX_HTML_CHARS = 180_000
        const val MAX_PYTHON_CHARS = 32_000
    }
}
