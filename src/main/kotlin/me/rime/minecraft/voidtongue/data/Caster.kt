package me.rime.minecraft.voidtongue.data

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.spell.SpellCasterDeath
import me.rime.minecraft.voidtongue.spell.SpellMeta
import me.rime.minecraft.voidtongue.util.Debounce
import me.rime.minecraft.voidtongue.util.debounce
import org.bukkit.entity.Player

val Player.caster: Caster?
    get() = Voidtongue.casterService.getCaster(this)

class Caster {
    val player: Player
    val controls: Controls

    val spellCooldowns: MutableMap<SpellMeta, Debounce>
    var spellDebounce: Debounce

    var immune: Boolean
    var death: SpellCasterDeath?

    constructor(player: Player) {
        this.player = player
        this.controls = Controls(this)

        this.spellCooldowns = mutableMapOf()
        this.spellDebounce = debounce(5)

        this.immune = false
        this.death = null
    }
}