package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.util.Debounce
import me.rime.minecraft.voidtongue.util.debounce
import me.rime.minecraft.voidtongue.util.format
import net.kyori.adventure.text.Component
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player

class SpellCasterDeath {
    companion object {
        private const val VALIDITY_PERIOD: Int = 20
    }

    val expired: Debounce
    val message: Component

    constructor(cause: SpellCasterDeathCause, victim: String, attacker: String?) {
        this.message = format(
            cause.message
                .replace("%victim%".toRegex(), victim)
                .replace("%attacker%".toRegex(), attacker ?: "?")
        )
        this.expired = debounce(VALIDITY_PERIOD)
    }

    constructor(cause: SpellCasterDeathCause, victim: Player, attacker: LivingEntity) : this(cause, victim.name, attacker.name)
}