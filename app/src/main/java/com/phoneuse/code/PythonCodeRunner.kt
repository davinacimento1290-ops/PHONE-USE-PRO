package com.phoneuse.code

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PythonRunResult(val output: String, val url: String?, val error: String?)

object PythonCodeRunner {
    private val lock = Any()

    suspend fun run(context: Context, source: String): PythonRunResult = withContext(Dispatchers.IO) {
        require(source.isNotBlank()) { "Python code is empty." }
        require(source.length <= 32_000) { "Python code is too large (32 KB maximum)." }
        val json = synchronized(lock) {
            if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext))
            Python.getInstance().getModule("phoneuse_runtime").callAttr("run", source).toString()
        }
        val result = JSONObject(json)
        PythonRunResult(
            output = result.optString("output"),
            url = result.optString("url").takeIf { it.isNotBlank() && it != "null" },
            error = result.optString("error").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    suspend fun stop(context: Context) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            if (Python.isStarted()) Python.getInstance().getModule("phoneuse_runtime").callAttr("stop")
        }
    }
}
