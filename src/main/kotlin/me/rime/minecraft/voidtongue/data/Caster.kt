package me.rime.minecraft.voidtongue.data

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.spell.SpellMeta
import me.rime.minecraft.voidtongue.util.Debounce
import me.rime.minecraft.voidtongue.util.debounce
import org.bukkit.entity.Player

val Player.caster: Caster?
    get() = Voidtongue.casterService.getCaster(this)

class Caster {
    val player: Player

    val spellCooldowns: MutableMap<SpellMeta, Debounce>
    var spellDebounce: Debounce

    constructor(player: Player) {
        this.player = player

        this.spellCooldowns = mutableMapOf()
        this.spellDebounce = debounce(5)
    }
}