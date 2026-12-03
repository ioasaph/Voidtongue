package me.rime.minecraft.voidtongue.service

import com.google.common.collect.ImmutableSet
import com.google.common.reflect.ClassPath
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.event.SpellCastEvent
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.util.debounce
import me.rime.minecraft.voidtongue.util.log
import me.rime.minecraft.voidtongue.util.now
import java.lang.reflect.Constructor

class SpellService : AbstractService {
    companion object {
        const val CAST_DEBOUNCE: Int = 5
        const val SPELL_COOLDOWN: Int = 20 // TODO Add proper cooldowns
    }

    val activeSpells: Set<AbstractSpell>; get() = this._active

    private val _spells: Map<SpellMeta, SpellConstructor>
    private val _lookup: Map<String, Map.Entry<SpellMeta, SpellConstructor>>

    private val _active: MutableSet<AbstractSpell>
    private val _runner: SpellRunner

    constructor() : super() {
        this._spells = this.spells()
        this._lookup = this.lookup()

        this._active = mutableSetOf()
        this._runner = SpellRunner(this._active)

        this._runner.runTaskTimer(Voidtongue.plugin, 0, 1)
    }

    fun parseSpell(caster: Caster, phrase: String): AbstractSpell? {
        val spell: Map.Entry<SpellMeta, SpellConstructor> = this._lookup[this.cleanPhrase(phrase)]
            ?: return null

        if (!this.canCastSpell(caster, spell.key))
            return null

        val context: SpellContext = SpellContext(caster, spell.key)
        val instance: AbstractSpell = spell.value.apply(context)
        return instance
    }

    fun cleanPhrase(phrase: String): String
        = phrase.trim().lowercase().replace('-', ' ')

    fun cast(spell: AbstractSpell): Boolean {
        if (!this.canCastSpell(spell))
            return false

        val event: SpellCastEvent = SpellCastEvent(spell)
        if (!event.callEvent())
            return false

        spell.caster.spellCooldowns[spell.meta] = debounce(SPELL_COOLDOWN)
        spell.caster.spellDebounce = debounce(CAST_DEBOUNCE)
        this._active.add(spell)
        return true
    }

    fun canCastSpell(caster: Caster, meta: SpellMeta): Boolean {
        return !caster.spellDebounce()
                && caster.spellCooldowns[meta]?.invoke() == true
                && meta.policy.filter { it.precast }.all { true }
    }

    fun canCastSpell(spell: AbstractSpell): Boolean
        = this.canCastSpell(spell.caster, spell.meta)

    fun shouldCancelSpell(spell: AbstractSpell): Boolean
        = !spell.meta.policy.filter { !it.precast }.all { true }

    fun getActiveSpells(caster: Caster): List<AbstractSpell>
        = this._active.filter { it.caster == caster }

    fun hasSpellInstance(caster: Caster, meta: SpellMeta): Boolean
        = this.getActiveSpells(caster).any { it.meta == meta }

    fun removeActiveSpells(caster: Caster)
        = this.getActiveSpells(caster).forEach { it.cancel(SpellCancelReason.Removed) }

    override fun stop() {
        this._runner.cancel()
        this._active.forEach { spell -> spell.tryCancel(SpellCancelReason.Shutdown) }
    }

    private fun lookup(): Map<String, Map.Entry<SpellMeta, SpellConstructor>> {
        val table: MutableMap<String, Map.Entry<SpellMeta, SpellConstructor>> = mutableMapOf()
        this._spells.forEach { spell -> spell.key.phrases.forEach { phrase -> table[cleanPhrase(phrase)] = spell } }

        return table
    }

    private fun spells(): Map<SpellMeta, SpellConstructor> {
        val classes: ImmutableSet<ClassPath.ClassInfo> = ClassPath.from(Voidtongue::class.java.classLoader).allClasses
        val discovered: MutableMap<SpellMeta, SpellConstructor> = mutableMapOf()

        for (info in classes) {
            val clazz: Class<*> = info.load()
            if (clazz.superclass != AbstractSpell::class.java)
                continue

            val meta: SpellMeta = clazz.getAnnotation<SpellMeta>(SpellMeta::class.java)
                ?: continue
            val ctor: Constructor<out Any?> = clazz.getConstructor(SpellContext::class.java)
                ?: continue

            discovered[meta] = SpellConstructor(ctor)
            log("Discovered spell ${meta.id}")
        }

        return discovered
    }
}