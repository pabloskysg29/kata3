from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import time

data = {
    "results": [
        {
            "gender": "female",
            "name": {"first": "Ana", "last": "Ruiz"},
            "dob": {"age": 17}
        },
        {
            "gender": "female",
            "name": {"first": "Lucía", "last": "Martín"},
            "dob": {"age": 24}
        },
        {
            "gender": "male",
            "name": {"first": "John", "last": "Smith"},
            "dob": {"age": 45}
        },
        {
            "gender": "female",
            "name": {"first": "Mary", "last": "Brown"},
            "dob": {"age": 60}
        }
    ]
}


class Handler(BaseHTTPRequestHandler):

    def do_GET(self):
        status = 200
        body = json.dumps(data, ensure_ascii=False)

        if self.path == "/error":
            status = 503
            body = "{}"
        elif self.path == "/invalid":
            body = "{invalid json"
        elif self.path == "/slow":
            time.sleep(8)
        elif self.path != "/users":
            status = 404
            body = "{}"

        content = body.encode("utf-8")

        self.send_response(status)
        self.send_header("Content-Type",
                         "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(content)))
        self.end_headers()

        try:
            self.wfile.write(content)
        except (BrokenPipeError, ConnectionResetError):
            pass


print("Test server running on port 8765")
ThreadingHTTPServer(("127.0.0.1", 8765), Handler).serve_forever()