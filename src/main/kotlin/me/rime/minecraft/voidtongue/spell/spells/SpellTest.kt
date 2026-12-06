package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.util.log

@SpellMeta(
    id = "test",
    name = "Debuggicus",
    phrases = ["debug-ick-us"]
)
class SpellTest(context: SpellContext) : AbstractSpell(context) {
    private val message by "<yellow>what's up gamers".option()

    override fun tick() {
        this.caster.log(this.message)
        this.cancel(SpellCancelReason.Finished)
    }
}