import unittest, json, threading, http.client
from unittest.mock import patch
from prompt_engineer import core, enhance

class Tests(unittest.TestCase):
    def setUp(self):
        stub = patch.object(core,'ollama')
        self.mock = stub.start()
        self.addCleanup(stub.stop)
        self.mock.side_effect = lambda route,*args: (
            {'models':[{'name':'qwen3:4b'},{'name':'qwen3:8b','remote_host':'remote'}]}
            if route=='tags' else {'message':{'content':'Write a poem.'}})

    def test_languages(self):
        for text in ['కవిత రాయి','kavitha rayi','कविता लिखो','Écris un poème']:
            self.assertEqual(enhance(text),'Write a poem.')
            body = self.mock.call_args.args[1]
            self.assertEqual(json.loads(body['messages'][1]['content'])['idea'],text)
            self.assertFalse(body['stream'])

    def test_models(self):
        self.assertEqual(core.installed(),['qwen3:4b'])
        with self.assertRaises(ValueError):
            enhance('test',model='other:cloud')

    def test_size(self):
        for idea in [' ','x'*5201]:
            with self.assertRaises(ValueError):
                enhance(idea)
        self.mock.assert_not_called()

    def test_api(self):
        with core.ThreadingHTTPServer(('127.0.0.1',0),core.Handler) as server:
            threading.Thread(target=server.serve_forever,daemon=True).start()
            try:
                for origin,status in [({},200),({'Origin':'https://example.org'},403)]:
                    c = http.client.HTTPConnection(*server.server_address)
                    c.request('POST','/generate','{"idea":"poem"}',{'Content-Type':'application/json',**origin})
                    r = c.getresponse()
                    self.assertEqual(r.status,status)
                    if status==200:
                        self.assertEqual(json.loads(r.read())['prompt'],'Write a poem.')
                    c.close()
            finally:
                server.shutdown()

    def test_beginner_website(self):
        for text in ['naku oka website build chesaa prompt evvu', 'Naaku oka website build chese prompt ivvu!', 'నాకు ఒక వెబ్సైట్ కోసం ప్రాంప్ట్ ఇవ్వు']:
            for length in ('Brief','Balanced','Detailed'):
                result = enhance(text,length=length)
                self.assertIn('responsive website',result)
                self.assertIn('Telugu',result)
                self.assertIn('mobile and desktop',result)
                self.assertNotIn('give me a prompt',result.lower())
        self.mock.assert_not_called()

    def test_specific_ideas_bypass_starter(self):
        for text in ['na bakery ki website build chese prompt ivvu', 'website build chese prompt ivvu login vaddu','review my website']:
            enhance(text)
            messages = self.mock.call_args.args[1]['messages']
            self.assertIn('professional prompt engineer',messages[0]['content'])
            self.assertEqual(json.loads(messages[1]['content'])['idea'],text)
