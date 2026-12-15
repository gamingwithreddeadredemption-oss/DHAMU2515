// Attach to each symbol/timeframe chart you want to monitor.
// In MT5: Tools > Options > Expert Advisors > Allow WebRequest for:
// http://127.0.0.1:8765
#property strict
input string BridgeURL = "http://127.0.0.1:8765/mt5";
input int FastEMA = 9;
input int SlowEMA = 21;
input int RSIPeriod = 14;
input int ATRPeriod = 14;
input int SendEverySeconds = 5;
int hFast, hSlow, hRSI, hATR;
datetime lastSend=0;

int OnInit(){
 hFast=iMA(_Symbol,_Period,FastEMA,0,MODE_EMA,PRICE_CLOSE);
 hSlow=iMA(_Symbol,_Period,SlowEMA,0,MODE_EMA,PRICE_CLOSE);
 hRSI=iRSI(_Symbol,_Period,RSIPeriod,PRICE_CLOSE);
 hATR=iATR(_Symbol,_Period,ATRPeriod);
 if(hFast==INVALID_HANDLE||hSlow==INVALID_HANDLE||hRSI==INVALID_HANDLE||hATR==INVALID_HANDLE) return INIT_FAILED;
 EventSetTimer(MathMax(1,SendEverySeconds)); return INIT_SUCCEEDED;
}
void OnDeinit(const int reason){ EventKillTimer(); IndicatorRelease(hFast); IndicatorRelease(hSlow); IndicatorRelease(hRSI); IndicatorRelease(hATR); }
void OnTimer(){
 if(TimeCurrent()==lastSend) return;
 double a[1],b[1],r[1],t[1];
 if(CopyBuffer(hFast,0,1,1,a)!=1||CopyBuffer(hSlow,0,1,1,b)!=1||CopyBuffer(hRSI,0,1,1,r)!=1||CopyBuffer(hATR,0,1,1,t)!=1) return;
 double closePrice=iClose(_Symbol,_Period,1); if(closePrice<=0||t[0]<=0) return;
 string tf=EnumToString(_Period); StringReplace(tf,"PERIOD_","");
 int digits=(int)SymbolInfoInteger(_Symbol,SYMBOL_DIGITS);
 string payload=StringFormat("{\"symbol\":\"%s\",\"timeframe\":\"%s\",\"price\":%s,\"ema_fast\":%s,\"ema_slow\":%s,\"rsi\":%s,\"atr\":%s}",
   _Symbol,tf,DoubleToString(closePrice,digits),DoubleToString(a[0],digits+2),DoubleToString(b[0],digits+2),DoubleToString(r[0],2),DoubleToString(t[0],digits+2));
 char data[],result[]; StringToCharArray(payload,data,0,WHOLE_ARRAY,CP_UTF8); ArrayResize(data,ArraySize(data)-1);
 string headers="Content-Type: application/json\r\n"; char response[]; string responseHeaders;
 ResetLastError(); int code=WebRequest("POST",BridgeURL,headers,3000,data,response,responseHeaders);
 if(code==-1) Print("Smart Predictor WebRequest failed: ",GetLastError(),". Check allowed URL and bridge server.");
 else if(code==200) lastSend=TimeCurrent();
}
