package com.example.proyectocircuitkiosk.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectocircuitkiosk.ui.theme.PcbDarkSlate
import com.example.proyectocircuitkiosk.ui.theme.PcbEmerald
import com.example.proyectocircuitkiosk.ui.theme.PcbGoldPad
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.proyectocircuitkiosk.R

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    var iniciarAnimacion by remember { mutableStateOf(false) }

    val escala by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0.75f,
        animationSpec = tween(durationMillis = 700),
        label = "escalaLogo"
    )
    val opacidad by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "opacidadLogo"
    )

    LaunchedEffect(Unit) {
        iniciarAnimacion = true
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PcbEmerald),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(escala)
                .alpha(opacidad)
                .padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PcbDarkSlate.copy(alpha = 0.15f),
                modifier = Modifier.size(110.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Logo CircuitKiosk",
                        modifier = Modifier.size(96.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Voltix",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Tu tienda de confianza",
                color = Color(0xFF0F172A),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            LinearProgressIndicator(
                color = PcbGoldPad,
                trackColor = Color(0xFF1E293B),
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
            )
        }
    }
}