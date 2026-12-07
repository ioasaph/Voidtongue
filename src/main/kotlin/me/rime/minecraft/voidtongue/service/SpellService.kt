package me.rime.minecraft.voidtongue.service

import com.google.common.collect.ImmutableSet
import com.google.common.reflect.ClassPath
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.Voidtongue.Companion.items
import me.rime.minecraft.voidtongue.Voidtongue.Companion.registerListener
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.event.SpellCastEvent
import me.rime.minecraft.voidtongue.listener.SpellListener
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.util.Debounce
import me.rime.minecraft.voidtongue.util.action
import me.rime.minecraft.voidtongue.util.debounce
import me.rime.minecraft.voidtongue.util.log
import java.lang.reflect.Constructor

class SpellService : AbstractService {
    companion object {
        const val CAST_DEBOUNCE: Int = 5
        const val SPELL_COOLDOWN: Int = 20 // TODO Add proper cooldowns
    }

    val spells: Set<SpellMeta>; get() = this._spells.keys
    val activeSpells: Set<AbstractSpell>; get() = this._active

    private val _spells: Map<SpellMeta, SpellConstructor>

    private val _active: MutableSet<AbstractSpell>
    private val _runner: SpellRunner

    constructor() : super() {
        this._spells = this.spells()

        this._active = mutableSetOf()
        this._runner = SpellRunner(this._active)

        this._runner.runTaskTimer(Voidtongue.plugin, 0, 1)
        registerListener(SpellListener())
    }

    fun castSpell(caster: Caster, meta: SpellMeta) {
        if (!this.canCastSpell(caster, meta))
            return

        val context: SpellContext = SpellContext(caster, meta)
        val spell: AbstractSpell = this._spells[meta]!!(context)

        val event: SpellCastEvent = SpellCastEvent(spell)
        if (!event.callEvent())
            return

        spell.caster.spellCooldowns[spell.meta] = debounce(SPELL_COOLDOWN)
        spell.caster.spellDebounce = debounce(CAST_DEBOUNCE)
        spell.caster.action("<${spell.meta.colour}>${spell.meta.name}")
        this._active.add(spell)
    }

    fun canCastSpell(caster: Caster, meta: SpellMeta): Boolean {
        if (!caster.spellDebounce() || !items.wand.hasWandEquipped(caster.player))
            return false

        val cooldown: Debounce? = caster.spellCooldowns[meta]
        if (cooldown != null && !cooldown())
            return false

        return meta.policy.filter { it.precast }.all { true }
    }

    fun getSpellById(id: String): SpellMeta? = this._spells.keys.firstOrNull { it.id == id }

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

    private fun spells(): Map<SpellMeta, SpellConstructor> {
        val classes: ImmutableSet<ClassPath.ClassInfo> = ClassPath.from(Voidtongue::class.java.classLoader).allClasses
        val discovered: MutableMap<SpellMeta, SpellConstructor> = mutableMapOf()

        val pkg: String = AbstractSpell::class.java.packageName
        for (info in classes) {
            if (!info.packageName.startsWith(pkg))
                continue

            val clazz: Class<*> = info.load()
            if (clazz.superclass != AbstractSpell::class.java)
                continue

            val meta: SpellMeta = clazz.getAnnotation<SpellMeta>(SpellMeta::class.java)
                ?: continue
            val ctor: Constructor<out Any?> = clazz.getConstructor(SpellContext::class.java)
                ?: continue

            discovered[meta] = { context -> ctor.newInstance(context) as AbstractSpell }
            log("Discovered spell ${meta.id}")
        }

        return discovered
    }
}