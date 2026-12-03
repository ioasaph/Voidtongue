package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.data.Caster

data class SpellContext(
    val caster: Caster,
    val meta: SpellMeta,
) {
    val origin = this.caster.player.location
}