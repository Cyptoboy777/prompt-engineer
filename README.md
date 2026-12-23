# Prompt Engineer

Turn an everyday idea into a professional English prompt on your phone. Type in Telugu, Roman Telugu, Hindi, English or mixed language. Quality varies with language and task. The app runs a small multilingual model and does not guarantee accurate English or faithful translation. Review the result.

## Android • offline

Download **Prompt-Engineer.apk** from [Releases](https://github.com/Cyptoboy777/prompt-engineer/releases). This is a debug-signed test build for **64-bit ARM Android 9+**. The APK includes a 614 MB model. Allow about 2 GB free storage for download, installation and first-run extraction. Low-memory devices may fail. Debug signatures can change between CI builds. No Termux, external server, account or API key is needed. The app has no internet permission.

1. Install the APK. Open Prompt Engineer. First generation extracts the bundled model into private storage.
2. Type your idea or use Speak on Android 12+ with a supported offline recognition service and language pack. Tap the speech language selector for the question language too.
3. Optionally tap **Ask me first**, then answer in your language. Choose the target AI and detail level. Targets change the instructions locally. No message is sent to those services.
4. Generate, edit and copy or share the English prompt. The phone may take time to run inference. Keep the app open.

### Keyboard and other apps

Share plain text into Prompt Engineer or use the Android text selection menu in compatible apps. The optional keyboard is a compact lowercase input panel. Enable it from Keyboard & privacy and select it using your system keyboard switcher. Select text, tap Improve, generate, tap Prepare for Insert, then Insert within two minutes. Switch returns to the keyboard chooser. Keyboard drafts are held in process memory. Use a trusted keyboard for sensitive input. No prompt history is written by the app. Clipboard and sharing leave its private context.

### Developer integration

Use this Android intent with an Activity Result launcher. The editor shows the suggested prompt and returns only after confirmation.

```kotlin
val request = Intent("io.prompt.engineer.EDIT")
    .setPackage("io.prompt.engineer")
    .putExtra(Intent.EXTRA_TEXT, "Na bakery ki website kavali")
launcher.launch(request)
// On RESULT_OK, read result.data?.getStringExtra(Intent.EXTRA_TEXT)
```

See [desktop](desktop) for the separate Ollama PC app, Python SDK and loopback API with a Node example.

### Build and verify

Install JDK 17, Gradle 8.13, Android SDK 36, curl and sha256sum. From the repository root run

```sh
node tests/editor.cjs
(cd desktop && python -m unittest -v)
bash model.sh
gradle :app:assembleDebug
```

The build script downloads the [Qwen3 0.6B LiteRT model](https://huggingface.co/litert-community/Qwen3-0.6B) and verifies its SHA-256. Weights are included in the APK only. CI verifies the APK, tests the editor with a simulated native bridge and runs model inference on a Linux CPU. This does not exercise the Android native runtime. On device enable airplane mode, generate a bakery prompt excluding payments, check constraints and verify Copy, Share, return-to-app, keyboard insertion and microphone denial.

MIT for this project. Bundled Qwen3 and LiteRT-LM are governed by [Apache 2.0](app/src/main/assets/Apache-2.0.txt). See [notices](app/src/main/assets/NOTICE.txt).
