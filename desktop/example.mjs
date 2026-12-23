// Node 18+ on the same computer. Run python app.py --port 8765 --no-browser first.
export async function enhance(idea, mode='Auto', length='Balanced', model='qwen3:4b'){
  const response = await fetch('http://127.0.0.1:8765/generate', {
    method:'POST', headers:{'Content-Type':'application/json'},
    body:JSON.stringify({idea,mode,length,model})
  })
  const data = await response.json()
  if (!response.ok) throw new Error(data.error)
  return data.prompt
}
