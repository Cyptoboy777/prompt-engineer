# Prompt Engineer on mobile

## Android • independent local generation

Install [Termux from F-Droid](https://f-droid.org/packages/com.termux/). Save Prompt-Engineer-v0.3.zip in the phone's Download folder. These commands need Termux storage access to read that ZIP. Grant access when prompted by the first command. Alternatively transfer the extracted project folder into Termux home yourself.

Run once in Termux while online, one line at a time.

    termux-setup-storage
    pkg update
    pkg install -y unzip
    mkdir -p ~/pe03
    unzip ~/storage/downloads/Prompt-Engineer-v0.3.zip -d ~/pe03
    cd ~/pe03/Prompt-Engineer
    bash android.sh setup

Wait for the local URL, then open http://127.0.0.1:8765 in the same phone's browser. Type your idea and tap Generate prompt. Copy the output or tap Share on supported browsers. Keep Termux running. The server is accessible only on this device.

Later, even in airplane mode, run this command in Termux and open the same URL.

    cd ~/pe03/Prompt-Engineer && bash android.sh

Ctrl+C stops the app and the Ollama process it started. The Android launcher prefers Qwen3 1.7B, limits input to 2,000 UTF-8 bytes and uses a smaller context. Short requests work best. Speed and language quality depend on the device and model. If Android stops the process, close other apps and restart. If your architecture has no Ollama package or memory is insufficient, try the alternative below. No Android APK is bundled.

## iPhone or Android • use the instructions in a separate app

Install [PocketPal AI](https://github.com/a-ghorbani/pocketpal-ai) using its store links. Download and load a multilingual instruction-tuned model that fits the phone. Copy the contents of Mobile-Instructions.txt into a new chat, add a blank line and your idea below it, and send together. Copy the resulting English prompt into your preferred AI. This uses PocketPal's interface and model. It does not install Prompt Engineer on iOS.

## Offline check

Disconnect after installation and try “Na bakery kosam 3 Telugu captions kavali, emojis vaddu”. Look for an English instruction asking for three Telugu captions without emojis. This custom example requires real inference. The built-in generic website example uses a template and cannot verify the model.
