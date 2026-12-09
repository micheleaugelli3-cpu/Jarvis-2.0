package it.jarvis.assistant

import android.os.Bundle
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

private val Night = Color(0xFF090D1B)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF67E8F9)
private val Muted = Color(0xFF9AA9C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisApp() }
    }
}

@Composable
fun JarvisApp() {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf("Ciao. Sono JARVIS 2.0. Questa è la mia prima interfaccia: il motore AI non è ancora collegato."))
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
                Surface(color = Color(0xFF49351B), shape = RoundedCornerShape(20.dp)) {
                    Text("PROTOTIPO", color = Color(0xFFFFD18A), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Spacer(Modifier.height(28.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(154.dp)
                        .background(Brush.radialGradient(listOf(Color(0xFF245A78), Color(0xFF182A49), Night)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(112.dp).background(Color(0xFF1D3856), CircleShape), contentAlignment = Alignment.Center) {
                        Text("J", color = Cyan, fontSize = 66.sp, fontWeight = FontWeight.Light)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Pronta a conoscerti.", color = Color.White, fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("Il progetto è stato avviato. Costruiremo le funzioni una alla volta.",
                color = Muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("AI", "Da collegare")
                StatusChip("MEMORIA", "Da attivare")
                StatusChip("VOCE", "Da attivare")
            }
            Spacer(Modifier.height(22.dp))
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
            Text("Versione iniziale: i messaggi sono dimostrativi e non vengono ancora elaborati da un'AI.",
                color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StatusChip(title: String, status: String) {
    Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
        Column(Modifier.padding(10.dp)) {
            Text(title, color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(status, color = Muted, fontSize = 10.sp)
        }
    }
}
