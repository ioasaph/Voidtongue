package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.data.Caster
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.event.Event

data class SpellContext(
    val caster: Caster,
    val meta: SpellMeta,
) {
    val origin = this.caster.player.location
}