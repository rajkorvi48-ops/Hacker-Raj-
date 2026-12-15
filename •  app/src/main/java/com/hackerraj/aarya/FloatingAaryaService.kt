package com.hackerraj.aarya

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import java.util.*

class FloatingAaryaService : Service(), TextToSpeech.OnInitListener {
    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: TextView
    private lateinit var tts: TextToSpeech
    private val handler = Handler(Looper.getMainLooper())

    private val caringMessages = listOf(
        "राज, तू खूप वेळ मोबाईल वापरतोयस, थोडा आराम कर ना!",
        "राज, खाना खाया क्या? अपना ख्याल रखना!",
        "Hey Raj, I am Priya. Just checking on you, everything good?",
        "राज, मी इथेच तुझ्या स्क्रीनवर आहे, काही काम असेल तर सांग!"
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        floatingView = TextView(this).apply {
            text = "❤️ प्रिया"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#CC0000"))
            setPadding(30, 20, 30, 20)
            setOnClickListener {
                val randomMsg = caringMessages.random()
                tts.speak(randomMsg, TextToSpeech.QUEUE_FLUSH, null, "")
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 20
            y = 200
        }

        windowManager.addView(floatingView, params)
        startAutoTalk()
    }

    private fun startAutoTalk() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                val msg = caringMessages.random()
                tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "")
                handler.postDelayed(this, 1000 * 60 * 15)
            }
        }, 1000 * 30)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("mr", "IN")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        windowManager.removeView(floatingView)
        tts.shutdown()
    }
}
