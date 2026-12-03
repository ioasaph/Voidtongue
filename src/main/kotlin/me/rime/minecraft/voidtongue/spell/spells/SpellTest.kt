package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellCancelReason
import me.rime.minecraft.voidtongue.spell.SpellContext
import me.rime.minecraft.voidtongue.spell.SpellMeta
import me.rime.minecraft.voidtongue.util.log

@SpellMeta(
    id = "test",
    phrases = ["debug-ick-us"]
)
class SpellTest(context: SpellContext) : AbstractSpell(context) {
    override fun tick() {
        this.caster.log("<yellow>hi")
        this.cancel(SpellCancelReason.Finished)
    }
}