package tj.eduquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import android.speech.tts.TextToSpeech
import java.util.Locale

private val Navy = Color(0xFF173B69)
private val Sky = Color(0xFF168DE2)
private val Gold = Color(0xFFFFC83D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EduQuestApp() }
    }
}

@Composable
private fun EduQuestApp() {
    val context = LocalContext.current
    var selectedObject by remember { mutableStateOf("Синфхона") }
    var message by remember { mutableStateOf("Салом! Хуш омадӣ! Биё, синфхонаро якҷоя меомӯзем.") }
    var showTask by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Tajik may not be installed on every device. Fall back to Russian voice if needed.
            }
        }
    }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    val isWide = LocalConfiguration.current.screenWidthDp > LocalConfiguration.current.screenHeightDp
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Sky)) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().background(Color(0xFFFFF4E8))
        ) {
            val wide = maxWidth > maxHeight
            Box(Modifier.fillMaxSize()) {
                ImageBackground()

                Column(
                    modifier = Modifier.fillMaxSize().padding(if (wide) 18.dp else 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HeaderBar(wide)
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = if (wide) 460.dp else 320.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.96f))
                                .padding(14.dp)
                        ) {
                            Text("НУРИ", color = Sky, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(message, color = Navy, fontSize = if (wide) 18.sp else 15.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                                OutlinedButton(onClick = {
                                    tts.language = Locale("tg")
                                    tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "nuri-line")
                                }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Гӯш кардан")
                                    Spacer(Modifier.width(5.dp)); Text("Гӯш кардан")
                                }
                                Button(onClick = { showTask = !showTask; message = if (showTask) "Офарин! Ту синфхонаро меомӯзӣ." else "Ба расми меваҳо нигоҳ кун. Дар он чӣ мебинӣ?" }) {
                                    Text("Идома")
                                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HotspotButton("Тахта", "Ин тахтаи синф аст.", wide) { selectedObject = "Тахта"; message = "Ин тахтаи синф аст." }
                            HotspotButton("Расми меваҳо", "Дар расм ангур, себ ва афлесун ҳастанд.", wide) { selectedObject = "Расми меваҳо"; message = "Дар расм ангур, себ ва афлесун ҳастанд." }
                            HotspotButton("Тиреза", "Аз тиреза манзараи берунро мебинем.", wide) { selectedObject = "Тиреза"; message = "Аз тиреза манзараи берунро мебинем." }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageBackground() {
    androidx.compose.foundation.Image(
        painter = painterResource(id = R.drawable.classroom_background),
        contentDescription = "Синфхонаи мактаб",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun HeaderBar(wide: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(Navy.copy(alpha = 0.94f)).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("EduQuest", color = Color.White, fontWeight = FontWeight.Black, fontSize = if (wide) 23.sp else 19.sp)
            Text("Алифбо · Саҳифаи 14", color = Color(0xFFD7E9FF), fontSize = 12.sp)
        }
        Text("Сатҳи 001  •  Мактаби ман", color = Gold, fontWeight = FontWeight.Bold, fontSize = if (wide) 16.sp else 12.sp)
    }
}

@Composable
private fun HotspotButton(label: String, description: String, wide: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        modifier = Modifier.widthIn(min = if (wide) 150.dp else 112.dp)
            .onKeyEvent { event ->
                if (event.key == Key.Enter || event.key == Key.DirectionCenter) { onClick(); true } else false
            }
            .focusable()
            .semantics { contentDescription = description },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (focused) Gold else Navy.copy(alpha = 0.94f),
            contentColor = if (focused) Navy else Color.White
        )
    ) { Text(label, fontSize = if (wide) 14.sp else 11.sp) }
}
