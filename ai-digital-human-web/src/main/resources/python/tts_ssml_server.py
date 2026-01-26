"""
SSML Edge-TTS HTTP Service (REAL-WORLD STABLE)
- Compatible with OLD edge-tts versions
- NEVER reads SSML tags
- Supports break / prosody / express-as
- Windows safe
"""

import asyncio
import logging
import os
import re
import tempfile
import io
from flask import Flask, request, send_file, jsonify
import edge_tts

# ======================
# Logging
# ======================

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s"
)
logger = logging.getLogger("edge-tts-ssml")

# ======================
# Async Event Loop (Windows safe)
# ======================

try:
    LOOP = asyncio.get_event_loop()
except RuntimeError:
    LOOP = asyncio.new_event_loop()
    asyncio.set_event_loop(LOOP)

# ======================
# SSML helpers
# ======================

ILLEGAL_XML_CHARS = re.compile(r'[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]')
VOICE_RE = re.compile(r'<voice\s+name="([^"]+)"', re.IGNORECASE)

def sanitize_ssml(ssml: str) -> str:
    return ILLEGAL_XML_CHARS.sub("", ssml).strip()

def validate_ssml(ssml: str):
    if not ssml:
        raise ValueError("Empty SSML")
    s = ssml.lstrip()
    if not s.startswith("<speak"):
        raise ValueError("SSML must start with <speak>")
    if "</speak>" not in s:
        raise ValueError("SSML must end with </speak>")
    if "<voice" not in s:
        raise ValueError("SSML must include <voice> tag")

def extract_voice(ssml: str) -> str:
    """
    Extract voice name from <voice name="...">
    """
    m = VOICE_RE.search(ssml)
    if not m:
        raise ValueError("Missing <voice name=\"...\">")
    return m.group(1)

def remove_voice_wrapper(ssml: str) -> str:
    """
    Remove <voice> wrapper but keep inner SSML content.
    This avoids old edge-tts reading <voice> tag.
    """
    ssml = re.sub(r'<voice[^>]*>', '', ssml, flags=re.IGNORECASE)
    ssml = re.sub(r'</voice>', '', ssml, flags=re.IGNORECASE)
    return ssml

# ======================
# Core TTS
# ======================

async def synthesize_ssml_to_bytes(ssml: str, timeout: int = 30) -> bytes:
    validate_ssml(ssml)
    ssml = sanitize_ssml(ssml)

    # 🔑 关键步骤
    voice = extract_voice(ssml)
    ssml = remove_voice_wrapper(ssml)

    tmp_path = None
    try:
        with tempfile.NamedTemporaryFile(suffix=".mp3", delete=False) as tmp:
            tmp_path = tmp.name

        # ⚠️ 必须传合法 voice（旧版本硬要求）
        communicate = edge_tts.Communicate(
            text=ssml,
            voice=voice
        )

        await asyncio.wait_for(
            communicate.save(tmp_path),
            timeout=timeout
        )

        with open(tmp_path, "rb") as f:
            audio = f.read()

        if not audio:
            raise RuntimeError("Empty audio generated")

        return audio

    finally:
        if tmp_path and os.path.exists(tmp_path):
            try:
                os.unlink(tmp_path)
            except OSError:
                pass

# ======================
# Flask App
# ======================

app = Flask(__name__)
app.config["JSON_AS_ASCII"] = False


@app.route("/tts/ssml", methods=["POST"])
def tts_ssml():
    """
    POST /tts/ssml
    Body: raw SSML
    """

    # ❌ 禁止 query 里传 voice
    if request.args.get("voice"):
        return jsonify({
            "error": "Define voice INSIDE <voice> tag, not query param"
        }), 400

    ssml = request.get_data(as_text=True)

    try:
        logger.info("SSML request size=%d", len(ssml))

        audio = LOOP.run_until_complete(
            synthesize_ssml_to_bytes(ssml)
        )

        return send_file(
            io.BytesIO(audio),
            mimetype="audio/mpeg",
            as_attachment=False,
            download_name="speech.mp3"
        )

    except asyncio.TimeoutError:
        return jsonify({"error": "TTS timeout"}), 504
    except ValueError as e:
        return jsonify({"error": str(e)}), 400
    except Exception:
        logger.exception("TTS failed")
        return jsonify({"error": "Internal server error"}), 500

# ======================
# Entry
# ======================

if __name__ == "__main__":
    logger.warning("Edge-TTS SSML service starting")
    app.run(host="0.0.0.0", port=5001, threaded=True)
