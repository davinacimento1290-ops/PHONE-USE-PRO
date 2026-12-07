package com.phoneuse.code

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CodePreviewState(
    val revision: Long = 0L,
    val mode: String = "HTML",
    val html: String = "",
    val url: String? = null,
    val pythonSource: String = "",
    val htmlSource: String = "",
    val output: String = "",
    val title: String = "Preview",
)

object CodeWorkspace {
    private val mutable = MutableStateFlow(CodePreviewState())
    val state = mutable.asStateFlow()

    @Synchronized
    fun showHtml(source: String, title: String = "HTML preview", output: String = "HTML preview ready.") {
        mutable.value = mutable.value.copy(
            revision = mutable.value.revision + 1,
            mode = "HTML",
            html = source,
            url = null,
            htmlSource = source,
            output = output,
            title = title,
        )
    }

    @Synchronized
    fun showPython(source: String, output: String, url: String?) {
        mutable.value = mutable.value.copy(
            revision = mutable.value.revision + 1,
            mode = "PYTHON",
            html = "",
            url = url,
            pythonSource = source,
            output = output,
            title = if (url != null) "Python · HTTP preview" else "Python console",
        )
    }
}
