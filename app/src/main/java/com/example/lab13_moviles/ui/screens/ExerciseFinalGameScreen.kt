package com.example.lab13_moviles.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab13_moviles.ui.theme.Lab13movilesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class BattlePhase(val title: String, val badgeColor: Color) {
    PLAYER_TURN("TU TURNO - ELIGE ACCIÓN", Color(0xFF1565C0)),
    PLAYER_ATTACK("¡CYBER HERO ATACA!", Color(0xFF00897B)),
    PLAYER_ULTI("⚡ ¡SOBRECARGA FINAL!", Color(0xFF7B1FA2)),
    ENEMY_TURN("⚠️ CONTRAATAQUE ENEMIGO", Color(0xFFE65100)),
    VICTORY("🏆 ¡VICTORIA EN LA ARENA!", Color(0xFF2E7D32)),
    DEFEAT("💀 DERROTA - REINTENTA", Color(0xFFC62828))
}

@Composable
fun ExerciseFinalGameScreen(
    modifier: Modifier = Modifier
) {
    val maxHeroHp = 100
    val maxBossHp = 150
    val maxEnergy = 100

    var heroHp by remember { mutableIntStateOf(maxHeroHp) }
    var bossHp by remember { mutableIntStateOf(maxBossHp) }
    var heroEnergy by remember { mutableIntStateOf(40) }
    var potions by remember { mutableIntStateOf(2) }
    var batteries by remember { mutableIntStateOf(1) }

    var battlePhase by remember { mutableStateOf(BattlePhase.PLAYER_TURN) }
    var isBusy by remember { mutableStateOf(false) }
    var isHeroDashing by remember { mutableStateOf(false) }
    var isHeroUltiScale by remember { mutableStateOf(false) }
    var isBossHit by remember { mutableStateOf(false) }
    var isHeroHit by remember { mutableStateOf(false) }
    var isShieldActive by remember { mutableStateOf(false) }
    var isInventoryOpen by remember { mutableStateOf(false) }

    var floatingBannerText by remember { mutableStateOf("") }
    var showFloatingBanner by remember { mutableStateOf(false) }
    var battleLog by remember { mutableStateOf("Combate iniciado contra Mecha-Bot X.") }

    val scope = rememberCoroutineScope()

    // 1. InfiniteTransition: levitación constante + pulso cuando Ulti está lista
    val infiniteTransition = rememberInfiniteTransition(label = "ArenaIdleTransition")
    val idleFloatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "IdleFloatY"
    )
    val ultiGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "UltiGlowAlpha"
    )

    // 2. animateDpAsState + Modifier.offset: desplazamiento y escala de personajes
    val heroOffsetX by animateDpAsState(
        targetValue = if (isHeroDashing) 78.dp else if (isHeroHit) (-16).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "HeroOffsetX"
    )
    val heroSize by animateDpAsState(
        targetValue = if (isHeroUltiScale) 96.dp else 74.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "HeroSize"
    )
    val bossOffsetX by animateDpAsState(
        targetValue = if (isBossHit) 18.dp else if (battlePhase == BattlePhase.ENEMY_TURN) (-60).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "BossOffsetX"
    )
    val bossSize by animateDpAsState(
        targetValue = if (bossHp <= 0) 58.dp else if (bossHp <= 60) 86.dp else 78.dp,
        animationSpec = tween(durationMillis = 450),
        label = "BossSize"
    )

    // 3. animateColorAsState: fondo de arena reactivo y colores de barras de vida
    val arenaFlashColor by animateColorAsState(
        targetValue = when {
            battlePhase == BattlePhase.PLAYER_ULTI -> Color(0xFF4A148C)
            isBossHit -> Color(0xFF3E2723)
            isHeroHit -> Color(0xFF5D101D)
            isShieldActive -> Color(0xFF004D61)
            else -> Color(0xFF101828)
        },
        animationSpec = tween(durationMillis = 300),
        label = "ArenaFlashColor"
    )

    val heroHpFraction by animateFloatAsState(
        targetValue = (heroHp.toFloat() / maxHeroHp).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "HeroHpFraction"
    )
    val bossHpFraction by animateFloatAsState(
        targetValue = (bossHp.toFloat() / maxBossHp).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "BossHpFraction"
    )
    val energyFraction by animateFloatAsState(
        targetValue = (heroEnergy.toFloat() / maxEnergy).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "EnergyFraction"
    )

    val heroHpColor by animateColorAsState(
        targetValue = when {
            heroHp > 55 -> Color(0xFF00E676)
            heroHp > 25 -> Color(0xFFFFB300)
            else -> Color(0xFFFF1744)
        },
        animationSpec = tween(400),
        label = "HeroHpColor"
    )
    val bossHpColor by animateColorAsState(
        targetValue = when {
            bossHp > 80 -> Color(0xFFFF5252)
            bossHp > 40 -> Color(0xFFFF9100)
            else -> Color(0xFFD500F9)
        },
        animationSpec = tween(400),
        label = "BossHpColor"
    )

    suspend fun triggerBanner(text: String) {
        floatingBannerText = text
        showFloatingBanner = true
        delay(850)
        showFloatingBanner = false
    }

    suspend fun executeEnemyTurn() {
        if (bossHp <= 0) {
            battlePhase = BattlePhase.VICTORY
            battleLog = "¡Mecha-Bot X ha sido derrotado!"
            isBusy = false
            return
        }
        battlePhase = BattlePhase.ENEMY_TURN
        delay(350)
        val rawDamage = Random.nextInt(14, 24)
        val actualDamage = if (isShieldActive) (rawDamage / 3).coerceAtLeast(3) else rawDamage

        isHeroHit = true
        heroHp = (heroHp - actualDamage).coerceAtLeast(0)
        battleLog = if (isShieldActive) {
            "🛡️ Escudo absorbió el golpe: solo -$actualDamage HP."
        } else {
            "🤖 Mecha-Bot X contraatacó por -$actualDamage HP."
        }
        launchBannerAsync(scope) { triggerBanner(if (isShieldActive) "🛡️ -$actualDamage" else "💥 -$actualDamage HP") }
        delay(300)
        isHeroHit = false
        isShieldActive = false
        delay(280)

        battlePhase = if (heroHp <= 0) {
            battleLog = "Te quedaste sin HP. ¡Reinicia la batalla!"
            BattlePhase.DEFEAT
        } else {
            BattlePhase.PLAYER_TURN
        }
        isBusy = false
    }

    fun performBasicAttack() {
        if (isBusy || battlePhase != BattlePhase.PLAYER_TURN) return
        isBusy = true
        isInventoryOpen = false
        scope.launch {
            battlePhase = BattlePhase.PLAYER_ATTACK
            val isCrit = Random.nextInt(100) < 30
            val damage = if (isCrit) Random.nextInt(32, 42) else Random.nextInt(18, 27)

            isHeroDashing = true
            delay(200)
            isBossHit = true
            bossHp = (bossHp - damage).coerceAtLeast(0)
            heroEnergy = (heroEnergy + 25).coerceAtMost(maxEnergy)
            battleLog = if (isCrit) "¡Golpe crítico! -$damage DMG a Mecha-Bot X." else "Ataque rápido: -$damage DMG."
            launch { triggerBanner(if (isCrit) "🔥 ¡CRÍTICO -$damage!" else "⚔️ -$damage DMG") }

            delay(240)
            isHeroDashing = false
            isBossHit = false
            delay(260)

            executeEnemyTurn()
        }
    }

    fun performShield() {
        if (isBusy || battlePhase != BattlePhase.PLAYER_TURN) return
        isBusy = true
        isInventoryOpen = false
        scope.launch {
            isShieldActive = true
            heroEnergy = (heroEnergy + 30).coerceAtMost(maxEnergy)
            battleLog = "Escudo de plasma activado (+30 Energía)."
            launch { triggerBanner("🛡️ ¡ESCUDO ACTIVO!") }
            delay(480)
            executeEnemyTurn()
        }
    }

    fun performUltimate() {
        if (isBusy || battlePhase != BattlePhase.PLAYER_TURN || heroEnergy < 60) return
        isBusy = true
        isInventoryOpen = false
        scope.launch {
            battlePhase = BattlePhase.PLAYER_ULTI
            heroEnergy = (heroEnergy - 60).coerceAtLeast(0)
            isHeroUltiScale = true
            delay(220)
            isHeroDashing = true
            delay(180)
            isBossHit = true
            val ultiDamage = 55
            bossHp = (bossHp - ultiDamage).coerceAtLeast(0)
            battleLog = "⚡ ¡Sobrecarga Cyber desatada! -$ultiDamage DMG masivos."
            launch { triggerBanner("⚡ ¡ULTI -$ultiDamage DMG!") }

            delay(320)
            isHeroDashing = false
            isHeroUltiScale = false
            isBossHit = false
            delay(260)

            executeEnemyTurn()
        }
    }

    fun usePotion() {
        if (isBusy || battlePhase != BattlePhase.PLAYER_TURN || potions <= 0) return
        isBusy = true
        potions--
        isInventoryOpen = false
        scope.launch {
            heroHp = (heroHp + 35).coerceAtMost(maxHeroHp)
            battleLog = "🧪 Poción usada: +35 HP restaurados."
            launch { triggerBanner("🧪 +35 HP") }
            delay(500)
            executeEnemyTurn()
        }
    }

    fun useBattery() {
        if (isBusy || battlePhase != BattlePhase.PLAYER_TURN || batteries <= 0) return
        isBusy = true
        batteries--
        isInventoryOpen = false
        scope.launch {
            heroEnergy = (heroEnergy + 45).coerceAtMost(maxEnergy)
            battleLog = "🔋 Batería cuántica: +45 Energía."
            launch { triggerBanner("🔋 +45 ENERGÍA") }
            delay(450)
            isBusy = false
        }
    }

    fun resetBattle() {
        heroHp = maxHeroHp
        bossHp = maxBossHp
        heroEnergy = 40
        potions = 2
        batteries = 1
        isShieldActive = false
        isHeroDashing = false
        isHeroUltiScale = false
        isBossHit = false
        isHeroHit = false
        isInventoryOpen = false
        showFloatingBanner = false
        isBusy = false
        battlePhase = BattlePhase.PLAYER_TURN
        battleLog = "Nueva partida iniciada. ¡Prepárate!"
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Encabezado compacto
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ejercicio Final • Prototipo Videojuego",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cyber Arena RPG",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                OutlinedButton(
                    onClick = { resetBattle() },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Reiniciar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Banner de estado del combate con AnimatedContent
        AnimatedContent(
            targetState = battlePhase,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInVertically { -it / 2 }) togetherWith
                    (fadeOut(tween(200)) + slideOutVertically { it / 2 }) using
                    SizeTransform(clip = false)
            },
            label = "BattlePhaseBanner"
        ) { phase ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = phase.badgeColor
            ) {
                Text(
                    text = phase.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                )
            }
        }

        // Arena de Combate (Combina InfiniteTransition + Offset + Size + Color + AnimatedVisibility)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .shadow(10.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(arenaFlashColor, Color(0xFF090D16))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            // Barras de HP superiores
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBar(
                    label = "HERO HP: $heroHp/$maxHeroHp",
                    fraction = heroHpFraction,
                    barColor = heroHpColor,
                    modifier = Modifier.weight(1f)
                )
                StatBar(
                    label = "BOSS HP: $bossHp/$maxBossHp",
                    fraction = bossHpFraction,
                    barColor = bossHpColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // Personajes enfrentados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 26.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cyber Hero (con Escudo AnimatedVisibility + Offset + Size + Levitación)
                Box(
                    modifier = Modifier
                        .offset(x = heroOffsetX, y = idleFloatY.dp)
                        .size(heroSize + 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Escudo orbital con AnimatedVisibility
                    this@Row.AnimatedVisibility(
                        visible = isShieldActive,
                        enter = scaleIn(tween(260)) + fadeIn(tween(260)),
                        exit = scaleOut(tween(260)) + fadeOut(tween(260))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(heroSize + 16.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color(0xFF00E5FF), CircleShape)
                                .background(Color(0x3300E5FF))
                        )
                    }

                    // Cuerpo del Héroe
                    Box(
                        modifier = Modifier
                            .size(heroSize)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = if (isHeroHit) {
                                        listOf(Color(0xFFD50000), Color(0xFFFF5252))
                                    } else {
                                        listOf(Color(0xFF00B0FF), Color(0xFF2962FF))
                                    }
                                )
                            )
                            .border(
                                width = if (heroEnergy >= 60) 2.5.dp else 1.dp,
                                color = if (heroEnergy >= 60) {
                                    Color(0xFFE040FB).copy(alpha = ultiGlowAlpha)
                                } else {
                                    Color.White.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (heroHp <= 0) "😵" else "🥷",
                            fontSize = if (isHeroUltiScale) 38.sp else 30.sp
                        )
                    }
                }

                // Mecha-Bot X (Boss con AnimatedContent de estado + Offset + Size)
                Box(
                    modifier = Modifier
                        .offset(x = bossOffsetX, y = (-idleFloatY).dp)
                        .size(bossSize)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = if (isBossHit) {
                                    listOf(Color(0xFFFFAB00), Color(0xFFFF3D00))
                                } else {
                                    listOf(Color(0xFF424242), Color(0xFF212121))
                                }
                            )
                        )
                        .border(2.dp, Color(0xFFFF5252).copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = when {
                            bossHp <= 0 -> "💥"
                            isBossHit -> "⚡"
                            bossHp <= 60 -> "😈"
                            else -> "🤖"
                        },
                        transitionSpec = {
                            (fadeIn(tween(150)) + scaleIn(initialScale = 0.7f)) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "BossFaceTransition"
                    ) { emoji ->
                        Text(text = emoji, fontSize = 34.sp)
                    }
                }
            }

            // Banner flotante de daño/curación con AnimatedVisibility
            androidx.compose.animation.AnimatedVisibility(
                visible = showFloatingBanner,
                enter = fadeIn(tween(180)) + slideInVertically { it / 2 } + scaleIn(initialScale = 0.8f),
                exit = fadeOut(tween(240)) + slideOutVertically { -it / 2 },
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.8f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = floatingBannerText,
                        color = Color(0xFFFFEA00),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Barra de Energía del Héroe + Log inferior
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ENERGÍA ULTI: $heroEnergy/$maxEnergy",
                        color = Color(0xFFCE93D8),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (heroEnergy >= 60) "⚡ ULTI LISTA" else "Necesitas 60",
                        color = if (heroEnergy >= 60) Color(0xFFE040FB) else Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(energyFraction)
                            .fillMaxHeight()
                            .background(Color(0xFFE040FB))
                    )
                }
                Text(
                    text = battleLog,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        // Controles de combate
        val canAct = !isBusy && battlePhase == BattlePhase.PLAYER_TURN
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
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { performBasicAttack() },
                        enabled = canAct,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                    ) {
                        Text("⚔️ Atacar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { performShield() },
                        enabled = canAct,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00838F))
                    ) {
                        Text("🛡️ Escudo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { performUltimate() },
                        enabled = canAct && heroEnergy >= 60,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
                    ) {
                        Text("⚡ Ulti (60)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { isInventoryOpen = !isInventoryOpen },
                        enabled = canAct,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isInventoryOpen) "Cerrar 🎒" else "🎒 Mochila",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Mochila desplegable con AnimatedVisibility (expandVertically + fadeIn)
                AnimatedVisibility(
                    visible = isInventoryOpen,
                    enter = fadeIn(tween(250)) + expandVertically(tween(280)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(250))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { usePotion() },
                            enabled = canAct && potions > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("🧪 Poción ($potions)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { useBattery() },
                            enabled = canAct && batteries > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00))
                        ) {
                            Text("🔋 Energía ($batteries)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun launchBannerAsync(
    scope: kotlinx.coroutines.CoroutineScope,
    block: suspend () -> Unit
) {
    scope.launch { block() }
}

@Composable
private fun StatBar(
    label: String,
    fraction: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color.White.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(barColor)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExerciseFinalGameScreenPreview() {
    Lab13movilesTheme {
        ExerciseFinalGameScreen()
    }
}
