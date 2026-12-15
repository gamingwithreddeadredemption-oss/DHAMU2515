package com.example.mt5predictor

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var host: EditText
    private lateinit var cards: LinearLayout
    private val poll = object : Runnable { override fun run() { refresh(); handler.postDelayed(this, 5000) } }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,28,24,20); setBackgroundColor(0xFF101820.toInt()) }
        root.addView(TextView(this).apply { text="MT5 SMART PREDICTOR"; textSize=23f; setTextColor(0xFFFFFFFF.toInt()); setTypeface(null,Typeface.BOLD) })
        root.addView(TextView(this).apply { text="OCTAFX • GOLD & FOREX"; textSize=12f; setTextColor(0xFF9FB3C8.toInt()); setPadding(0,6,0,16) })
        host=EditText(this).apply { setSingleLine(); hint="Windows PC IP, e.g. 192.168.1.5"; setTextColor(-1); setHintTextColor(0xFF9FB3C8.toInt()); setText("http://192.168.1.5:8765") }
        root.addView(host)
        val btn=Button(this).apply { text="CONNECT / REFRESH"; setOnClickListener { refresh() } }; root.addView(btn)
        status=TextView(this).apply { text="Waiting for MT5 connector…"; setTextColor(0xFFFFC857.toInt()); setPadding(0,12,0,12) }; root.addView(status)
        val scroll=ScrollView(this); cards=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }; scroll.addView(cards); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root); handler.post(poll)
    }
    private fun refresh() {
        val base=host.text.toString().trim().trimEnd('/')
        thread { try {
            val c=URL("$base/signals").openConnection() as HttpURLConnection; c.connectTimeout=2500; c.readTimeout=2500
            val body=c.inputStream.bufferedReader().use { it.readText() }; c.disconnect(); val arr=JSONObject(body).getJSONArray("signals")
            runOnUiThread { status.text="Connected • ${arr.length()} market/timeframe feed(s)"; status.setTextColor(0xFF59D98E.toInt()); cards.removeAllViews()
                for(i in 0 until arr.length()) addSignal(arr.getJSONObject(i))
                if(arr.length()==0) cards.addView(label("No data yet. Attach the MT5 EA to a chart."))
            }
        } catch(e:Exception) { runOnUiThread { status.text="Not connected • Check PC IP, Wi-Fi and bridge"; status.setTextColor(0xFFFFC857.toInt()) } } }
    }
    private fun label(s:String)=TextView(this).apply { text=s; textSize=14f; setTextColor(0xFFD8E2EA.toInt()); setPadding(8,14,8,14) }
    private fun addSignal(o:JSONObject) {
        val signal=o.optString("signal","WAIT"); val buy=signal=="BUY"; val sell=signal=="SELL"
        val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,14,18,14); setBackgroundColor(0xFF1B2A36.toInt()) }
        val head=TextView(this).apply { text="${o.optString("symbol")}  •  ${o.optString("timeframe")}     $signal"; textSize=18f; typeface=Typeface.DEFAULT_BOLD; setTextColor(if(buy)0xFF59D98E.toInt() else if(sell)0xFFFF7070.toInt() else 0xFFFFC857.toInt()) }
        card.addView(head)
        card.addView(label("Price: ${o.optDouble("price") }     RSI: ${o.optDouble("rsi")}"))
        if(signal!="WAIT") {
            card.addView(label("ENTRY   ${o.optDouble("entry")}")); card.addView(label("STOP LOSS   ${o.optDouble("sl")}"))
            val t=o.optJSONArray("tps"); if(t!=null) for(j in 0 until t.length()) card.addView(label("TP${j+1}   ${t.optDouble(j)}"))
        } else card.addView(label("No confirmed setup. Wait for alignment."))
        card.addView(label(o.optString("reason")))
        val params=LinearLayout.LayoutParams(-1,-2); params.setMargins(0,0,0,14); cards.addView(card,params)
    }
    override fun onDestroy(){ handler.removeCallbacks(poll); super.onDestroy() }
}
