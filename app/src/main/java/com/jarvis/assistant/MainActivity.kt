package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF07111F)
private val Panel = Color(0xFF101F30)
private val Cyan = Color(0xFF42D9F5)
private val Muted = Color(0xFF91A9BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JarvisScreen()
        }
    }
}

@Composable
fun JarvisScreen() {
    var command by remember { mutableStateOf("") }
    var response by remember {
        mutableStateOf("All systems online. How may I assist you?")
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

            Spacer(Modifier.height(65.dp))

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .border(2.dp, Cyan, CircleShape)
                    .padding(12.dp)
                    .border(1.dp, Cyan.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "J",
                    color = Cyan,
                    fontSize = 76.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "SYSTEM ONLINE",
                color = Cyan,
                fontSize = 13.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(45.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "JARVIS RESPONSE",
                        color = Cyan,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        response,
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 25.sp
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Give me a command...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    response = if (command.isBlank()) {
                        "Please enter a command, sir."
                    } else {
                        "Command received: $command. AI connection will be added in the next phase."
                    }
                    command = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "EXECUTE COMMAND",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                "JARVIS v0.1  |  INITIALIZING",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
