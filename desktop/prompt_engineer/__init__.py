from .core import generate, installed, MODELS

def enhance(idea: str, *, mode='Auto', length='Balanced', model=MODELS[0]) -> str:
    """Rewrite an idea with local Ollama. No UI or Prompt Engineer server required."""
    return generate(dict(idea=idea,mode=mode,length=length,model=model))['prompt']
