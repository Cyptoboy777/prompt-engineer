#!/data/data/com.termux/files/usr/bin/bash
# Run with bash android.sh [setup] inside Termux.
set -euo pipefail
cd "$(dirname "$0")"
export OLLAMA_HOST=127.0.0.1:11434 OLLAMA_NO_CLOUD=1 OLLAMA_NUM_PARALLEL=1 OLLAMA_MAX_LOADED_MODELS=1
if [[ ${1:-} == setup ]]; then
    pkg install -y python ollama
fi
if ! command -v ollama >/dev/null || ! command -v python >/dev/null; then
    echo "Run bash android.sh setup while online first." >&2
    exit 1
fi
pid=
cleanup() {
    if [[ -n $pid ]]; then kill "$pid" 2>/dev/null || true; fi
}
trap cleanup EXIT
if ! ollama list >/dev/null 2>&1; then
    ollama serve >/dev/null 2>&1 &
    pid=$!
    for attempt in {1..30}; do
        if ollama list >/dev/null 2>&1; then break; fi
        sleep 1
    done
fi
if ! ollama list >/dev/null; then echo "Ollama unavailable. Run ollama serve to diagnose."; exit 1; fi
if [[ ${1:-} == setup ]]; then
    ollama pull qwen3:1.7b
elif ! ollama show qwen3:1.7b >/dev/null 2>&1; then
    echo "Model missing. Run bash android.sh setup while online."; exit 1
fi
export PE_MOBILE=1
python -u app.py --port 8765 --no-browser
