const assert=require('node:assert/strict'),fs=require('fs'),vm=require('vm')
const html=fs.readFileSync('app/src/main/assets/studio.html','utf8')
const form={}
for(const [_,id] of html.matchAll(/id="(\w+)"/g))form[id]={value:'',scrollIntoView(){},focus(){}}
let request='',returned=''
const Phone={generate(value){request=value},sendBack(t){returned=t}}
const ctx={document:{getElementById:id=>form[id],querySelectorAll:()=>Object.values(form)},Phone}
vm.runInNewContext(html.split('<script>')[1].split('</script>')[0],ctx)
form.depth.value='Balanced'
form.lang.value='te-IN'
ctx.initEditor('Na bakery kosam 3 Telugu captions kavali, emojis vaddu',true,false)
form.guide.onclick()
assert.match(request,/Romanized Telugu/)
ctx.completePrompt('Evarikosam?')
assert.equal(form.questions.hidden,false)
form.answers.value='students'
for(const target of ['Universal','ChatGPT','Claude','Gemini','Cursor','Codex']){
 form.target.value=target
 form.go.onclick()
 assert(request.includes(target)&&request.includes('emojis vaddu')&&request.includes('students'))
 assert(!request.includes('undefined'))
 if(target==='Universal') fs.writeFileSync('/tmp/engineer-input.txt',request)
 ctx.completePrompt('Write three captions.')
 assert.equal(form.out.value,'Write three captions.')
}
form.back.onclick()
assert.equal(returned,'Write three captions.')
form.clear.onclick()
assert(form.go.disabled)
ctx.dictated('తెలుగులో చెప్పు')
assert.equal(form.idea.value,'తెలుగులో చెప్పు')
console.log('Editor, targets, clarification, dictation and return bridge passed')
