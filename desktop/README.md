# Prompt Engineer

Turn a multilingual or mixed-language idea into an editable English instruction for another AI. Use the local browser editor, embed the Python function, or call the loopback HTTP API. The editor has no keyword blacklist, topic filter, sign-in, cloud fallback or saved prompt history. The underlying model can still misunderstand, omit details or decline requests. Check the result before using it. Treat model output as untrusted text.

## Run on your PC

1. Install [Python 3.10+](https://www.python.org/downloads/) and [Ollama](https://ollama.com/download). On Windows enable Python on PATH. Open Ollama. On Linux start the service or run `ollama serve` if needed.
2. Extract the ZIP. Windows users can double-click Setup.cmd once to download [Qwen3 4B](https://ollama.com/library/qwen3:4b) (about 2.5 GB) and open the editor. Next time open Start.cmd. Keep the console open. Ctrl+C stops the server.
3. On macOS or Linux run these commands from this folder.

```sh
ollama pull qwen3:4b
python3 app.py
```

After installation you can disconnect the internet. Use a trusted local Ollama installation at 127.0.0.1:11434. Optional alternatives are qwen3:1.7b and qwen3:8b. Pull the desired model and refresh the editor. If memory is tight try 1.7b. Model weights and Ollama are separate downloads with their own licenses. This project includes no trained weights.

Type or paste an idea, select a task and detail level, press Ctrl+Enter or Cmd+Enter, edit and copy. For speech use your device's offline keyboard dictation if supported. The app has no built-in audio capture. Browser extensions, keyboard services and clipboard sync operate independently.

## Python

Run from this folder. Source install with `python -m pip install .` may download build tools. No third-party Python runtime dependencies.

```python
from prompt_engineer import enhance, installed
print(installed())
print(enhance("Na shop ki 3 Telugu captions kavali, emojis vaddu", mode="Writing"))
```

The function is synchronous. Call it off the UI thread. Catch ValueError for invalid inputs or model errors and OSError for connection failures. After installation run `python -m prompt_engineer` to open the editor.

## Local API and Node.js

Start `python app.py --port 8765 --no-browser`. Use GET /models for available models and modes. POST /generate accepts application/json with idea (required, up to 5200 UTF-8 bytes), mode (Auto, Writing, Code, Research, Image, Video), length (Brief, Balanced, Detailed) and model (default qwen3:4b). Returns {"prompt":"..."} or {"error":"..."}. Missing mode and length default to Auto and Balanced.

```js
import { enhance } from './example.mjs'
console.log(await enhance('Naku offline notes app kavali', 'Code'))
```

Use Node 18+ or another native client on the same machine. For web apps call from a trusted local backend. Cross-origin browser requests are blocked. This single-user service has no authentication. Keep it on loopback and do not expose it publicly.

## Contribute

Run `python -m unittest -v` for mock tests. For live verification disconnect from the internet after setup and try the Python example. Check for an English prompt asking for three Telugu captions without emojis. Submit language improvements with anonymized sample inputs, expected constraints and model version. MIT license for the code. Retain the notice in redistributions.

## Try it before installing Ollama

With Python installed, run Start.cmd or python3 app.py. Choose Website · Roman Telugu and generate. This narrow built-in example and a few spelling variants use a curated template, identified by source=starter in the API response. Everything else, including requests with custom details, requires the local model. For example try "Na bakery ki website kavali, WhatsApp orders matrame, online payment vaddu". Check that the English instructions keep WhatsApp orders and exclude payments. The next AI should build the website rather than write another prompt.
