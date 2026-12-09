package it.jarvis.assistant

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.util.Locale

private val Night = Color(0xFF090D1B)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF67E8F9)
private val Muted = Color(0xFF9AA9C5)
private const val PREFS_NAME = "jarvis_memory"
private const val MESSAGES_KEY = "conversation"

class MainActivity : ComponentActivity() {
    private var speechEngine: TextToSpeech? = null
    private var speechReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speechEngine = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = speechEngine
                val result = engine?.setLanguage(Locale.ITALIAN)
                speechReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                engine?.setSpeechRate(0.92f)
            }
        }

        val savedMessages = loadMessages()
        setContent {
            JarvisApp(
                initialMessages = savedMessages,
                onSpeak = { speak(it) },
                onMessagesChanged = { saveMessages(it) }
            )
        }
    }

    private fun loadMessages(): List<String> {
        val raw = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(MESSAGES_KEY, null) ?: return listOf(
                "Ciao. Sono JARVIS 2.0. Ora posso ricordare questa conversazione e parlare con la voce del dispositivo. Il motore AI sarà collegato in una fase successiva."
            )
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getString(it) }
                .ifEmpty { listOf("Ciao. Sono JARVIS 2.0. Piacere di ritrovarti.") }
        } catch (_: Exception) {
            listOf("Ciao. Sono JARVIS 2.0. La memoria è pronta.")
        }
    }

    private fun saveMessages(messages: List<String>) {
        val array = JSONArray()
        messages.forEach { array.put(it) }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
            .putString(MESSAGES_KEY, array.toString())
            .apply()
    }

    private fun speak(message: String) {
        if (speechReady) {
            speechEngine?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis-utterance")
        }
    }

    override fun onDestroy() {
        speechEngine?.stop()
        speechEngine?.shutdown()
        speechEngine = null
        super.onDestroy()
    }
}

@Composable
fun JarvisApp(
    initialMessages: List<String>,
    onSpeak: (String) -> Unit,
    onMessagesChanged: (List<String>) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(initialMessages) }

    LaunchedEffect(messages) {
        onMessagesChanged(messages)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF111A30), Night)))
                .statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).background(Cyan.copy(alpha = .14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("J", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("JARVIS 2.0", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("La tua assistente personale", color = Muted, fontSize = 12.sp)
                }
                Surface(color = Color(0xFF173D36), shape = RoundedCornerShape(20.dp)) {
                    Text("MEMORIA + VOCE", color = Color(0xFF9AF0D0), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(142.dp)
                        .background(Brush.radialGradient(listOf(Color(0xFF245A78), Color(0xFF182A49), Night)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(104.dp).background(Color(0xFF1D3856), CircleShape), contentAlignment = Alignment.Center) {
                        Text("J", color = Cyan, fontSize = 62.sp, fontWeight = FontWeight.Light)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Sono qui. E ricorderò la nostra chat.", color = Color.White, fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("Memoria locale attiva · Sintesi vocale italiana", color = Muted, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { onSpeak("Ciao. Sono JARVIS 2.0. È bello ritrovarti. La mia voce può essere configurata nelle impostazioni vocali del tuo Android.") },
                modifier = Modifier.align(Alignment.CenterHorizontally),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)
            ) { Text("PROVA LA VOCE") }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("AI", "Da collegare")
                StatusChip("MEMORIA", "Attiva")
                StatusChip("VOCE", "Italiana")
            }
            Spacer(Modifier.height(18.dp))
            Text("CONVERSAZIONE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .background(Panel.copy(alpha = .78f), RoundedCornerShape(20.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { message ->
                    Surface(color = Color(0xFF202D47), shape = RoundedCornerShape(16.dp)) {
                        Text(message, color = Color(0xFFE7F1FF), modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Scrivi un messaggio…", color = Muted) },
                    shape = RoundedCornerShape(18.dp), singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF34415B),
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            messages = messages + "Tu: " + input.trim()
                            input = ""
                        }
                    },
                    modifier = Modifier.size(52.dp).background(Cyan, CircleShape)
                ) { Icon(Icons.Default.Send, contentDescription = "Invia", tint = Night) }
            }
            Spacer(Modifier.height(8.dp))
            Text("La conversazione viene salvata sul dispositivo. Il cervello AI non è ancora collegato.",
                color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StatusChip(title: String, status: String) {
    Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(title, color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(status, color = Muted, fontSize = 10.sp)
        }
    }
}
