package com.dailywave.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val prefs by lazy { getSharedPreferences("dailywave", MODE_PRIVATE) }
    private val pickAudio = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(12, 16, 32)
        window.navigationBarColor = android.graphics.Color.rgb(12, 16, 32)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF0C1020.toInt()) }
        val title = TextView(this).apply { text = "DailyWave"; textSize = 26f; gravity = Gravity.CENTER; setTextColor(-1); setPadding(16,24,16,16) }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        val url = EditText(this).apply { hint = "Pega un enlace o busca en YouTube"; setSingleLine(true); setTextColor(-1); setHintTextColor(0xFF9AA4BD.toInt()); setPadding(16,12,16,12) }
        root.addView(url, LinearLayout.LayoutParams(-1,-2))
        val play = Button(this).apply { text = "Abrir video"; setOnClickListener { val value=url.text.toString().trim(); if(value.isNotEmpty()) loadYoutube(value) else Toast.makeText(this@MainActivity,"Escribe un enlace de YouTube",Toast.LENGTH_SHORT).show() } }
        root.addView(play, LinearLayout.LayoutParams(-1,-2))
        val local = Button(this).apply { text = "Reproducir archivo de música"; setOnClickListener { val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type="audio/*"; addCategory(Intent.CATEGORY_OPENABLE }; startActivityForResult(i,pickAudio) } }
        root.addView(local, LinearLayout.LayoutParams(-1,-2))
        web = WebView(this).apply { setBackgroundColor(0xFF0C1020.toInt()); settings.javaScriptEnabled=true; settings.domStorageEnabled=true; webChromeClient=WebChromeClient(); webViewClient=WebViewClient() }
        root.addView(web, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        val saved=prefs.getString("last_url",null); if(saved!=null) { url.setText(saved); loadYoutube(saved) }
    }

    private fun loadYoutube(value:String) {
        val id = when {
            value.contains("youtu.be/") -> value.substringAfter("youtu.be/").substringBefore("?").substringBefore("/")
            value.contains("watch?v=") -> value.substringAfter("watch?v=").substringBefore("&")
            value.contains("/shorts/") -> value.substringAfter("/shorts/").substringBefore("?").substringBefore("/")
            value.matches(Regex("[A-Za-z0-9_-]{11}")) -> value
            else -> ""
        }
        prefs.edit().putString("last_url",value).apply()
        if(id.isNotEmpty()) web.loadUrl("https://www.youtube.com/embed/$id?playsinline=1&autoplay=1")
        else web.loadUrl("https://www.youtube.com/results?search_query="+Uri.encode(value))
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==pickAudio && resultCode==RESULT_OK) {
            val uri=data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_:Exception) {}
            val intent=Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri,"audio/*"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            try { startActivity(intent) } catch (_:Exception) { Toast.makeText(this,"No hay reproductor compatible instalado",Toast.LENGTH_LONG).show() }
        }
    }
}
