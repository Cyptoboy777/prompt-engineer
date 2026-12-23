package io.prompt.engineer
import android.inputmethodservice.InputMethodService
import android.content.Intent
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.view.View
import android.graphics.Color
import android.text.InputType

class PromptKeyboard: InputMethodService() {
    companion object {
        @Volatile var draft: String? = null
        var until = 0L
    }
    override fun onEvaluateFullscreenMode() = false
    private fun sensitive(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return true
        val variant = type and InputType.TYPE_MASK_VARIATION
        return type == 0 || variant in listOf(16,128,144,224)
    }
    override fun onCreateInputView(): View {
        val root = LinearLayout(this)
        root.setBackgroundColor(Color.rgb(18,33,31))
        root.orientation = LinearLayout.VERTICAL
        fun row(vararg items:String) {
            val bar = LinearLayout(this)
            items.forEach { key ->
                val button = Button(this@PromptKeyboard)
                button.text = key
                button.textSize = if (key.length>1) 12f else 15f
                button.isAllCaps = false
                button.setPadding(0,0,0,0)
                button.setOnClickListener {
                    val ic = currentInputConnection ?: return@setOnClickListener
                    when(key) {
                        "Switch" -> getSystemService(InputMethodManager::class.java).showInputMethodPicker()
                        "⌫" -> if(ic.getSelectedText(0).isNullOrEmpty()) ic.deleteSurroundingTextInCodePoints(1,0) else ic.commitText("",1)
                        "Space" -> ic.commitText(" ",1)
                        "✦ Improve" -> if(!sensitive()) {
                            draft=null
                            startActivity(Intent(this,Main::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                                .putExtra("keyboard",true).putExtra("idea",ic.getSelectedText(0)?.toString()?.take(1800)?:""))
                        } else toast("Unavailable in private fields")
                        "Insert" -> {
                            val text = draft
                            if(!sensitive() && text!=null && android.os.SystemClock.elapsedRealtime()<until) {
                                ic.commitText(text,1)
                                draft=null
                            } else toast("Use Improve to prepare a prompt first")
                        }
                        else -> ic.commitText(key,1)
                    }
                }
                bar.addView(button,LinearLayout.LayoutParams(0,-2,1f))
            }
            root.addView(bar)
        }
        row("✦ Improve","Insert","Switch")
        for (letters in listOf("qwertyuiop","asdfghjkl","zxcvbnm")) row(*letters.map { it.toString() }.toTypedArray())
        row(",", "Space", ".", "⌫")
        return root
    }
    private fun toast(s:String) = Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
}
