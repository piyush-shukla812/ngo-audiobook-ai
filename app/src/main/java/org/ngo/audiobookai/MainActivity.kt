package org.ngo.audiobookai

import android.app.Activity
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var language: Spinner
    private lateinit var bookText: EditText
    private lateinit var status: TextView
    private lateinit var generateButton: Button
    private lateinit var playButton: Button
    private lateinit var saveButton: Button
    private var ready = false
    private var generatedFile: File? = null
    private var player: MediaPlayer? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        tts = TextToSpeech(this, this)
    }

    private fun buildScreen() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(0xFFF7F5F0.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(TextView(this).apply {
            text = "NGO Audiobook AI"
            textSize = 27f
            setTextColor(0xFF203B35.toInt())
        }, matchWrap())
        content.addView(TextView(this).apply {
            text = "Create speech from text on your phone. Your book text stays on this device."
            textSize = 15f
            setPadding(0, 10, 0, 20)
        }, matchWrap())
        content.addView(label("1. Choose language"), matchWrap())
        language = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Hindi (India)", "English (US)"))
        }
        content.addView(language, matchWrap())
        content.addView(label("2. Paste a short passage"), matchWrap())
        bookText = EditText(this).apply {
            hint = "Paste a paragraph or a chapter here…"
            textSize = 16f
            gravity = android.view.Gravity.TOP
            minLines = 8
            maxLines = 14
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        content.addView(bookText, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 8; bottomMargin = 16 })
        generateButton = button("Generate audio") { generateAudio() }
        content.addView(generateButton, matchWrap())
        playButton = button("Play generated audio") { playAudio() }.apply { isEnabled = false }
        content.addView(playButton, matchWrap())
        saveButton = button("Save WAV audio") { requestSaveAudio() }
            .apply { isEnabled = false }
        content.addView(saveButton, matchWrap())
        status = TextView(this).apply {
            text = "Preparing the speech engine…"
            textSize = 14f
            setTextColor(0xFF36564D.toInt())
            setPadding(0, 18, 0, 12)
        }
        content.addView(status, matchWrap())
        content.addView(TextView(this).apply {
            text = "Offline note: this prototype uses voices already installed in Android. It only generates when it finds a voice marked as not requiring a network connection. If no suitable Hindi or English voice is installed, add that language in your phone's Text-to-speech settings first."
            textSize = 13f
            setTextColor(0xFF5D625F.toInt())
            setPadding(0, 8, 0, 16)
        }, matchWrap())
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(outer)
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 17f
        setTextColor(0xFF203B35.toInt())
        setPadding(0, 14, 0, 5)
    }

    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 8 }

    override fun onInit(result: Int) {
        if (result != TextToSpeech.SUCCESS) {
            runOnUiThread { status.text = "Speech engine could not start. Check that a TTS engine is installed." }
            return
        }
        ready = true
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                runOnUiThread { status.text = "Generating audio…" }
            }
            override fun onDone(utteranceId: String) {
                runOnUiThread {
                    playButton.isEnabled = true
                    saveButton.isEnabled = true
                    generateButton.isEnabled = true
                    status.text = "Audio is ready. You can listen or save the WAV file."
                }
            }
            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String) {
                runOnUiThread {
                    generateButton.isEnabled = true
                    status.text = "Audio generation failed. Check the selected voice and try a shorter passage."
                }
            }
            override fun onError(utteranceId: String, errorCode: Int) {
                onError(utteranceId)
            }
        })
        status.text = "Speech engine ready. Choose a language and paste a passage."
    }

    private fun generateAudio() {
        if (!ready) { toast("Speech engine is still starting."); return }
        val text = bookText.text.toString().trim()
        if (text.isEmpty()) { toast("Paste some text first."); return }
        if (text.length > 4000) {
            toast("For this first prototype, use up to 4,000 characters at a time.")
            return
        }
        val locale = if (language.selectedItemPosition == 0) Locale("hi", "IN") else Locale.US
        val offlineVoice = tts.voices
            ?.filter { it.locale.language == locale.language && !it.isNetworkConnectionRequired }
            ?.sortedByDescending { it.quality }
            ?.firstOrNull()
        if (offlineVoice == null) {
            status.text = "No offline " + (if (locale.language == "hi") "Hindi" else "English") +
                " voice is installed. Add one in Android Text-to-speech settings."
            toast("No matching offline voice found.")
            return
        }
        val languageResult = tts.setLanguage(offlineVoice.locale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            toast("This voice is not supported by the installed speech engine.")
            return
        }
        tts.voice = offlineVoice
        val output = File(cacheDir, "generated-audio.wav")
        generatedFile = output
        playButton.isEnabled = false
        saveButton.isEnabled = false
        generateButton.isEnabled = false
        status.text = "Starting local speech generation…"
        val params = HashMap<String, String>()
        val result = tts.synthesizeToFile(text, params,
            output.absolutePath, "audiobook-" + System.currentTimeMillis())
        if (result == TextToSpeech.ERROR) {
            generateButton.isEnabled = true
            status.text = "The speech engine rejected this passage."
        }
    }

    private fun playAudio() {
        val file = generatedFile
        if (file == null || !file.exists()) { toast("Generate audio first."); return }
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener { it.release(); player = null }
                prepare()
                start()
            }
        } catch (e: Exception) { toast("Could not play this audio file.") }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41 && resultCode == Activity.RESULT_OK && data?.data != null) {
            copyAudioTo(data.data!!)
        }
    }

    private fun requestSaveAudio() {
        val intent = android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            type = "audio/wav"
            putExtra(android.content.Intent.EXTRA_TITLE, "ngo-audiobook.wav")
        }
        startActivityForResult(intent, 41)
    }

    private fun copyAudioTo(uri: Uri) {
        val file = generatedFile ?: return
        try {
            contentResolver.openOutputStream(uri)?.use { output ->
                file.inputStream().use { input -> input.copyTo(output) }
            }
            status.text = "WAV audio saved successfully."
            toast("Audio saved.")
        } catch (e: Exception) { toast("Could not save the audio file.") }
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onDestroy() {
        player?.release()
        player = null
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
