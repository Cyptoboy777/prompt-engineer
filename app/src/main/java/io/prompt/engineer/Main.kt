package io.prompt.engineer

import android.app.Activity
import android.content.*
import android.os.*
import android.graphics.Color
import android.speech.*
import android.webkit.*
import android.view.*
import android.widget.Toast
import java.io.File
import java.util.concurrent.Executors
import org.json.JSONObject

class Main: Activity(), RecognitionListener {
    private lateinit var web: WebView
    private var recognizer: SpeechRecognizer?=null
    private var language="te-IN"
    private val keyboard by lazy { intent.getBooleanExtra("keyboard",false) }
    private val replace by lazy { intent.action=="io.prompt.engineer.EDIT" ||
        (intent.action==Intent.ACTION_PROCESS_TEXT && !intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY,true)) }
    companion object {
        private val worker=Executors.newSingleThreadExecutor()
    }
    private fun js(code:String) = runOnUiThread {
        if (!isDestroyed && !isFinishing) web.evaluateJavascript(code,null)
    }
    private fun quote(t:String)=JSONObject.quote(t)
    private fun status(text:String)=js("note("+quote(text)+")")
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        web=WebView(this)
        web.setBackgroundColor(Color.rgb(17,27,26))
        web.setOnApplyWindowInsetsListener { v,i ->
            if (Build.VERSION.SDK_INT>=30) {
                val bars=i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime() or WindowInsets.Type.displayCutout())
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom)
            }
            i
        }
        setContentView(web)
        web.settings.apply {
            javaScriptEnabled=true
            allowContentAccess=false
            allowFileAccess=false
            blockNetworkLoads=true
            domStorageEnabled=false
        }
        web.webViewClient=object: WebViewClient(){
            override fun shouldOverrideUrlLoading(v:WebView,r:WebResourceRequest)=true
            override fun onPageFinished(v:WebView,url:String){
                val text = (intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
                    ?:intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?:intent.getCharSequenceExtra("idea"))?.toString().orEmpty()
                js("initEditor("+quote(text.take(1800))+",$keyboard,$replace)")
            }
        }
        web.addJavascriptInterface(Bridge(),"Phone")
        web.loadDataWithBaseURL("https://prompt.invalid/",assets.open("studio.html").bufferedReader().use{it.readText()},"text/html","utf-8",null)
    }
    inner class Bridge {
        @JavascriptInterface fun generate(request:String) {
            if(request.length>7000) {js("failed('Shorten your idea and retry.')"); return}
            worker.execute {
                try {
                    val model=File(filesDir,"qwen-04.litertlm")
                    if (!model.exists()) {
                        status("Preparing the offline model…")
                        val temp=File(filesDir,"model.tmp")
                        assets.open("qwen.litertlm").use{ src -> temp.outputStream().use{ dst -> src.copyTo(dst,1024*1024) } }
                        check(temp.renameTo(model))
                    }
                    status("Writing on your phone…")
                    val result=Local.run(model,request).substringAfterLast("</think>").trim()
                    check(result.isNotBlank() && !result.contains("<think>"))
                    js("completePrompt("+quote(result)+")")
                } catch(e:Throwable) {
                    js("failed('Local AI could not finish. Check free storage and memory, then try a shorter idea. ("+e.javaClass.simpleName+")')")
                }
            }
        }
        @JavascriptInterface fun copy(t:String)=runOnUiThread {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Prompt",t))
            status("Copied • Paste into your AI app")
        }
        @JavascriptInterface fun share(t:String)=runOnUiThread {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,t),"Share prompt"))
        }
        @JavascriptInterface fun sendBack(t:String)=runOnUiThread {
            if(keyboard){
                PromptKeyboard.until=SystemClock.elapsedRealtime()+120000
                PromptKeyboard.draft=t
                Toast.makeText(this@Main,"Tap Insert in Prompt Engineer keyboard",Toast.LENGTH_LONG).show()
            } else if(replace) setResult(RESULT_OK,Intent().putExtra(Intent.EXTRA_PROCESS_TEXT,t).putExtra(Intent.EXTRA_TEXT,t))
            finish()
        }
        @JavascriptInterface fun settings()=runOnUiThread {
            startActivity(Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        @JavascriptInterface fun voice(lang:String)=runOnUiThread {
            language=lang
            if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0)
                requestPermissions(arrayOf(android.Manifest.permission.RECORD_AUDIO),1)
            else listen()
        }
    }
    override fun onRequestPermissionsResult(code:Int,p:Array<out String>,r:IntArray){
        super.onRequestPermissionsResult(code,p,r)
        if(code==1 && r.firstOrNull()==0) listen() else status("Microphone permission is off. You can type instead.")
    }
    private fun listen(){
        try {
            if(Build.VERSION.SDK_INT<31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){
                status("On-device speech unavailable. Use typed input.");return
            }
            recognizer?.destroy()
            recognizer=SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
            recognizer?.setRecognitionListener(this)
            recognizer?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE,language)
                .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM))
            status("Starting microphone…")
        } catch(e:Exception){ status("Offline speech unavailable for this language.") }
    }
    override fun onReadyForSpeech(params:Bundle?)=status("Listening…")
    override fun onBeginningOfSpeech()=status("Listening…")
    override fun onEndOfSpeech()=status("Recognizing offline…")
    override fun onResults(data:Bundle?){
        val text=data?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        js("dictated("+quote(text)+")")
    }
    override fun onError(code:Int)=status("Speech failed ($code). Check your offline language pack or type.")
    override fun onPartialResults(b:Bundle?) {}
    override fun onBufferReceived(b:ByteArray?) {}
    override fun onRmsChanged(r:Float) {}
    override fun onEvent(n:Int,b:Bundle?) {}
    override fun onStop(){ recognizer?.cancel();super.onStop() }
    override fun onDestroy(){ recognizer?.destroy();web.destroy();super.onDestroy() }
}
