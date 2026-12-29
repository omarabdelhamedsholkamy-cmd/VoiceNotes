package com.example.voicenotes

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etNote: EditText
    private lateinit var tvStatus: TextView
    private lateinit var btnMic: Button
    private lateinit var btnSave: Button
    private lateinit var btnNew: Button
    private lateinit var btnShare: Button
    private lateinit var btnSavedNotes: Button

    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var speechIntent: Intent
    private var isListening = false
    private var confirmedText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNote = findViewById(R.id.etNote)
        tvStatus = findViewById(R.id.tvStatus)
        btnMic = findViewById(R.id.btnMic)
        btnSave = findViewById(R.id.btnSave)
        btnNew = findViewById(R.id.btnNew)
        btnShare = findViewById(R.id.btnShare)
        btnSavedNotes = findViewById(R.id.btnSavedNotes)

        checkAudioPermission()
        setupSpeechRecognizer()

        btnMic.setOnClickListener {
            if (isListening) stopListening() else startListening()
        }

        btnSave.setOnClickListener {
            val text = etNote.text.toString().trim()
            if (text.isNotEmpty()) {
                saveNoteLocally(text)
                Toast.makeText(this, "تم حفظ المذكرة بنجاح", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "المذكرة فارغة!", Toast.LENGTH_SHORT).show()
            }
        }

        btnNew.setOnClickListener {
            stopListening()
            etNote.setText("")
            confirmedText = ""
            tvStatus.text = "جاهز لمذكرة جديدة"
        }

        btnShare.setOnClickListener {
            val text = etNote.text.toString().trim()
            if (text.isNotEmpty()) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(shareIntent, "مشاركة المذكرة عبر"))
            }
        }

        btnSavedNotes.setOnClickListener { showSavedNotesDialog() }
    }

    private fun checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                tvStatus.text = "جاري الاستماع... تحدث الآن"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                if (isListening) restartListening()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val chunk = matches[0]
                    confirmedText = if (confirmedText.isEmpty()) chunk else "$confirmedText $chunk"
                    etNote.setText(confirmedText)
                    etNote.setSelection(etNote.text.length)
                }
                if (isListening) restartListening()
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val p = matches[0]
                    etNote.setText(if (confirmedText.isEmpty()) p else "$confirmedText $p")
                    etNote.setSelection(etNote.text.length)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            checkAudioPermission()
            return
        }
        confirmedText = etNote.text.toString().trim()
        isListening = true
        btnMic.text = "إيقاف التسجيل"
        speechRecognizer?.startListening(speechIntent)
    }

    private fun restartListening() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.startListening(speechIntent)
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun stopListening() {
        isListening = false
        speechRecognizer?.stopListening()
        btnMic.text = "اضغط للتحدث"
        tvStatus.text = "تم إيقاف التسجيل"
    }

    private fun saveNoteLocally(content: String) {
        val prefs = getSharedPreferences("VoiceNotesPrefs", Context.MODE_PRIVATE)
        val notesArray = JSONArray(prefs.getString("Notes", "[]"))
        val date = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar")).format(Date())
        val newNote = JSONObject().apply {
            put("date", date)
            put("text", content)
        }
        val updated = JSONArray().apply { put(newNote) }
        for (i in 0 until notesArray.length()) updated.put(notesArray.getJSONObject(i))
        prefs.edit().putString("Notes", updated.toString()).apply()
    }

    private fun showSavedNotesDialog() {
        val prefs = getSharedPreferences("VoiceNotesPrefs", Context.MODE_PRIVATE)
        val notesArray = JSONArray(prefs.getString("Notes", "[]"))
        if (notesArray.length() == 0) {
            Toast.makeText(this, "لا توجد مذكرات محفوظة", Toast.LENGTH_SHORT).show()
            return
        }
        val items = Array(notesArray.length()) { i ->
            val obj = notesArray.getJSONObject(i)
            "${obj.getString("date")}
${obj.getString("text").take(35)}..."
        }
        AlertDialog.Builder(this)
            .setTitle("المذكرات المحفوظة")
            .setItems(items) { _, which ->
                stopListening()
                val t = notesArray.getJSONObject(which).getString("text")
                etNote.setText(t)
                confirmedText = t
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}
