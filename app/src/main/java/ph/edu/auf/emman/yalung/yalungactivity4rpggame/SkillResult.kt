package ph.edu.auf.emman.yalung.yalungactivity4rpggame

sealed class SkillResult {
    data class Damage(val amount: Int, val target: String, val attacker: String) : SkillResult()
    data class Heal(val amount: Int, val target: String) : SkillResult()
    data class Block(val target: String) : SkillResult()
    data class Cooldown(val skillName: String, val user: String) : SkillResult()
    data class Victory(val winner: String): SkillResult()
}