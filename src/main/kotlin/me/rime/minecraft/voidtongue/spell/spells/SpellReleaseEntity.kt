package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellContext
import me.rime.minecraft.voidtongue.spell.SpellLock
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.getLock
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.isLocked
import me.rime.minecraft.voidtongue.spell.SpellMeta
import me.rime.minecraft.voidtongue.util.raytraceEntity
import org.bukkit.entity.Entity

@SpellMeta(
    id = "levitate_entity_release",
    name = "Liberacorpus",
    phrases = ["lee-bear-a-core-pus", "lib-era-core-pus"],
    colour = "#5988D9"
)
class SpellReleaseEntity(context: SpellContext) : AbstractSpell(context) {
    override fun init() {
        val entity: Entity? = raytraceEntity(filter = { isLocked(it, setOf(SpellLock.LockType.Displacement)) })?.hitEntity
        if (entity == null)
            return cancel()

        val lock: SpellLock? = getLock(entity, SpellLock.LockType.Displacement)
        lock?.spell?.cancel()

        super.init()
    }

    override fun tick() {
        cancel()
    }
}