package tj.eduquest.app

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF173B69)
private val Sky = Color(0xFF168DE2)
private val Sun = Color(0xFFFFC83D)
private val Cream = Color(0xFFFFF5E9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EduQuestApp() }
    }
}

private class VoicePlayer {
    private var player: MediaPlayer? = null

    fun play(context: android.content.Context, clipName: String): Boolean {
        val resourceId = context.resources.getIdentifier(clipName, "raw", context.packageName)
        if (resourceId == 0) return false
        stop()
        player = MediaPlayer.create(context, resourceId)?.apply {
            setOnCompletionListener {
                it.release()
                if (player === it) player = null
            }
            start()
        }
        return player != null
    }

    fun stop() {
        player?.let { media -> runCatching { if (media.isPlaying) media.stop(); media.release() } }
        player = null
    }
}

private enum class ClassroomObject(val clip: String, val symbol: String) {
    WINDOW("voice_window", "🌳"),
    FRUITS("voice_fruits", "🍎"),
    BOARD("voice_board", "🖍️")
}

@Composable
private fun EduQuestApp() {
    val context = LocalContext.current
    val voice = remember { VoicePlayer() }
    var selected by remember { mutableStateOf<ClassroomObject?>(null) }
    var showReward by remember { mutableStateOf(false) }
    var voiceReady by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { voice.stop() } }

    MaterialTheme(colorScheme = lightColorScheme(primary = Ink, secondary = Sky)) {
        Column(
            modifier = Modifier.fillMaxSize().background(Cream)
        ) {
            TopProgressBar(onExit = { selected = null; showReward = false })

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.classroom_background),
                        contentDescription = "Расми синфхона",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    SceneHotspot(
                        modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.30f).fillMaxHeight(),
                        label = "Тиреза",
                        selected = selected == ClassroomObject.WINDOW
                    ) {
                        selected = ClassroomObject.WINDOW
                        showReward = false
                        voiceReady = voice.play(context, ClassroomObject.WINDOW.clip)
                    }
                    SceneHotspot(
                        modifier = Modifier.align(Alignment.Center).fillMaxWidth(0.25f).fillMaxHeight(0.62f),
                        label = "Меваҳо",
                        selected = selected == ClassroomObject.FRUITS
                    ) {
                        selected = ClassroomObject.FRUITS
                        showReward = false
                        voiceReady = voice.play(context, ClassroomObject.FRUITS.clip)
                    }
                    SceneHotspot(
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.31f).fillMaxHeight(0.78f),
                        label = "Тахта",
                        selected = selected == ClassroomObject.BOARD
                    ) {
                        selected = ClassroomObject.BOARD
                        showReward = false
                        voiceReady = voice.play(context, ClassroomObject.BOARD.clip)
                    }

                    AnimatedVisibility(
                        visible = showReward,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text("⭐ 🎉 ⭐", fontSize = 42.sp)
                    }
                }
            }

            BottomActivityPanel(
                selected = selected,
                voiceReady = voiceReady,
                onReplay = {
                    val clip = selected?.clip ?: "voice_greeting"
                    voiceReady = voice.play(context, clip)
                },
                onContinue = {
                    showReward = true
                    voiceReady = voice.play(context, "voice_well_done")
                }
            )
        }
    }
}

@Composable
private fun TopProgressBar(onExit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onExit,
            modifier = Modifier.size(44.dp).background(Color.White, CircleShape)
                .semantics { contentDescription = "Бозгашт" }
        ) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Ink)
        }
        Row(
            modifier = Modifier.clip(RoundedCornerShape(30.dp)).background(Color.White)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index ->
                Box(
                    Modifier.size(if (index == 0) 13.dp else 10.dp)
                        .clip(CircleShape)
                        .background(if (index == 0) Sun else Color(0xFFD9E3ED))
                )
            }
        }
        Text("★", color = Sun, fontSize = 30.sp)
    }
}

@Composable
private fun SceneHotspot(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (selected) 1.04f else 1f, label = "hotspot-scale")
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Sun.copy(alpha = 0.20f) else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
    ) {
        if (selected) {
            Box(
                Modifier.align(Alignment.Center).size(48.dp)
                    .clip(CircleShape).background(Sun.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Ink)
            }
        }
    }
}

@Composable
private fun BottomActivityPanel(
    selected: ClassroomObject?,
    voiceReady: Boolean,
    onReplay: () -> Unit,
    onContinue: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp, top = 8.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("🐻", fontSize = 42.sp)
        Column(Modifier.weight(1f)) {
            Text("Нури", color = Sky, fontSize = 12.sp)
            Text(
                when (selected) {
                    ClassroomObject.WINDOW -> "👀"
                    ClassroomObject.FRUITS -> "🍎 🍇 🍊"
                    ClassroomObject.BOARD -> "🖍️"
                    null -> "👋"
                },
                fontSize = 25.sp
            )
        }
        IconButton(
            onClick = onReplay,
            enabled = voiceReady,
            modifier = Modifier.size(52.dp).background(
                if (voiceReady) Color(0xFFE8F4FF) else Color(0xFFF0F1F3),
                CircleShape
            )
        ) {
            Icon(Icons.Default.Replay, contentDescription = "Такрор", tint = if (voiceReady) Ink else Color.Gray)
        }
        Button(
            onClick = onContinue,
            enabled = selected != null,
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(54.dp)
        ) {
            Icon(Icons.Default.ArrowForward, contentDescription = "Идома")
        }
    }
}
