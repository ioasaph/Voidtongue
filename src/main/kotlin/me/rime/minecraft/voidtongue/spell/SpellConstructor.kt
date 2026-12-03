package me.rime.minecraft.voidtongue.spell

import java.lang.reflect.Constructor
import java.util.function.Function

class SpellConstructor(private val ctor: Constructor<*>) : Function<SpellContext, AbstractSpell> {
    override fun apply(context: SpellContext): AbstractSpell = this.ctor.newInstance(context) as AbstractSpell
}