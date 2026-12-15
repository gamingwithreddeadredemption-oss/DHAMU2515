#!/usr/bin/env python3
"""Local bridge between an MT5 EA and the Android companion app. No broker credentials used."""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json, threading, time

lock = threading.Lock()
latest = {}

class Handler(BaseHTTPRequestHandler):
    def _send(self, code, obj):
        data = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header('Content-Type', 'application/json; charset=utf-8')
        self.send_header('Access-Control-Allow-Origin', '*')
        self.send_header('Content-Length', str(len(data)))
        self.end_headers(); self.wfile.write(data)
    def do_POST(self):
        if self.path != '/mt5': return self._send(404, {'error':'not found'})
        try:
            body = self.rfile.read(int(self.headers.get('Content-Length','0')))
            item = json.loads(body)
            symbol = str(item['symbol']); tf = str(item['timeframe'])
            price = float(item['price']); fast = float(item['ema_fast']); slow = float(item['ema_slow'])
            rsi = float(item['rsi']); atr = float(item['atr'])
            if atr <= 0 or price <= 0: raise ValueError('invalid price/ATR')
            direction = 'WAIT'; reason = 'No clear EMA/RSI confirmation'
            # Conservative educational example, not a predictive guarantee.
            if fast > slow and 50 <= rsi <= 68:
                direction, reason = 'BUY', 'EMA fast above slow; RSI confirms upward momentum'
            elif fast < slow and 32 <= rsi < 50:
                direction, reason = 'SELL', 'EMA fast below slow; RSI confirms downward momentum'
            entry = price
            if direction == 'BUY': sl, sign = entry - 1.5*atr, 1
            elif direction == 'SELL': sl, sign = entry + 1.5*atr, -1
            else: sl, sign = None, 0
            tps = [round(entry + sign*atr*x, 6) for x in (1,2,3,4)] if sign else []
            out = {'symbol':symbol,'timeframe':tf,'price':price,'signal':direction,'entry':round(entry,6) if sign else None,
                   'sl':round(sl,6) if sign else None,'tps':tps,'rsi':round(rsi,2),'ema_fast':fast,'ema_slow':slow,
                   'atr':atr,'reason':reason,'updated':int(time.time())}
            with lock: latest[symbol+'|'+tf] = out
            self._send(200, {'ok':True})
        except Exception as e: self._send(400, {'error':str(e)})
    def do_GET(self):
        if self.path == '/signals':
            with lock: values = sorted(latest.values(), key=lambda x:(x['symbol'],x['timeframe']))
            self._send(200, {'signals':values,'server_time':int(time.time())})
        elif self.path == '/health': self._send(200, {'ok':True,'service':'MT5 Smart Predictor bridge'})
        else: self._send(404, {'error':'not found'})
    def log_message(self, *_): pass

if __name__ == '__main__':
    print('MT5 Smart Predictor bridge listening on 0.0.0.0:8765')
    print('Keep this window open. Allow Python through Windows Firewall on Private networks only.')
    ThreadingHTTPServer(('0.0.0.0',8765), Handler).serve_forever()
