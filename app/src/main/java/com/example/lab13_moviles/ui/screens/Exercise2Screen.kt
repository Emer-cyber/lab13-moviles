package com.example.lab13_moviles.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab13_moviles.ui.theme.Lab13movilesTheme
import kotlin.math.roundToInt

enum class ColorAnimationMode(val label: String) {
    TWEEN("Tween (Duración y Easing)"),
    SPRING("Spring (Física de Resorte)")
}

enum class TweenEasingOption(val label: String, val easing: Easing) {
    FAST_OUT_SLOW_IN("FastOutSlowIn", FastOutSlowInEasing),
    LINEAR("Linear", LinearEasing),
    LINEAR_OUT_SLOW_IN("LinearOutSlowIn", LinearOutSlowInEasing)
}

enum class SpringStiffnessOption(val label: String, val stiffness: Float) {
    VERY_LOW("Muy Baja", Spring.StiffnessVeryLow),
    LOW("Baja", Spring.StiffnessLow),
    MEDIUM("Media", Spring.StiffnessMedium),
    HIGH("Alta", Spring.StiffnessHigh)
}

enum class SpringDampingOption(val label: String, val damping: Float) {
    NO_BOUNCY("Sin rebote", Spring.DampingRatioNoBouncy),
    LOW_BOUNCY("Rebote bajo", Spring.DampingRatioLowBouncy),
    MEDIUM_BOUNCY("Rebote medio", Spring.DampingRatioMediumBouncy),
    HIGH_BOUNCY("Rebote alto", Spring.DampingRatioHighBouncy)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Exercise2Screen(
    modifier: Modifier = Modifier
) {
    val blueColor = Color(0xFF1565C0)
    val greenColor = Color(0xFF2E7D32)

    var isBlue by remember { mutableStateOf(true) }
    var animationMode by remember { mutableStateOf(ColorAnimationMode.TWEEN) }

    // Parámetros de Tween
    var tweenDurationMs by remember { mutableFloatStateOf(900f) }
    var selectedEasing by remember { mutableStateOf(TweenEasingOption.FAST_OUT_SLOW_IN) }

    // Parámetros de Spring
    var selectedStiffness by remember { mutableStateOf(SpringStiffnessOption.LOW) }
    var selectedDamping by remember { mutableStateOf(SpringDampingOption.MEDIUM_BOUNCY) }

    val targetColor = if (isBlue) blueColor else greenColor
    val durationInt = tweenDurationMs.toInt()

    val animatedBoxColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = when (animationMode) {
            ColorAnimationMode.TWEEN -> tween(
                durationMillis = durationInt,
                easing = selectedEasing.easing
            )
            ColorAnimationMode.SPRING -> spring(
                dampingRatio = selectedDamping.damping,
                stiffness = selectedStiffness.stiffness
            )
        },
        label = "BoxBackgroundColorAnimation"
    )

    val red = (animatedBoxColor.red * 255).roundToInt().coerceIn(0, 255)
    val green = (animatedBoxColor.green * 255).roundToInt().coerceIn(0, 255)
    val blue = (animatedBoxColor.blue * 255).roundToInt().coerceIn(0, 255)
    val hexString = String.format("#%02X%02X%02X", red, green, blue)

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Laboratorio 13 - Ejercicio 2",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cambio de Color con animateColorAsState",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Crea transiciones suaves y continuas entre azul y verde experimentando con especificaciones tween y spring.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                )
            }
        }

        // Cuadro con color animado continuamente
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(animatedBoxColor)
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable { isBlue = !isBlue }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = if (isBlue) "OBJETIVO: AZUL" else "OBJETIVO: VERDE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = hexString,
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "RGB($red, $green, $blue)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Toca el cuadro o presiona el botón para animar",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }

        // Botón principal de cambio de color
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { isBlue = !isBlue },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBlue) greenColor else blueColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp)
                ) {
                    Text(
                        text = if (isBlue) "Cambiar a Verde" else "Cambiar a Azul",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(animatedBoxColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Especificación activa: ${if (animationMode == ColorAnimationMode.TWEEN) "tween(${durationInt}ms)" else "spring()"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Selector entre Tween y Spring
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Especificación de Animación (animationSpec):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ColorAnimationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = (animationMode == mode),
                            onClick = { animationMode = mode },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                if (animationMode == ColorAnimationMode.TWEEN) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Duración (durationMillis):",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "$durationInt ms",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = tweenDurationMs,
                            onValueChange = { tweenDurationMs = it },
                            valueRange = 200f..2500f,
                            steps = 22
                        )

                        Text(
                            text = "Curva de interpolación (Easing):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TweenEasingOption.entries.forEach { option ->
                                FilterChip(
                                    selected = (selectedEasing == option),
                                    onClick = { selectedEasing = option },
                                    label = { Text(option.label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Rigidez (Stiffness):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SpringStiffnessOption.entries.forEach { option ->
                                FilterChip(
                                    selected = (selectedStiffness == option),
                                    onClick = { selectedStiffness = option },
                                    label = { Text(option.label, fontSize = 12.sp) }
                                )
                            }
                        }

                        Text(
                            text = "Amortiguación / Rebote (DampingRatio):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SpringDampingOption.entries.forEach { option ->
                                FilterChip(
                                    selected = (selectedDamping == option),
                                    onClick = { selectedDamping = option },
                                    label = { Text(option.label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Exercise2ScreenPreview() {
    Lab13movilesTheme {
        Exercise2Screen()
    }
}
