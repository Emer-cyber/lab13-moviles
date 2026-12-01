package com.example.lab13_moviles.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab13_moviles.ui.theme.Lab13movilesTheme
import kotlinx.coroutines.delay

enum class ContentUiState(val label: String) {
    CARGANDO("Cargando"),
    CONTENIDO("Contenido"),
    ERROR("Error")
}

enum class ContentTransitionStyle(val label: String) {
    FADE_CUSTOM("FadeIn / FadeOut"),
    FADE_SCALE("Fade + Scale"),
    FADE_SLIDE("Fade + Slide")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Exercise4Screen(
    modifier: Modifier = Modifier
) {
    var currentState by remember { mutableStateOf(ContentUiState.CARGANDO) }
    var transitionStyle by remember { mutableStateOf(ContentTransitionStyle.FADE_CUSTOM) }
    var enterDurationMs by remember { mutableFloatStateOf(700f) }
    var exitDurationMs by remember { mutableFloatStateOf(400f) }
    var autoSimulateTrigger by remember { mutableIntStateOf(0) }
    var simulateShouldFail by remember { mutableStateOf(false) }

    val enterMillis = enterDurationMs.toInt()
    val exitMillis = exitDurationMs.toInt()

    // Flujo asíncrono simulado cuando el usuario presiona "Simular Flujo"
    LaunchedEffect(autoSimulateTrigger) {
        if (autoSimulateTrigger > 0) {
            currentState = ContentUiState.CARGANDO
            delay(1400L)
            currentState = if (simulateShouldFail) ContentUiState.ERROR else ContentUiState.CONTENIDO
            simulateShouldFail = !simulateShouldFail
        }
    }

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
                    text = "Laboratorio 13 - Ejercicio 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cambio de Contenido con AnimatedContent",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Transiciona suavemente entre los estados Cargando, Contenido y Error con tiempos personalizados de fadeIn y fadeOut.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                )
            }
        }

        // Selector manual de los 3 estados y simulación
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Seleccionar Estado:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ContentUiState.entries.forEach { state ->
                        val isSelected = currentState == state
                        Button(
                            onClick = { currentState = state },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) {
                                    when (state) {
                                        ContentUiState.CARGANDO -> Color(0xFF1976D2)
                                        ContentUiState.CONTENIDO -> Color(0xFF2E7D32)
                                        ContentUiState.ERROR -> Color(0xFFC62828)
                                    }
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = state.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { autoSimulateTrigger++ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Simular Carga Automática (Cargando → ${if (simulateShouldFail) "Error" else "Contenido"})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Contenedor animado con AnimatedContent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = currentState,
                transitionSpec = {
                    val enterFloatSpec = tween<Float>(durationMillis = enterMillis)
                    val exitFloatSpec = tween<Float>(durationMillis = exitMillis)
                    val enterOffsetSpec = tween<IntOffset>(durationMillis = enterMillis)
                    val exitOffsetSpec = tween<IntOffset>(durationMillis = exitMillis)

                    val transform = when (transitionStyle) {
                        ContentTransitionStyle.FADE_CUSTOM -> {
                            fadeIn(animationSpec = enterFloatSpec) togetherWith
                                fadeOut(animationSpec = exitFloatSpec)
                        }
                        ContentTransitionStyle.FADE_SCALE -> {
                            (fadeIn(animationSpec = enterFloatSpec) +
                                scaleIn(initialScale = 0.88f, animationSpec = enterFloatSpec)) togetherWith
                                (fadeOut(animationSpec = exitFloatSpec) +
                                    scaleOut(targetScale = 0.88f, animationSpec = exitFloatSpec))
                        }
                        ContentTransitionStyle.FADE_SLIDE -> {
                            (fadeIn(animationSpec = enterFloatSpec) +
                                slideInHorizontally(
                                    initialOffsetX = { fullWidth -> fullWidth / 3 },
                                    animationSpec = enterOffsetSpec
                                )) togetherWith
                                (fadeOut(animationSpec = exitFloatSpec) +
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                        animationSpec = exitOffsetSpec
                                    ))
                        }
                    }

                    transform.using(SizeTransform(clip = false))
                },
                label = "UiStateAnimatedContent"
            ) { state ->
                when (state) {
                    ContentUiState.CARGANDO -> LoadingStateCard()
                    ContentUiState.CONTENIDO -> LoadedContentCard(
                        onReload = { autoSimulateTrigger++ }
                    )
                    ContentUiState.ERROR -> ErrorStateCard(
                        onRetry = {
                            simulateShouldFail = false
                            autoSimulateTrigger++
                        }
                    )
                }
            }
        }

        // Configuración de tiempos personalizados de entrada y salida
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Estilo y Tiempos de Transición:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ContentTransitionStyle.entries.forEach { style ->
                        FilterChip(
                            selected = (transitionStyle == style),
                            onClick = { transitionStyle = style },
                            label = { Text(style.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Entrada (fadeIn):",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$enterMillis ms",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = enterDurationMs,
                    onValueChange = { enterDurationMs = it },
                    valueRange = 150f..1500f,
                    steps = 12
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Salida (fadeOut):",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$exitMillis ms",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = exitDurationMs,
                    onValueChange = { exitDurationMs = it },
                    valueRange = 150f..1500f,
                    steps = 12
                )
            }
        }
    }
}

@Composable
private fun LoadingStateCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = Color(0xFF1565C0),
                strokeWidth = 4.dp,
                modifier = Modifier.size(46.dp)
            )
            Text(
                text = "Cargando información...",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D47A1)
            )
            Text(
                text = "Por favor espera mientras sincronizamos los datos del módulo.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LoadedContentCard(onReload: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF2E7D32),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "Contenido Cargado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Los recursos de animación y el perfil del usuario se recibieron correctamente en 120 ms.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onReload,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Actualizar Datos", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ErrorStateCard(onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFEBEE)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFC62828),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "!",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Text(
                text = "Ocurrió un Error",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB71C1C)
            )
            Text(
                text = "No se pudo conectar con el servicio remoto (Timeout 504). Verifica tu red e intenta nuevamente.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC62828),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Reintentar", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Exercise4ScreenPreview() {
    Lab13movilesTheme {
        Exercise4Screen()
    }
}
