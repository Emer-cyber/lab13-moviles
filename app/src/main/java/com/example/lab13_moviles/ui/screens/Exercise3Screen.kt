package com.example.lab13_moviles.ui.screens

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab13_moviles.ui.theme.Lab13movilesTheme

enum class ModifierOrderMode(val label: String, val codeSnippet: String) {
    OFFSET_THEN_SIZE(
        label = "1) offset → size → background",
        codeSnippet = "Modifier\n  .offset(x, y)\n  .size(size)\n  .background(...)"
    ),
    SIZE_BACKGROUND_THEN_OFFSET(
        label = "2) size → background → offset",
        codeSnippet = "Modifier\n  .size(size)\n  .background(base)\n  .offset(x, y)\n  .background(inner)"
    )
}

enum class SizePositionAnimSpeed(val label: String) {
    SPRING_BOUNCY("Spring (Rebote)"),
    TWEEN_SMOOTH("Tween (600 ms)"),
    TWEEN_SLOW("Tween Lento (1300 ms)")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Exercise3Screen(
    modifier: Modifier = Modifier
) {
    var isMovedAndExpanded by remember { mutableStateOf(false) }
    var orderMode by remember { mutableStateOf(ModifierOrderMode.OFFSET_THEN_SIZE) }
    var animSpeed by remember { mutableStateOf(SizePositionAnimSpeed.SPRING_BOUNCY) }

    val animSpec: AnimationSpec<Dp> = remember(animSpeed) {
        when (animSpeed) {
            SizePositionAnimSpeed.SPRING_BOUNCY -> spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
            SizePositionAnimSpeed.TWEEN_SMOOTH -> tween(durationMillis = 600)
            SizePositionAnimSpeed.TWEEN_SLOW -> tween(durationMillis = 1300)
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
                    text = "Laboratorio 13 - Ejercicio 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Animación de Tamaño y Posición",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Usa animateDpAsState y Modifier.offset para mover y escalar un cuadro, observando cómo influye el orden de los modificadores.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                )
            }
        }

        // Escenario interactivo responsivo con BoxWithConstraints
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(12.dp)
        ) {
            val smallSize = 76.dp
            val largeSize = 136.dp
            val maxMoveX = (maxWidth - largeSize - 8.dp).coerceAtLeast(48.dp)
            val maxMoveY = (maxHeight - largeSize - 8.dp).coerceAtLeast(40.dp)

            val animatedSize by animateDpAsState(
                targetValue = if (isMovedAndExpanded) largeSize else smallSize,
                animationSpec = animSpec,
                label = "BoxSizeAnimation"
            )
            val animatedOffsetX by animateDpAsState(
                targetValue = if (isMovedAndExpanded) maxMoveX else 0.dp,
                animationSpec = animSpec,
                label = "BoxOffsetXAnimation"
            )
            val animatedOffsetY by animateDpAsState(
                targetValue = if (isMovedAndExpanded) maxMoveY else 0.dp,
                animationSpec = animSpec,
                label = "BoxOffsetYAnimation"
            )

            // Indicador sutil del origen (0, 0) y los valores animados en tiempo real
            Text(
                text = "Origen (0dp, 0dp)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.TopStart)
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Text(
                    text = "size=${animatedSize.value.toInt()}dp | offset=(${animatedOffsetX.value.toInt()}dp, ${animatedOffsetY.value.toInt()}dp)",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            val boxGradient = Brush.linearGradient(
                colors = listOf(Color(0xFF7B1FA2), Color(0xFFE91E63))
            )

            if (orderMode == ModifierOrderMode.OFFSET_THEN_SIZE) {
                // Orden 1: offset primero -> desplaza todo el cuadro completo (tamaño, sombra, fondo y texto)
                Box(
                    modifier = Modifier
                        .offset(x = animatedOffsetX, y = animatedOffsetY)
                        .size(animatedSize)
                        .shadow(10.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(boxGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isMovedAndExpanded) "Grande\nDesplazado" else "Inicio",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isMovedAndExpanded) 15.sp else 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Orden 2: size y primer background antes de offset ->
                // la base gris queda en (0,0) creciendo en tamaño, mientras offset desplaza la capa/contenido posterior
                Box(
                    modifier = Modifier
                        .size(animatedSize)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .offset(x = animatedOffsetX, y = animatedOffsetY)
                        .background(
                            brush = boxGradient,
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Capa\nDesplazada",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isMovedAndExpanded) 14.sp else 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Botón principal de movimiento + cambio de tamaño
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
                    onClick = { isMovedAndExpanded = !isMovedAndExpanded },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMovedAndExpanded) Color(0xFFC2185B) else Color(0xFF6A1B9A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp)
                ) {
                    Text(
                        text = if (isMovedAndExpanded) "Regresar y Reducir Cuadro" else "Mover y Agrandar Cuadro",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Experimento: Orden de modificadores y tipo de animación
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
                    text = "Orden de Modificadores (Punto 3):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModifierOrderMode.entries.forEach { mode ->
                        FilterChip(
                            selected = (orderMode == mode),
                            onClick = { orderMode = mode },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = orderMode.codeSnippet,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (orderMode == ModifierOrderMode.OFFSET_THEN_SIZE) {
                                "Al colocar .offset() antes de .size() y .background(), todo el cuadro se traslada completo a la nueva coordenada."
                            } else {
                                "Al colocar .size() y el primer .background() antes de .offset(), el contorno base queda en (0,0) y .offset() solo desplaza el fondo/contenido posterior."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }

                Text(
                    text = "Especificación de Animación:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SizePositionAnimSpeed.entries.forEach { speed ->
                        FilterChip(
                            selected = (animSpeed == speed),
                            onClick = { animSpeed = speed },
                            label = { Text(speed.label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Exercise3ScreenPreview() {
    Lab13movilesTheme {
        Exercise3Screen()
    }
}
