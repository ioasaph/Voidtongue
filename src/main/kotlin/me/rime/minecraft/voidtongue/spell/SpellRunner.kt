package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.util.log
import me.rime.minecraft.voidtongue.util.name
import org.bukkit.scheduler.BukkitRunnable
import java.util.logging.Level

class SpellRunner(private val _active: MutableSet<AbstractSpell>) : BukkitRunnable() {
    override fun run() {
        val it: MutableIterator<AbstractSpell> = this._active.iterator()

        while (it.hasNext()) {
            val spell: AbstractSpell = it.next()

            if (Voidtongue.spellService.shouldCancelSpell(spell))
                spell.tryCancel(SpellCancelReason.Removed)

            if (spell.cancelled) {
                it.remove()
                continue
            }

            tick(spell)
        }
    }

    private fun tick(spell: AbstractSpell) {
        val result: Result<Unit> = spell.runCatching { if (!initialised) init(); tick() }
        if (result.isSuccess)
            return

        log("Error while ticking spell ${spell.meta.id} (${this.javaClass.canonicalName}) cast by ${spell.caster.player.name}", Level.SEVERE)
        log(spell.toString())
        log(result.exceptionOrNull()!!.stackTraceToString(), Level.SEVERE)

        spell.caster.log("<red>An error occurred while casting ${spell.meta.name}.")
        spell.tryCancel(SpellCancelReason.Shutdown)
    }
}

fun AbstractSpell.tryCancel(reason: SpellCancelReason) {
    val result: Result<Unit> = this.runCatching { cancel(reason) }
    if (result.isSuccess)
        return

    log("Error trying to cancel spell ${this.meta.id} (${this.javaClass.canonicalName}) cast by ${this.caster.player.name}", Level.SEVERE)
    log(result.exceptionOrNull()!!.stackTraceToString(), Level.SEVERE)

    if (reason != SpellCancelReason.Shutdown)
        this.caster.log("<red>An error occurred while ending ${this.meta.name}.")
}