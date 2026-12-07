"""Loopback-only Python runner used by Phone Use Code Lab."""
import ast
import contextlib
import http.server
import io
import json
import threading
import traceback
import time

_ALLOWED_IMPORTS = {
    "http.server", "socketserver", "json", "html", "time", "datetime",
    "math", "random", "re", "collections", "string", "urllib.parse",
}
_FORBIDDEN_CALLS = {
    "open", "eval", "exec", "compile", "__import__", "input", "breakpoint",
    "getattr", "setattr", "delattr", "globals", "locals", "vars",
    "system", "popen", "remove", "unlink", "rmdir", "chmod", "fork",
    "spawn", "execv", "execvp", "execve",
}
_BLOCKED_ATTRIBUTES = {
    "os", "sys", "socket", "subprocess", "shutil", "pathlib", "ctypes",
    "importlib", "builtins", "__builtins__",
}
_servers = []
_active_thread = None


def _name(node):
    if isinstance(node, ast.Name):
        return node.id
    if isinstance(node, ast.Attribute):
        return _name(node.value) + "." + node.attr
    return ""


def _validate(source):
    tree = ast.parse(source, filename="<phone-use-python>", mode="exec")
    server_names = {"HTTPServer", "ThreadingHTTPServer"}
    for node in ast.walk(tree):
        if isinstance(node, ast.Import):
            for alias in node.names:
                if alias.name not in _ALLOWED_IMPORTS:
                    raise ValueError("Import not permitted in the local preview: " + alias.name)
        elif isinstance(node, ast.ImportFrom):
            if node.module not in _ALLOWED_IMPORTS:
                raise ValueError("Import not permitted in the local preview: " + str(node.module))
        elif isinstance(node, ast.Call):
            if isinstance(node.func, ast.Name) and node.func.id in _FORBIDDEN_CALLS:
                raise ValueError("This operation is not available in the local preview: " + node.func.id)
            if _name(node.func).split(".")[-1] in server_names:
                if not node.args or not isinstance(node.args[0], ast.Tuple) or len(node.args[0].elts) < 2:
                    raise ValueError("HTTP server address must be a literal ('127.0.0.1', port) tuple.")
                host, port = node.args[0].elts[:2]
                if not isinstance(host, ast.Constant) or host.value not in ("127.0.0.1", "localhost"):
                    raise ValueError("For safety, Python preview servers must bind to 127.0.0.1 or localhost.")
                if not isinstance(port, ast.Constant) or not isinstance(port.value, int) or not (port.value == 0 or 1024 <= port.value <= 65535):
                    raise ValueError("Use a literal local port between 1024 and 65535, or 0 for an automatic port.")
        elif isinstance(node, ast.Attribute):
            if node.attr.startswith("__") or node.attr in _BLOCKED_ATTRIBUTES:
                raise ValueError("Restricted module or dunder attribute access is disabled in Code Lab.")
        elif isinstance(node, ast.Name):
            if node.id.startswith("__") and node.id != "__name__":
                raise ValueError("Dunder names are disabled in Code Lab.")
        elif isinstance(node, ast.While):
            raise ValueError("Explicit while loops are disabled to keep the preview responsive.")


def stop():
    global _servers, _active_thread
    for server in list(_servers):
        try:
            server.shutdown()
            server.server_close()
        except Exception:
            pass
    _servers = []
    _active_thread = None


def run(source):
    global _servers, _active_thread
    stop()
    _validate(source)
    output = io.StringIO()
    namespace = {"__name__": "__main__"}

    errors = []

    def execute():
        try:
            with contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
                exec(compile(source, "<phone-use-python>", "exec"), namespace, namespace)
        except Exception:
            errors.append(traceback.format_exc())

    worker = threading.Thread(target=execute, name="PhoneUsePython", daemon=True)
    _active_thread = worker
    worker.start()
    worker.join(1.5)

    for _ in range(15):
        for value in list(namespace.values()):
            if isinstance(value, http.server.HTTPServer) and value not in _servers:
                _servers.append(value)
        if _servers or not worker.is_alive():
            break
        time.sleep(0.1)

    url = None
    if _servers:
        url = "http://127.0.0.1:" + str(_servers[-1].server_address[1]) + "/"
    elif worker.is_alive():
        return json.dumps({
            "output": output.getvalue(),
            "url": None,
            "error": "Python did not finish within 3 seconds and no local HTTP server was detected.",
        })
    return json.dumps({
        "output": output.getvalue(),
        "url": url,
        "error": errors[0] if errors else None,
    })
