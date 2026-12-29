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
        btnMic.setOnClickListener { if (isListening) stopListening() else startListening() }
        btnSave.setOnClickListener {
            val text = etNote.text.toString().trim()
            if (text.isNotEmpty()) {
                saveNoteLocally(text)
                Toast.makeText(this, "ØªÙ… Ø­ÙØ¸ Ø§Ù„Ù…Ø°ÙƒØ±Ø©", Toast.LENGTH_SHORT).show()
            }
        }
        btnNew.setOnClickListener {
            stopListening()
            etNote.setText("")
            confirmedText = ""
        }
        btnShare.setOnClickListener {
            val text = etNote.text.toString().trim()
            if (text.isNotEmpty()) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(shareIntent, "Ù…Ø´Ø§Ø±ÙƒØ©"))
            }
        }
        btnSavedNotes.setOnClickListener { showSavedNotesDialog() }
    }
š]˜]H[ˆÚXÚĞ]Y[Ô\›Z\ÜÚ[ÛŠ
HÂˆYˆ
ÛÛ^ÛÛ\]˜ÚXÚÔÙ[”\›Z\ÜÚ[ÛŠ\ËX[šY™\İœ\›Z\ÜÚ[Û‹”‘PÓÔ‘ĞUQSÊHOHXÚØYÙSX[˜YÙ\‹”T“RTÔÒSÓ—ÑÔS•Q
HÂˆXİ]š]PÛÛ\]œ™\]Y\İ\›Z\ÜÚ[ÛœÊ\Ë\œ˜^SÙŠX[šY™\İœ\›Z\ÜÚ[Û‹”‘PÓÔ‘ĞUQSÊKL
BˆBˆB‚ˆš]˜]H[ˆÙ]\ÜYXÚ™XÛÙÛš^™\Š
HÂˆÜYXÚ™XÛÙÛš^™\ˆHÜYXÚ™XÛÙÛš^™\‹˜Ü™X]TÜYXÚ™XÛÙÛš^™\Š\ÊBˆÜYXÚ[[H[[
™XÛÙÛš^™\’[[PÕSÓ—Ô‘PÓÑÓ’V‘WÔÔQPÒ
K˜\HÂˆ]^˜J™XÛÙÛš^™\’[[‘VWÓS‘ÕPQÑWÓSÑS™XÛÙÛš^™\’[[“S‘ÕPQÑWÓSÑSÑ”‘QWÑ“Ô“JBˆ]^˜J™XÛÙÛš^™\’[[‘VWÓS‘ÕPQÑK˜\‹QQÈŠBˆ]^˜J™XÛÙÛš^™\’[[‘VWÔ‘Q‘T—ÓÑ‘“S‘KYJBˆ]^˜J™XÛÙÛš^™\’[[‘VWÔT•PSÔ‘TÕSËYJBˆBˆÜYXÚ™XÛÙÛš^™\ËœÙ]™XÛÙÛš][Û“\İ[™\ŠØš™Xİˆ™XÛÙÛš][Û“\İ[™\ˆÂˆİ™\œšYH[ˆÛ™YÚ[›š[™ÓÙ”ÜYXÚ

HßBˆİ™\œšYH[ˆÛ”›\ĞÚ[™ÙY
›\Ùˆ›Ø]
HßBˆİ™\œšYH[ˆÛY™™\”™XÙZ]™Y
Y™™\ˆ]P\œ˜^OÊHßBˆİ™\œšYH[ˆÛ‘[™Ù”ÜYXÚ

HßBˆİ™\œšYH[ˆÛ”™XYQ›Ü”ÜYXÚ
\˜[\Îˆ[™OÊHÈ”İ]\Ë^H¶+6)ö,vbˆ6)öa6)ö,ö*¶av)ö.K‹‹ˆˆBˆİ™\œšYH[ˆÛ•\œ›ÜŠ\œ›Üˆ[
HÈYˆ
\Ó\İ[š[™ÊH™\İ\\İ[š[™Ê
HBˆİ™\œšYH[ˆÛ”™\İ[Ê™\İ[Îˆ[™OÊHÂˆ˜[X]Ú\ÈH™\İ[ÏË™Ù]İš[™Ğ\œ˜^S\İ
ÜYXÚ™XÛÙÛš^™\‹”‘TÕS×Ô‘PÓÑÓ’USÓŠBˆYˆ
[X]Ú\Ëš\Ó[Ü‘[\J
JHÂˆ˜[Ú[šÈHX]Ú\ÖÌBˆÛÛ™š\›YY^HYˆ
ÛÛ™š\›YY^š\Ñ[\J
JHÚ[šÈ[ÙH‰ÛÛ™š\›YY^	Ú[šÈ‚ˆ]›İKœÙ]^
ÛÛ™š\›YY^
Bˆ]›İKœÙ]Ù[Xİ[ÛŠ]›İK^›[™İ
BˆBˆYˆ
\Ó\İ[š[™ÊH™\İ\\İ[š[™Ê
BˆBˆİ™\œšYH[ˆÛ”\X[™\İ[Ê\X[™\İ[Îˆ[™OÊHÂˆ˜[X]Ú\ÈH\X[™\İ[ÏË™Ù]İš[™Ğ\œ˜^S\İ
ÜYXÚ™XÛÙÛš^™\‹”‘TÕS×Ô‘PÓÑÓ’USÓŠBˆYˆ
[X]Ú\Ëš\Ó[Ü‘[\J
JHÂˆ˜[HX]Ú\ÖÌBˆ]›İKœÙ]^
Yˆ
ÛÛ™š\›YY^š\Ñ[\J
JH[ÙH‰ÛÛ™š\›YY^	ŠBˆ]›İKœÙ]Ù[Xİ[ÛŠ]›İK^›[™İ
BˆBˆBˆİ™\œšYH[ˆÛ‘]™[
]™[\Nˆ[\˜[\Îˆ[™OÊHßBˆJBˆB‚&—fFRgVâ7F'DÆ—7FVæ–ær‚’°¢–b„6öçFW‡D6ö×Bæ6†V6µ6VÆeW&Ö—76–öâ‡F†—2ÂÖæ–fW7BçW&Ö—76–öâå$T4õ$EôTD”ò’Ò6¶vTÖævW"åU$Ô•54”ôåôu$åDTB’°¢6†V6´VF–õW&Ö—76–öâ‚“²&WGW&à¢Ğ¢6öæf—&ÖVEFW‡BÒWDæ÷FRçFW‡BçFõ7G&–ær‚’çG&–Ò‚¢—4Æ—7FVæ–ærÒG'VP¢'FäÖ–2çFW‡BÒ-Š]˜­˜-Š}˜Š}˜MŠ­‹=ŠÍ˜­˜B ¢7VV6…&V6övæ—¦W#òç7F'DÆ—7FVæ–ær‡7VV6„–çFVçB¢Ğ ¢&—fFRgVâ&W7F'DÆ—7FVæ–ær‚’°¢G'’²7VV6…&V6övæ—¦W#òæ6æ6VÂ‚“²7VV6…&V6övæ—¦W#òç7F'DÆ—7FVæ–ær‡7VV6„–çFVçB’Ò6F6‚†S¢W†6WF–öâ’·Ğ¢Ğ ¢&—fFRgVâ7F÷Æ—7FVæ–ær‚’°¢—4Æ—7FVæ–ærÒfÇ6P¢7VV6…&V6övæ—¦W#òç7F÷Æ—7FVæ–ær‚¢'FäÖ–2çFW‡BÒ-Š}‹m‹-‹2˜M˜MŠ­ŠİŠıŠ² ¢Ge7FGW2çFW‡BÒ-Š­˜RŠ]Š˜-Š}˜Š}˜Mš­‹=ŠÍ˜­˜B ¢Ğ ¢&—fFRgVâ6fTæ÷FTÆö6ÆÇ’†6öçFVçC¢7G&–ær’°¢fÂ&Vg2ÒvWE6†&VE&VfW&Væ6W2‚%fö–6Tæ÷FW5&Vg2"Â6öçFW‡BäÔôDUõ$•dDR¢fÂæ÷FW4'&’Ò¥4ôä'&’‡&Vg2ævWE7G&–ær‚$æ÷FW2"Â%µÒ"’¢fÂFFRÒ6–×ÆTFFTf÷&ÖB‚'———’ôÔÒöFBÒ†ƒ¦ÖÒ"ÂÆö6ÆR‚&""’’æf÷&ÖB„FFR‚’¢fÂæWtæ÷FRÒ¥4ôäö&¦V7B‚’æÇ’²WB‚&FFR"ÂFFR“²WB‚'FW‡B"Â6öçFVçB’Ğ¢fÂWFFVBÒ¥4ôä'&’‚’æÇ’²WB†æWtæ÷FR’Ğ¢f÷"†’–âVçF–Âæ÷FW4'&’æÆVæwF‚‚’’WFFVBçWB†æ÷FW4'&’ævWD¥4ôäö&¦V7B†’’¢&Vg2æVF—B‚’çWE7G&–ær‚$æ÷FW2"ÂWFFVBçFõ7G&–ær‚’’æÇ’‚¢Ğ ¢&—fFRgVâ6†÷u6fVDæ÷FW4F–Æör‚’°¢fÂ&Vg2ÒvWE6†&VE&VfW&Væ6W2‚%fö–6Tæ÷FW5&Vg2"Â6öçFW‡BäÔôDUõ$•dDR¢fÂæ÷FW4'&’Ò¥4ôä'&’‡&Vg2ævWE7G&–ær‚$æ÷FW2"Â%µÒ"’¢–b†æ÷FW4'&’æÆVæwF‚‚’ÓÒ’²Fö7BæÖ¶UFW‡B‡F†—2Â-˜MŠrŠ­ŠŠÍŠò˜]‹˜=˜]Š’"ÂFö7BäÄTäuD…õ4„õ%B’†Œ(ìÉ•ÑÕÉ¸ô(€€€€€€€Ù…°¥Ñ•µÌ€ôÉÉ…ä¡¹½Ñ•ÍÉÉ…ä¹±•¹Ñ  ¤¤ì¤€´ø(€€€€€€€€€€€Ù…°½‰¨€ô¹½Ñ•ÍÉÉ…ä¹•Ñ)M=9=‰©•Ğ¡¤¤(€€€€€€€€€€€€ˆ‘í½‰¨¹•ÑMÑÉ¥¹œ ‰‘…Ñ”ˆ¥õq¸‘í½‰¨¹•ÑMÑÉ¥¹œ ‰Ñ•áĞˆ¤¹Ñ…­” ÌÔ¥ô¸¸¸ˆ(€€€€€€€ô(€€€€€€€±•ÉÑ¥…±½œ¹	Õ¥±‘•È¡Ñ¡¥Ì¤¹Í•ÑQ¥Ñ±” ‹bŸffbÃfbÇbŸb¨ƒbŸffb·fbãb¤ˆ¤¹Í•Ñ%Ñ•µÌ¡¥Ñ•µÌ¤ì|°İ¡¥ €´ø(€€€€€€€€€€€ÍÑ½Á1¥ÍÑ•¹¥¹œ ¤(€€€€€€€€€€€Ù…°Ğ€ô¹½Ñ•ÍÉÉ…ä¹•Ñ)M=9=‰©•Ğ¡İ¡¥ ¤¹•ÑMÑÉ¥¹œ ‰Ñ•áĞˆ¤(€€€€€€€€€€€•Ñ9½Ñ”¹Í•ÑQ•áĞ¡Ğ¤ì½¹™¥Éµ•‘Q•áĞ€ôĞ(€€€€€€€ô¹Í•Ñ9•…Ñ¥Ù•	ÕÑÑ½¸ ‹b—bëfbŸfˆ°¹Õ±°¤¹Í¡½Ü ¤(€€€ô((€€€½Ù•ÉÉ¥‘”™Õ¸½¹•ÍÑÉ½ä ¤ìÍÕÁ•È¹½¹•ÍÑÉ½ä ¤ìÍÁ••¡I•½¹¥é•Èü¹‘•ÍÑÉ½ä ¤ô)ô