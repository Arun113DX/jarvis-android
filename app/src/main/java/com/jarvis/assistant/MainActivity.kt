package com.jarvis.assistant

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import android.speech.RecognizerIntent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF07111F)
private val Panel = Color(0xFF101F30)
private val Cyan = Color(0xFF42D9F5)
private val Muted = Color(0xFF91A9BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisScreen() }
    }
}

@Composable
fun JarvisScreen() {
    val context = LocalContext.current
    var command by remember { mutableStateOf("") }
    var response by remember {
        mutableStateOf("JARVIS v0.2 online. Try: hello, what time is it, today's date, or open settings.")
    }
    var listeningMessage by remember { mutableStateOf("OFFLINE COMMAND MODE") }

    val tts = remember(context) {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Prefer the phone's installed default-language voice.
            }
        }
    }
    DisposableEffect(tts) {
        onDispose { tts.stop(); tts.shutdown() }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            command = spoken
            listeningMessage = "VOICE COMMAND RECEIVED"
        } else {
            listeningMessage = "NO SPEECH DETECTED"
        }
    }

    fun speak(text: String) {
        tts.language = Locale.getDefault()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
    }

    fun executeCommand(raw: String) {
        val clean = raw.trim()
        val normalized = clean.lowercase(Locale.getDefault())
        if (clean.isBlank()) {
            response = "Please enter or speak a command."
            speak(response)
            return
        }

        response = when {
            normalized in listOf("hi", "hello", "hey", "hello jarvis", "hey jarvis") ->
                "Hello. JARVIS is online and ready to help."
            normalized.contains("your name") || normalized == "who are you" ->
                "I am JARVIS, your personal Android assistant."
            normalized.contains("time") ->
                "The current time is ${DateFormat.getTimeInstance(DateFormat.SHORT).format(Date())}."
            normalized.contains("date") || normalized.contains("today") ->
                "Today's date is ${DateFormat.getDateInstance(DateFormat.FULL).format(Date())}."
            normalized == "help" || normalized.contains("what can you do") ->
                "I can respond to greetings, tell the time and date, and open Android Settings. More offline commands will be added in later versions."
            normalized.contains("open settings") || normalized == "settings" -> {
                try {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    "Opening Android Settings."
                } catch (_: Exception) {
                    "I couldn't open Android Settings on this device."
                }
            }
            else ->
                "I heard: $clean. This command is not supported in offline mode yet. Try help to see available commands."
        }
        speak(response)
        command = ""
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            background = Background,
            surface = Panel
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))
            Text(
                "J.A.R.V.I.S.",
                color = Cyan,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )
            Text(
                "PERSONAL AI ASSISTANT",
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(55.dp))
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .border(2.dp, Cyan, CircleShape)
                    .padding(12.dp)
                    .border(1.dp, Cyan.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("J", color = Cyan, fontSize = 76.sp, fontWeight = FontWeight.Light)
            }

            Spacer(Modifier.height(22.dp))
            Text("SYSTEM ONLINE", color = Cyan, fontSize = 13.sp, letterSpacing = 3.sp)
            Text(listeningMessage, color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)

            Spacer(Modifier.height(35.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("JARVIS RESPONSE", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(response, color = Color.White, fontSize = 16.sp, lineHeight = 25.sp)
                }
            }

            Spacer(Modifier.height(22.dp))
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Give me a command...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a command for JARVIS")
                            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                        }
                        try {
                            speechLauncher.launch(intent)
                            listeningMessage = "LISTENING..."
                        } catch (_: ActivityNotFoundException) {
                            response = "No speech-recognition service is installed. Install or enable a speech service on your phone."
                            listeningMessage = "VOICE INPUT UNAVAILABLE"
                        }
                    },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("🎙 SPEAK", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                Button(
                    onClick = { executeCommand(command) },
                    modifier = Modifier.weight(1.35f).height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("EXECUTE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { speak(response) }) {
                Text("REPEAT RESPONSE", color = Cyan, letterSpacing = 1.5.sp)
            }

            Spacer(Modifier.weight(1f))
            Text(
                "JARVIS v0.2  |  OFFLINE VOICE + COMMANDS",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
