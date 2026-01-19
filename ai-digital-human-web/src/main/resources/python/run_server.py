# run_server.py
from waitress import serve
from tts_server import app

if __name__ == "__main__":
    print("🚀 Starting Production TTS Server on http://127.0.0.1:5001")
    serve(
        app,
        host="127.0.0.1",
        port=5001,
        threads=8,
        cleanup_interval=30
    )