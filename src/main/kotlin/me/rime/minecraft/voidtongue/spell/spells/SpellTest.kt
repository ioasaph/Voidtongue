package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.util.log

@SpellMeta(
    id = "test",
    name = "Debuggicus",
    phrases = ["debug-ick-us"]
)
class SpellTest(context: SpellContext) : AbstractSpell(context) {
    private val _message by "<yellow>what's up gamers".option()

    override fun init() {
        this.caster.log(_message)
    }

    override fun tick() {
        this.cancel()
    }
}