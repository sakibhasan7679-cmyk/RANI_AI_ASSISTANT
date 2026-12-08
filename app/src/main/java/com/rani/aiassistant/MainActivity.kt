
package com.rani.aiassistant

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 40, 30, 40)
        layout.setBackgroundColor(Color.rgb(5, 12, 30))

        val title = TextView(this)
        title.text = "RANI AI"
        title.textSize = 36f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER

        status = TextView(this)
        status.text = "আমি RANI। আপনার নির্দেশের অপেক্ষায় আছি!"
        status.textSize = 19f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.setPadding(10, 35, 10, 35)

        val micButton = Button(this)
        micButton.text = "🎤 কথা বলুন"

        micButton.setOnClickListener {
            listen()
        }

        val helloButton = Button(this)
        helloButton.text = "HELLO RANI"

        helloButton.setOnClickListener {
            speak("জি, বলুন! আমি শুনছি।")
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(micButton)
        layout.addView(helloButton)

        setContentView(layout)

        tts = TextToSpeech(this, this)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val language = tts.setLanguage(Locale("bn", "IN"))
            ttsReady =
                language >= TextToSpeech.LANG_AVAILABLE

            if (ttsReady) {
                status.text = "RANI প্রস্তুত! মাইক্রোফোনে চাপ দিন।"
            } else {
                status.text = "বাংলা ভয়েস আপনার ফোনে পাওয়া যাচ্ছে না।"
            }
        }
    }

    private fun listen() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "bn-IN"
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_PREFER_OFFLINE,
                true
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "বলুন, আমি শুনছি..."
            )

            startActivityForResult(intent, 100)

        } catch (e: Exception) {
            status.text = "ভয়েস সার্ভিস পাওয়া যাচ্ছে না।"
        }
    }

    @Deprecated("Legacy activity result")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 &&
            resultCode == RESULT_OK
        ) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = results?.firstOrNull()

            if (command != null) {
                status.text = "আপনি বলেছেন: $command"
                handleCommand(command)
            }
        }
    }

    private fun handleCommand(command: String) {
        val text = command.lowercase(Locale.ROOT)

        when {
            text.contains("সময়") ||
            text.contains("সময়") -> {
                val time = SimpleDateFormat(
                    "hh:mm a",
                    Locale("bn", "IN")
                ).format(Date())

                speak("এখন সময় $time")
            }

            text.contains("তারিখ") -> {
                val date = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("bn", "IN")
                ).format(Date())

                speak("আজকের তারিখ $date")
            }

            text.contains("সেটিংস") -> {
                speak("ফোনের সেটিংস খুলছি")
                startActivity(
                    Intent(Settings.ACTION_SETTINGS)
                )
            }

            text.contains("তুমি কে") -> {
                speak("আমি RANI AI, আপনার ব্যক্তিগত সহকারী।")
            }

            text.contains("হ্যালো") ||
            text.contains("হ্যালো রানি") -> {
                speak("হ্যালো! বলুন, কী সাহায্য করতে পারি?")
            }

            else -> {
                speak("আপনার কথা বুঝেছি। তবে এই কাজের জন্য অনলাইন AI সংযোগ প্রয়োজন।")
            }
        }
    }

    private fun speak(message: String) {
        status.text = message

        if (ttsReady) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "RANI_REPLY"
            )
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
