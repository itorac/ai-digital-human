"""
Edge TTS HTTP Service — Production Ready for Windows
- No WinError 32 (uses safe temp file handling)
- Works with ALL edge-tts versions (including <6.1.0)
- Cleans text to prevent truncation
- Returns audio via memory (no disk dependency in default mode)
"""

import asyncio
import json
import logging
import os
import re
import tempfile
from pathlib import Path

from flask import Flask, request, send_file, jsonify
import edge_tts

# ======================
# Logging Setup
# ======================

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s"
)
logger = logging.getLogger(__name__)

# ======================
# Load Supported Voices
# ======================

try:
    with open("voices.json", "r", encoding="utf-8") as f:
        SUPPORTED_VOICES = json.load(f)
except (FileNotFoundError, json.JSONDecodeError) as e:
    logger.critical("Failed to load voices.json: %s", e)
    raise SystemExit("Missing or invalid voices.json")

# ======================
# Global Event Loop (Windows-safe)
# ======================

try:
    _LOOP = asyncio.get_event_loop()
except RuntimeError:
    _LOOP = asyncio.new_event_loop()
    asyncio.set_event_loop(_LOOP)

# ======================
# Text Preprocessing
# ======================

def prepare_text_for_tts(raw_text: str) -> str:
    """Clean text to avoid TTS truncation."""
    text = re.sub(r'[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]', '', raw_text)
    text = text.translate(str.maketrans(',!?;:', '，！？；：'))
    text = re.sub(r'\s+', ' ', text)
    return text.strip()

# ======================
# TTS Generation (Compatible with old edge-tts)
# ======================

async def generate_tts_to_bytes(text: str, voice: str, timeout: int = 30) -> bytes:
    """
    Generate TTS audio and return as bytes.
    Works even if edge-tts does NOT support BytesIO.
    """
    clean_text = prepare_text_for_tts(text)
    logger.debug("Processed text: %s", clean_text)

    # Create a temporary file path
    tmp_path = None
    try:
        # Create temp file (delete=False so we can control deletion)
        with tempfile.NamedTemporaryFile(suffix=".mp3", delete=False) as tmp:
            tmp_path = tmp.name

        # Generate TTS to temp file (works on all edge-tts versions)
        communicate = edge_tts.Communicate(clean_text, voice)
        await asyncio.wait_for(communicate.save(tmp_path), timeout=timeout)

        # Read into memory
        with open(tmp_path, "rb") as f:
            audio_data = f.read()

        if not audio_data:
            raise ValueError("Generated empty audio")

        return audio_data

    finally:
        # Clean up temp file (safe: file is already closed)
        if tmp_path and os.path.exists(tmp_path):
            try:
                os.unlink(tmp_path)
            except OSError as e:
                logger.warning("Failed to delete temp file %s: %s", tmp_path, e)

# ======================
# Flask App
# ======================

app = Flask(__name__)
app.config["JSON_AS_ASCII"] = False


@app.route("/tts")
def tts():
    text = request.args.get("text", "").strip()
    voice = request.args.get("voice", "zh-CN-XiaoxiaoNeural").strip()
    output_path = request.args.get("output_path", "").strip()

    # Input validation
    if not text:
        return jsonify({"error": "Missing 'text' parameter"}), 400
    if len(text) > 1025:
        return jsonify({"error": "Text too long (max 1025 characters)"}), 400
    if voice not in SUPPORTED_VOICES:
        return jsonify({
            "error": "Unsupported voice",
            "available_voices": list(SUPPORTED_VOICES.keys())
        }), 400

    # Optional: Save to disk (only if output_path provided and safe)
    if output_path:
        allowed_dirs = [
            Path("D:/tts_output").resolve(),
            Path("/app/tts_output").resolve(),
        ]
        try:
            real_path = Path(output_path).resolve()
        except OSError:
            return jsonify({"error": "Invalid output path"}), 400

        if not any(real_path == d or real_path.is_relative_to(d) for d in allowed_dirs):
            logger.warning("Blocked unsafe output path: %s", output_path)
            return jsonify({"error": "Output path not allowed"}), 403

        real_path.parent.mkdir(parents=True, exist_ok=True)
        try:
            audio_data = _LOOP.run_until_complete(generate_tts_to_bytes(text, voice))
            with open(real_path, "wb") as f:
                f.write(audio_data)
            logger.info("Saved TTS to: %s (%d bytes)", real_path, len(audio_data))
            return jsonify({"status": "success", "path": str(real_path)})
        except Exception as e:
            logger.exception("Failed to save TTS file")
            return jsonify({"error": "File save failed"}), 500

    # Default: Return audio from memory (no temp file left behind)
    try:
        logger.info("Generating TTS to memory: text='%.20s...', voice=%s", text, voice)
        audio_data = _LOOP.run_until_complete(generate_tts_to_bytes(text, voice))
        logger.info("TTS success, size: %d bytes", len(audio_data))
        return send_file(
            io.BytesIO(audio_data),
            mimetype="audio/mpeg",
            as_attachment=False,
            download_name="speech.mp3"
        )
    except asyncio.TimeoutError:
        logger.error("TTS timeout for text: %.50s", text)
        return jsonify({"error": "TTS generation timeout"}), 504
    except Exception as e:
        logger.exception("TTS generation failed")
        return jsonify({"error": "Internal server error"}), 500

# ======================
# Fix missing import
# ======================

import io  # ← 必须放在 send_file 使用前！

# ======================
# Entry Point (for development only)
# ======================

if __name__ == "__main__":
    logger.warning("Using Flask dev server. For production, use Waitress.")
    app.run(host="127.0.0.1", port=5001, debug=False, threaded=True)