package io.prompt.engineer
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File
object Local {
    @Synchronized fun run(file: File, request: String): String =
        Engine(EngineConfig(modelPath=file.absolutePath)).use { engine ->
            engine.initialize()
            engine.createConversation().use { it.sendMessage(request).toString() }
        }
}
