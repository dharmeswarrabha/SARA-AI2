package com.example.saraai.ui.voice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberPink
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlowingAmber
import com.example.ui.theme.NeonViolet

@Composable
fun SaraOrb(
    status: AssistantStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_anim")

    // Pulse scale animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (status == AssistantStatus.LISTENING) 1.28f else if (status == AssistantStatus.SPEAKING) 1.18f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == AssistantStatus.LISTENING) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Wave ring animation
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringScale"
    )

    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    val orbGradient = when (status) {
        AssistantStatus.LISTENING -> Brush.radialGradient(listOf(CyberPink, NeonViolet, Color.Transparent))
        AssistantStatus.PROCESSING -> Brush.radialGradient(listOf(GlowingAmber, NeonViolet, Color.Transparent))
        AssistantStatus.SPEAKING -> Brush.radialGradient(listOf(ElectricCyan, NeonViolet, Color.Transparent))
        AssistantStatus.ERROR -> Brush.radialGradient(listOf(Color(0xFFFF3366), Color(0xFF880022), Color.Transparent))
        else -> Brush.radialGradient(listOf(ElectricCyan, NeonViolet, Color.Transparent))
    }

    val primaryColor = when (status) {
        AssistantStatus.LISTENING -> CyberPink
        AssistantStatus.PROCESSING -> GlowingAmber
        AssistantStatus.SPEAKING -> ElectricCyan
        AssistantStatus.ERROR -> Color(0xFFFF3366)
        else -> ElectricCyan
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(190.dp)
                .clip(CircleShape)
                .clickable { onClick() }
                .testTag("mic_orb_button")
        ) {
            // Outer Glowing Canvas Rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerPt = center
                val baseRadius = size.minDimension / 2.8f

                // Outer animated shockwave ring
                if (status == AssistantStatus.LISTENING || status == AssistantStatus.SPEAKING) {
                    drawCircle(
                        color = primaryColor.copy(alpha = ringAlpha),
                        radius = baseRadius * ringScale,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                // Inner Glow Halo
                drawCircle(
                    color = primaryColor.copy(alpha = 0.25f),
                    radius = baseRadius * pulseScale * 1.15f
                )
            }

            // Central Glowing Orb Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .scale(pulseScale)
                    .background(orbGradient, shape = CircleShape)
            ) {
                val icon = when (status) {
                    AssistantStatus.LISTENING -> Icons.Default.Mic
                    AssistantStatus.SPEAKING -> Icons.Default.VolumeUp
                    AssistantStatus.ERROR -> Icons.Default.MicOff
                    else -> Icons.Default.Mic
                }

                Icon(
                    imageVector = icon,
                    contentDescription = "Voice Orb",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Status Label underneath Orb
        Text(
            text = when (status) {
                AssistantStatus.LISTENING -> "LISTENING..."
                AssistantStatus.PROCESSING -> "THINKING..."
                AssistantStatus.SPEAKING -> "SPEAKING..."
                AssistantStatus.ERROR -> "TRY AGAIN"
                else -> "TAP TO SPEAK"
            },
            color = primaryColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}
