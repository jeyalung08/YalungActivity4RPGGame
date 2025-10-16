package ph.edu.auf.emman.yalung.yalungactivity4rpggame

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

fun getSkillIconResId(skillId: String): Int {
    return when {
        skillId.contains("attack") -> R.drawable.ic_sword
        skillId.contains("block") -> R.drawable.ic_shield
        skillId.contains("heal") -> R.drawable.ic_heal
        else -> R.drawable.ic_sword
    }
}

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val player by remember { mutableStateOf(viewModel.player) }
    val enemy by remember { mutableStateOf(viewModel.enemy) }

    val playerHealth by player.health.collectAsStateWithLifecycle()
    val enemyHealth by enemy.health.collectAsStateWithLifecycle()

    val isPlayerBlocking by player.isBlocking.collectAsStateWithLifecycle()
    val isEnemyBlocking by enemy.isBlocking.collectAsStateWithLifecycle()

    val playerCooldowns by viewModel.playerCooldowns.collectAsStateWithLifecycle()
    val enemyCooldowns by viewModel.enemyCooldowns.collectAsStateWithLifecycle()

    val combatLog by viewModel.combatLog.collectAsStateWithLifecycle()
    val isGameRunning by viewModel.isGameRunning.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D333B))
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_castle),
            contentDescription = "Castle Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 220.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CharacterDisplay(
                    character = player,
                    currentHealth = playerHealth,
                    isBlocking = isPlayerBlocking,
                    isPlayer = true,
                    modifier = Modifier.weight(1f)
                )
                CharacterDisplay(
                    character = enemy,
                    currentHealth = enemyHealth,
                    isBlocking = isEnemyBlocking,
                    isPlayer = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Top
            ) {
                StatsAndCooldownsCard(
                    character = player,
                    currentHealth = playerHealth,
                    cooldowns = playerCooldowns,
                    modifier = Modifier.weight(1f)
                )
                StatsAndCooldownsCard(
                    character = enemy,
                    currentHealth = enemyHealth,
                    cooldowns = enemyCooldowns,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (!isGameRunning) viewModel.startGame()
                        else viewModel.pauseGame()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isGameRunning) Color.Gray else Color(0xFF4CAF50)),
                    enabled = player.isAlive && enemy.isAlive
                ) {
                    Text(if (isGameRunning) "PAUSE" else "START", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.pauseGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    enabled = isGameRunning && player.isAlive && enemy.isAlive
                ) {
                    Text("PAUSE", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.resetGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("RESET", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CombatLogView(
                logs = combatLog,
                modifier = Modifier.weight(1f)
            )

            if (!isGameRunning && player.isAlive != enemy.isAlive) {
                val winner = if (player.isAlive) player.name else enemy.name
                VictoryDialog(winnerName = winner) {
                    viewModel.resetGame()
                }
            }
        }
    }
}

@Composable
fun CharacterDisplay(
    character: ph.edu.auf.emman.yalung.yalungactivity4rpggame.Character,
    currentHealth: Int,
    isBlocking: Boolean,
    isPlayer: Boolean,
    modifier: Modifier = Modifier
) {
    val imageRes = if(isPlayer) R.drawable.ic_knight else R.drawable.ic_dragon

    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = character.name,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(3.dp, MaterialTheme.colorScheme.secondary, CircleShape),
                contentScale = ContentScale.Crop
            )
            if (isBlocking) {
                Image(
                    painter = painterResource(id = R.drawable.ic_shield),
                    contentDescription = "Blocking",
                    colorFilter = ColorFilter.tint(Color(0xCC03A9F4)),
                    modifier = Modifier.size(100.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(character.name, fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
        HealthBar(current = currentHealth, max = character.maxHealth)
    }
}

@Composable
fun StatsAndCooldownsCard(
    character: ph.edu.auf.emman.yalung.yalungactivity4rpggame.Character,
    currentHealth: Int,
    cooldowns: Map<String, Long>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(IntrinsicSize.Max),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF394049).copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("HP: $currentHealth/${character.maxHealth}", fontSize = 16.sp, color = Color.Red)
            Divider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.fillMaxWidth())
            Text("Skills", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
            CooldownDisplay(cooldowns = cooldowns)
        }
    }
}

@Composable
fun HealthBar(current: Int, max: Int) {
    val healthPercent = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = healthPercent, label = "HealthAnimation")
    val healthColor = when {
        animatedProgress > 0.6f -> Color(0xFF4CAF50)
        animatedProgress > 0.3f -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp)),
        color = healthColor,
        trackColor = Color.DarkGray,
        strokeCap = StrokeCap.Round
    )
}

@Composable
fun CooldownDisplay(cooldowns: Map<String, Long>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cooldowns.entries.sortedBy { it.key }.forEach { (skillId, remaining) ->
            val remainingSeconds = remaining / 1000.0
            val text = if (remainingSeconds > 0) "${String.format("%.1f", remainingSeconds)}s" else "Ready"
            val color = if (remainingSeconds > 0) Color.Gray else Color(0xFF81C784)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = getSkillIconResId(skillId)),
                    contentDescription = skillId,
                    colorFilter = ColorFilter.tint(color),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(text, color = color, fontSize = 14.sp)
            }
        }
    }
}


@Composable
fun CombatLogView(logs: List<SkillResult>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(logs) {
        coroutineScope.launch {
            if (logs.isNotEmpty()) {
                listState.animateScrollToItem(index = 0)
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF22272E).copy(alpha = 0.9f))
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            reverseLayout = false
        ) {
            items(logs) { log ->
                LogEntry(log)
                Divider(color = Color(0xFF394049), thickness = 1.dp)
            }
        }
    }
}

@Composable
fun LogEntry(result: SkillResult) {
    val (text, color) = when (result) {
        is SkillResult.Damage -> "⚔️ ${result.attacker} hits ${result.target} for ${result.amount} damage!" to Color(0xFFFF7043)
        is SkillResult.Heal -> "💚 ${result.target} heals for ${result.amount} HP!" to Color(0xFF66BB6A)
        is SkillResult.Block -> "🛡️ ${result.target} is now blocking!" to Color(0xFF29B6F6)
        is SkillResult.Cooldown -> "⏳ ${result.user}'s ${result.skillName} is ready!" to Color.Gray
        is SkillResult.Victory -> "🎉 ${result.winner} is victorious! 🎉" to Color(0xFFFFD700)
    }
    Text(
        text,
        color = color,
        modifier = Modifier.padding(vertical = 6.dp),
        fontSize = 14.sp
    )
}

@Composable
fun VictoryDialog(winnerName: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Battle Over!") },
        text = { Text("$winnerName is victorious!") },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Play Again")
            }
        }
    )
}