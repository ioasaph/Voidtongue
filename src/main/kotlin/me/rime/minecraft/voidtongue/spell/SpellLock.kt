
package me.rime.minecraft.voidtongue.spell

import org.bukkit.block.Block
import org.bukkit.entity.Entity

class SpellLock private constructor(
    val spell: AbstractSpell,
    val name: String,
    val locks: Set<LockType>
) {
    companion object {
        private val LOCKED: MutableMap<String, MutableSet<SpellLock>> = mutableMapOf()

        private fun getLockName(entity: Entity): String =
            "ENTITY:${entity.uniqueId}"

        private fun getLockName(block: Block): String =
            "BLOCK:${block.world.uid}:${block.x}:${block.y}:${block.z}"

        private fun lock(
            spell: AbstractSpell,
            name: String,
            locks: Set<LockType>
        ): Boolean {
            if (isLocked(name, locks))
                return false

            LOCKED.getOrPut(name) { mutableSetOf() }
                .add(SpellLock(spell, name, locks.toSet()))

            return true
        }

        private fun unlock(spell: AbstractSpell, name: String) {
            val locked = LOCKED[name] ?: return

            locked.removeIf { it.spell == spell }

            if (locked.isEmpty())
                LOCKED.remove(name)
        }

        private fun isLocked(name: String, locks: Set<LockType>): Boolean {
            val instances = LOCKED[name] ?: return false

            return instances.any { instance ->
                instance.locks.any { it in locks }
            }
        }

        private fun getLock(name: String, lock: LockType): SpellLock? =
            LOCKED[name]?.find { lock in it.locks }

        fun AbstractSpell.isLocked(entity: Entity, locks: Set<LockType>): Boolean =
            isLocked(getLockName(entity), locks)

        fun AbstractSpell.isLocked(block: Block, locks: Set<LockType>): Boolean =
            isLocked(getLockName(block), locks)

        fun AbstractSpell.lock(entity: Entity, locks: Set<LockType>): Boolean =
            lock(this, getLockName(entity), locks)

        fun AbstractSpell.lock(block: Block, locks: Set<LockType>): Boolean =
            lock(this, getLockName(block), locks)

        fun AbstractSpell.getLock(entity: Entity, lock: LockType): SpellLock? =
            getLock(getLockName(entity), lock)

        fun AbstractSpell.getLock(block: Block, lock: LockType): SpellLock? =
            getLock(getLockName(block), lock)

        fun AbstractSpell.unlock(entity: Entity) =
            unlock(this, getLockName(entity))

        fun AbstractSpell.unlock(block: Block) =
            unlock(this, getLockName(block))

        fun AbstractSpell.unlockAll() {
            LOCKED.values
                .flatMap { it }
                .filter { it.spell == this }
                .map { it.name }
                .distinct()
                .forEach { unlock(this, it) }
        }
    }

    enum class LockType {
        Displacement
    }

    constructor(spell: AbstractSpell, entity: Entity, locks: Set<LockType>) :
            this(spell, getLockName(entity), locks.toSet())

    constructor(spell: AbstractSpell, block: Block, locks: Set<LockType>) :
            this(spell, getLockName(block), locks.toSet())
}
