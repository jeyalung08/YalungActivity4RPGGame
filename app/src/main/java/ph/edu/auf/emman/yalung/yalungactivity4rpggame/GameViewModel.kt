package ph.edu.auf.emman.yalung.yalungactivity4rpggame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {
    private var gameJob: Job? = null
    private var cooldownTickJob: Job? = null // New job for continuous cooldown updates
    private val TICK_INTERVAL_MS = 100L // Update cooldowns every 100ms

    val player = PlayerCharacter()
    val enemy = EnemyCharacter()

    private val _isGameRunning = MutableStateFlow(false)
    val isGameRunning: StateFlow<Boolean> = _isGameRunning

    private val _combatLog = MutableStateFlow<List<SkillResult>>(emptyList())
    val combatLog: StateFlow<List<SkillResult>> = _combatLog

    private val _playerCooldowns = MutableStateFlow<Map<String, Long>>(emptyMap())
    val playerCooldowns: StateFlow<Map<String, Long>> = _playerCooldowns

    private val _enemyCooldowns = MutableStateFlow<Map<String, Long>>(emptyMap())
    val enemyCooldowns: StateFlow<Map<String, Long>> = _enemyCooldowns

    init {
        _playerCooldowns.value = player.skills.associate { it.id to 0L }
        _enemyCooldowns.value = enemy.skills.associate { it.id to 0L }
        startCooldownTick() // Start the continuous cooldown tick on initialization
    }

    override fun onCleared() {
        super.onCleared()
        cooldownTickJob?.cancel() // Ensure the tick stops when the ViewModel is destroyed
    }

    private fun startCooldownTick() {
        cooldownTickJob?.cancel()
        cooldownTickJob = viewModelScope.launch {
            while (isActive) {
                delay(TICK_INTERVAL_MS)
                tickCooldowns(TICK_INTERVAL_MS) // Update cooldowns by the elapsed time
            }
        }
    }

    private fun appendLog(result: SkillResult) {
        _combatLog.update { listOf(result) + it }
        if (_combatLog.value.size > 20) {
            _combatLog.update { it.take(20) }
        }
    }

    fun startGame() {
        if (_isGameRunning.value || !player.isAlive || !enemy.isAlive) return

        _isGameRunning.value = true
        appendLog(SkillResult.Cooldown("Battle", player.name))

        gameJob?.cancel()

        gameJob = viewModelScope.launch {
            try {
                while (isActive && player.isAlive && enemy.isAlive) {
                    val turnDelayMs = 2000L

                    // Player Turn
                    takeTurn(player, enemy, _playerCooldowns)
                    delay(turnDelayMs)
                    coroutineContext.ensureActive()

                    // Enemy Turn
                    if (enemy.isAlive) {
                        takeTurn(enemy, player, _enemyCooldowns)
                        delay(turnDelayMs)
                        coroutineContext.ensureActive()
                    }

                    // No need to tick cooldowns here anymore, the separate job handles it.

                    if (!player.isAlive) {
                        appendLog(SkillResult.Victory(enemy.name))
                        break
                    } else if (!enemy.isAlive) {
                        appendLog(SkillResult.Victory(player.name))
                        break
                    }
                }
            } catch (e: CancellationException) {

            } finally {
                _isGameRunning.value = false
                player.setBlocking(false)
                enemy.setBlocking(false)
            }
        }
    }

    fun pauseGame() {
        if (!_isGameRunning.value) return
        gameJob?.cancel()
        _isGameRunning.value = false
        appendLog(SkillResult.Cooldown("Game Paused.", ""))
    }

    fun resetGame() {
        gameJob?.cancel()

        _isGameRunning.value = false

        player.reset()
        enemy.reset()

        _playerCooldowns.value = player.skills.associate { it.id to 0L }
        _enemyCooldowns.value = enemy.skills.associate { it.id to 0L }

        _combatLog.value = emptyList()

        appendLog(SkillResult.Cooldown("Game Reset. Press START to begin.", ""))
    }

    private fun takeTurn(attacker: Character, target: Character, cooldownsFlow: MutableStateFlow<Map<String, Long>>) {
        // Reset blocking from previous turn *before* the attacker takes action
        attacker.setBlocking(false)

        val readySkills = attacker.skills.filter { cooldownsFlow.value[it.id] == 0L }

        val skillToUse = if (readySkills.isNotEmpty()) {
            // Prioritize block if target is not blocking and block is ready
            readySkills.find { it.id == "block" && !target.isBlocking.value } ?: readySkills.random()
        } else {
            return
        }

        skillToUse.execute(attacker, target) { result -> appendLog(result) }

        // Set cooldown after execution
        cooldownsFlow.update { map ->
            map.toMutableMap().apply { this[skillToUse.id] = skillToUse.cooldown }
        }
    }

    private fun tickCooldowns(timeElapsed: Long) {
        _playerCooldowns.update { map ->
            map.mapValues { (_, remaining) ->
                (remaining - timeElapsed).coerceAtLeast(0L)
            }
        }

        _enemyCooldowns.update { map ->
            map.mapValues { (_, remaining) ->
                (remaining - timeElapsed).coerceAtLeast(0L)
            }
        }
    }
}