package com.hackerraj.aarya

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(50, 100, 50, 50)
        }

        val title = TextView(this).apply {
            text = "HACKER RAJ - PRIYA AI"
            textSize = 24f
            setTextColor(Color.parseColor("#FF0000"))
        }

        statusText = TextView(this).apply {
            text = "\nनमस्कार राज! मी प्रिया. मी तुझ्यासोबत आहे.\n"
            textSize = 18f
            setTextColor(Color.WHITE)
        }

        val talkBtn = Button(this).apply {
            text = "प्रियाशी बोला (Speak)"
            setBackgroundColor(Color.parseColor("#B30000"))
            setTextColor(Color.WHITE)
            setOnClickListener { startListening() }
        }

        val floatBtn = Button(this).apply {
            text = "प्रियाला स्क्रीनवर कायम ठेवा (Floating Mode)"
            setBackgroundColor(Color.parseColor("#330000"))
            setTextColor(Color.RED)
            setOnClickListener { checkOverlayPermission() }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(talkBtn)
        layout.addView(floatBtn)
        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("mr", "IN")
            speak("नमस्कार राज, मी प्रिया. आज मी तुझी काय मदत करू?")
        }
    }

    private fun speak(text: String) {
        statusText.text = "\nप्रिया: $text\n"
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN")
        }
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val command = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)?.lowercase() ?: ""
            handleCommand(command)
        }
    }

    private fun handleCommand(cmd: String) {
        when {
            cmd.contains("whatsapp") || cmd.contains("व्हॉट्सॲप") -> {
                speak("ठीक आहे राज, मी WhatsApp उघडते.")
                packageManager.getLaunchIntentForPackage("com.whatsapp")?.let { startActivity(it) }
            }
            cmd.contains("youtube") || cmd.contains("यूट्यूब") -> {
                speak("YouTube चालू करत आहे राज.")
                packageManager.getLaunchIntentForPackage("com.google.android.youtube")?.let { startActivity(it) }
            }
            cmd.contains("कसा आहेस") || cmd.contains("कशी आहेस") || cmd.contains("how are you") -> {
                speak("मी मस्त आहे राज! तू जेवलास का? स्वतःची काळजी घे.")
            }
            else -> {
                speak("तू म्हणालास: $cmd. मी नेहमी तुझ्या सोबत आहे राज!")
            }
        }
    }

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
        } else {
            startService(Intent(this, FloatingAaryaService::class.java))
            speak("आता मी तुझ्या स्क्रीनवर कायम राहीन राज!")
        }
    }
}
