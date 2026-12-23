"""CI: real model smoke test. Review semantic correctness in the build log."""
import litert_lm
from pathlib import Path
request=Path('/tmp/engineer-input.txt').read_text()
with litert_lm.Engine('app/src/main/assets/qwen.litertlm') as engine:
    with engine.create_conversation() as conversation:
        response=str(conversation.send_message(request)).strip()
        print("MODEL SAMPLE", response[:1800])
        assert response
