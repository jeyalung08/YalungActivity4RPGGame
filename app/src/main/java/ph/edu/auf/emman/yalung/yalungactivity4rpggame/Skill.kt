package ph.edu.auf.emman.yalung.yalungactivity4rpggame

interface Skill {
    val id: String
    val name: String
    val cooldown: Long
    fun execute(attacker: Character, target: Character, log: (SkillResult) -> Unit)
}

class AttackSkill : Skill {
    override val id = "attack"
    override val name = "Attack"
    override val cooldown = 3000L

    override fun execute(attacker: Character, target: Character, log: (SkillResult) -> Unit) {
        val damage = attacker.baseAttack - target.baseDefense / 2
        target.applyDamage(damage)
        log(SkillResult.Damage(damage, target.name, attacker.name))
    }
}

class BlockSkill : Skill {
    override val id = "block"
    override val name = "Block"
    override val cooldown = 8000L

    override fun execute(attacker: Character, target: Character, log: (SkillResult) -> Unit) {
        attacker.setBlocking(true)
        log(SkillResult.Block(attacker.name))
    }
}

class HealSkill : Skill {
    override val id = "heal"
    override val name = "Heal"
    override val cooldown = 8000L // 6 seconds cooldown

    override fun execute(attacker: Character, target: Character, log: (SkillResult) -> Unit) {
        val healAmount = 50
        attacker.heal(healAmount)
        log(SkillResult.Heal(healAmount, attacker.name))
    }
}

class DragonHealSkill : Skill {
    override val id = "heal_dragon"
    override val name = "Regenerate"
    override val cooldown = 30000L // 12 seconds cooldown

    override fun execute(attacker: Character, target: Character, log: (SkillResult) -> Unit) {
        val healAmount = 20 // Dragons should heal more!
        attacker.heal(healAmount)
        log(SkillResult.Heal(healAmount, attacker.name))
    }
}