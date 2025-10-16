package ph.edu.auf.emman.yalung.yalungactivity4rpggame

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class Character(
    val name: String,
    val maxHealth: Int,
    val baseAttack: Int,
    val baseDefense: Int,
    val skills: List<Skill>
) {
    private val _health = MutableStateFlow(maxHealth)
    val health = _health.asStateFlow()

    private val _isBlocking = MutableStateFlow(false)
    val isBlocking = _isBlocking.asStateFlow()

    val isAlive: Boolean
        get() = _health.value > 0

    fun applyDamage(amount: Int) {
        val finalDamage = if (_isBlocking.value) amount / 2 else amount
        val newHealth = (_health.value - finalDamage).coerceAtLeast(0)
        _health.update { newHealth }
    }

    fun heal(amount: Int) {
        val newHealth = (_health.value + amount).coerceAtMost(maxHealth)
        _health.update { newHealth }
    }

    fun setBlocking(isBlocking: Boolean) {
        _isBlocking.update { isBlocking }
    }

    fun reset() {
        _health.update { maxHealth }
        _isBlocking.update { false }
    }
}

class PlayerCharacter : Character(
    name = "Hero Knight",
    maxHealth = 100,
    baseAttack = 40,
    baseDefense = 20,
    skills = listOf(AttackSkill(), BlockSkill(), HealSkill())
)
class EnemyCharacter : Character(
    name = "Elder Dragon",
    maxHealth = 400,
    baseAttack = 30,
    baseDefense = 30,
    skills = listOf(AttackSkill(), BlockSkill(), DragonHealSkill())
)