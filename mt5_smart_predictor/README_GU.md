# MT5 Smart Predictor — Starter Project

આ પ્રથમ MVP source package છે; આ હજી compiled/installable APK નથી. Android APK બનાવવા Android Studio/Android SDK જરૂરી છે.

## આર્કિટેક્ચર
- MT5 EA (`mql5/SmartPredictorConnector.mq5`) દરેક attached chart પરથી બંધ થયેલી candle ના EMA(9), EMA(21), RSI(14), ATR(14) અને close price વાંચે છે.
- EA એ જ Windows PC પર `bridge/server.py` ને HTTP POST કરે છે.
- Android app એ Windows PC ના LAN IP પર `/signals` poll કરે છે.
- BUY: EMA9 > EMA21 અને RSI 50–68. SELL: EMA9 < EMA21 અને RSI 32–50. SL = 1.5 ATR; TP1–TP4 = 1,2,3,4 ATR.

## Windows PC પર સેટઅપ
1. Python 3 install કરો.
2. `bridge` folder માં terminal ખોલી `python server.py` ચલાવો.
3. Windows Firewall માં Python ને Private network પર જ allow કરો.
4. MT5 → Tools → Options → Expert Advisors → “Allow WebRequest for listed URL” enable કરો અને `http://127.0.0.1:8765` ઉમેરો.
5. MetaEditor માં `mql5/SmartPredictorConnector.mq5` ખોલી Compile કરો.
6. EA ને દરેક ઇચ્છિત symbol/timeframe chart પર attach કરો (ઉદાહરણ XAUUSD M5, EURUSD M5, GBPUSD M5). Algo Trading enable કરો.
7. MT5 માં symbol નામ suffix/prefix સાથે હોય તો EA chart નું exact symbol નામ આપમેળે વાપરે છે.
8. Windows માં `ipconfig` થી IPv4 address જુઓ.

## Android app build
1. `android` folder ને Android Studio માં Open કરો.
2. Gradle sync પૂર્ણ થવા દો અને SDK 35 install કરો.
3. Build → Build APK(s) પસંદ કરો.
4. APK install કર્યા પછી PC અને phone એક જ Wi-Fi/LAN પર રાખો.
5. App માં `http://WINDOWS-IP:8765` નાખી Connect કરો.

## મહત્વપૂર્ણ
- MT5 account password/API key અહીં કે app માં નાખવાની જરૂર નથી. EA MT5 terminal માંથી market data જ વાંચે છે.
- આ build order placement કરતું નથી; માત્ર indicative analysis બતાવે છે.
- EMA/RSI/ATR નિયમો illustrative baseline છે, profit guarantee નથી. પહેલાં demo account પર forward-test કરો.
- Android cleartext HTTP local LAN prototype માટે છે; અજાણ્યા/public Wi-Fi પર ન વાપરો. Production માટે authenticated HTTPS backend જરૂરી છે.
- MT5 WebRequest માટે URL allowlist કરવી જરૂરી છે. Python bridge અને MT5 terminal એક જ Windows PC પર ચાલવા જોઈએ.
