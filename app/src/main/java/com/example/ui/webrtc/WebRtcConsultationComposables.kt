package com.example.ui.webrtc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VitalsEntity
import kotlinx.coroutines.delay

data class WebRtcChatMessage(
    val sender: String,
    val text: String,
    val time: String,
    val isDoctor: Boolean
)

@Composable
fun WebRtcVideoCallViewport(
    isDoctorView: Boolean,
    isCallActive: Boolean,
    isMuted: Boolean,
    isVideoOn: Boolean,
    isFrontCamera: Boolean,
    isScreenSharing: Boolean,
    latestVitals: VitalsEntity?,
    onToggleCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit,
    onFlipCamera: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onOpenRx: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Call duration timer state
    var secondsElapsed by remember { mutableStateOf(145) } // simulated ongoing session timer
    LaunchedEffect(isCallActive) {
        if (isCallActive) {
            while (true) {
                delay(1000)
                secondsElapsed++
            }
        } else {
            secondsElapsed = 0
        }
    }

    val formatTime = remember(secondsElapsed) {
        val mins = secondsElapsed / 60
        val secs = secondsElapsed % 60
        String.format("%02d:%02d", mins, secs)
    }

    var showChatDrawer by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    val chatMessages = remember {
        mutableStateListOf(
            WebRtcChatMessage("FME Jason Vance", "Connected patient IoT sensors. Vitals updating live.", "12:30 PM", false),
            WebRtcChatMessage("Dr. Marcus Thorne", "Good afternoon Eleanor, I see your potassium level in the latest report.", "12:31 PM", true),
            WebRtcChatMessage("Eleanor Vance", "Hello Doctor, I felt slightly fatigued this morning.", "12:31 PM", false)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF4F46E5).copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isCallActive) {
                // Background Main Video Stream
                if (isScreenSharing) {
                    // Screen Share Mode (EHR Chart / Lab Report Viewport)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1E1B4B))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF818CF8), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.ScreenShare, contentDescription = null, tint = Color(0xFF818CF8))
                                    Text("WebRTC Active Screen Share — Vault Report & ECG", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Shared Stream: Comprehensive Metabolic Panel (Jul 2026)", color = Color(0xFF93C5FD), fontSize = 11.sp)
                                Text("• Potassium: 3.1 mEq/L (Critical Low)", color = Color(0xFFFCA5A5), fontSize = 11.sp)
                                Text("• Fasting Glucose: 138 mg/dL (Elevated)", color = Color(0xFFFDE68A), fontSize = 11.sp)
                                Text("• Hemoglobin: 11.2 g/dL (Mild Anemia)", color = Color(0xFFE2E8F0), fontSize = 11.sp)
                            }
                        }
                    }
                } else if (isVideoOn) {
                    // Active Remote Video Stream Container
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1E293B),
                                        Color(0xFF0F172A),
                                        Color(0xFF020617)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Simulated Remote Participant Graphic / Video Avatar Feed
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4F46E5).copy(alpha = 0.25f))
                                    .border(2.dp, Color(0xFF818CF8), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isDoctorView) "🩺" else "👤",
                                    fontSize = 44.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isDoctorView) "Eleanor Vance (Patient)" else "Dr. Marcus Thorne (Cardiologist)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "WebRTC P2P Direct • 1080p 60fps • DTLS-SRTP Encrypted",
                                color = Color(0xFF4ADE80),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )

                            // Live Voice Audio Waveform Animation Simulation
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(7) { index ->
                                    val barHeight = remember(secondsElapsed, index) { (8 + (index * 5 + secondsElapsed * 3) % 18).dp }
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF818CF8))
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Video Turned Off State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF020617)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF334155)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Camera Stream Paused", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Voice Audio Active • Tap camera icon to re-enable video", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                }

                // Top Header Overlay Bar (Status, Duration & 3-Way Indicator)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Live Call Duration & WebRTC Quality Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                            )
                            Text(formatTime, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("• HD", color = Color(0xFF38BDF8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // 3-Way Tele-Consultation Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF4F46E5).copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text("3-Way Sync: Doctor + Patient + FME", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Floating Picture-in-Picture (PiP) Local Camera Preview (Top Right)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 12.dp)
                        .size(width = 100.dp, height = 135.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                        .testTag("pip_camera_preview"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideoOn) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(if (isDoctorView) "👨‍⚕️" else "🙋‍♀️", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (isDoctorView) "Dr. Marcus" else "You",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isFrontCamera) "Front Cam" else "Rear Cam",
                                color = Color(0xFF94A3B8),
                                fontSize = 8.sp
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Text("Muted", color = Color.Gray, fontSize = 9.sp)
                        }
                    }
                }

                // Floating Live IoT Vitals Card Overlay (Bottom Left)
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 64.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Sensors, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(12.dp))
                            Text("IoT Live Vitals", color = Color(0xFF38BDF8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("BP: ${latestVitals?.bloodPressureSystolic ?: 135}/${latestVitals?.bloodPressureDiastolic ?: 85}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("HR: ${latestVitals?.heartRateBpm ?: 78} BPM", color = Color(0xFF818CF8), fontSize = 10.sp)
                        Text("SpO2: ${latestVitals?.spo2Percentage ?: 98}%", color = Color(0xFF4ADE80), fontSize = 10.sp)
                    }
                }

                // In-Call WebRTC Bottom Action Control Toolbar
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = Color.Black.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mute Mic Toggle
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isMuted) Color(0xFFEF4444) else Color(0xFF334155))
                                .testTag("webrtc_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mute",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Toggle Camera Video
                        IconButton(
                            onClick = onToggleVideo,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (!isVideoOn) Color(0xFFEF4444) else Color(0xFF334155))
                                .testTag("webrtc_video_button")
                        ) {
                            Icon(
                                imageVector = if (isVideoOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Flip Camera (Front/Rear)
                        IconButton(
                            onClick = onFlipCamera,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF334155))
                                .testTag("webrtc_flip_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cameraswitch,
                                contentDescription = "Flip Camera",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Screen Share
                        IconButton(
                            onClick = onToggleScreenShare,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isScreenSharing) Color(0xFF4F46E5) else Color(0xFF334155))
                                .testTag("webrtc_screen_share_button")
                        ) {
                            Icon(
                                imageVector = if (isScreenSharing) Icons.Default.StopScreenShare else Icons.Default.ScreenShare,
                                contentDescription = "Screen Share",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // In-Call Chat Drawer Toggle
                        IconButton(
                            onClick = { showChatDrawer = !showChatDrawer },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (showChatDrawer) Color(0xFF0284C7) else Color(0xFF334155))
                                .testTag("webrtc_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "In-Call Chat",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Doctor Prescription Drawer Trigger (Doctor View Only)
                        if (isDoctorView && onOpenRx != null) {
                            IconButton(
                                onClick = onOpenRx,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF059669))
                                    .testTag("webrtc_rx_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "New Rx",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Hang Up / End Call
                        IconButton(
                            onClick = onToggleCall,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .testTag("webrtc_end_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "End Call",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // In-Call WebRTC Live Chat Drawer Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = showChatDrawer,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 60.dp)
                ) {
                    Surface(
                        color = Color(0xFF0F172A).copy(alpha = 0.95f),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("In-Call WebRTC Encrypted Messages", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                IconButton(onClick = { showChatDrawer = false }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(chatMessages) { msg ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (msg.isDoctor) Color(0xFF4F46E5).copy(alpha = 0.3f) else Color(0xFF334155))
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Text(msg.sender, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                Text(msg.time, color = Color.Gray, fontSize = 9.sp)
                                            }
                                            Text(msg.text, color = Color.White, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text("Type message...", color = Color.Gray, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("webrtc_chat_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                IconButton(
                                    onClick = {
                                        if (chatInput.isNotBlank()) {
                                            val senderName = if (isDoctorView) "Dr. Marcus Thorne" else "Eleanor Vance"
                                            chatMessages.add(WebRtcChatMessage(senderName, chatInput, "12:35 PM", isDoctorView))
                                            chatInput = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4F46E5))
                                        .testTag("webrtc_chat_send_button")
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

            } else {
                // Call Offline / Idle Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4F46E5).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color(0xFFA5F3FC),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isDoctorView) "Doctor Tele-Consultation Studio" else "Patient Video Consultation Hub",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Encrypted WebRTC P2P direct audio/video streaming with 3-way FME connectivity & live IoT vitals sync.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onToggleCall,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF22C55E),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(48.dp)
                            .testTag("start_webrtc_call_button")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start WebRTC Video Consultation", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
