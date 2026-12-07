package me.rime.minecraft.voidtongue.spell

import org.bukkit.block.Block
import org.bukkit.entity.Entity

class SpellLock {
    companion object {
        private val LOCKED: MutableMap<String, MutableSet<SpellLock>> = mutableMapOf()

        private fun getLockName(entity: Entity): String = entity.uniqueId.toString()
        private fun getLockName(block: Block): String = block.location.toString()

        private fun lock(spell: AbstractSpell, name: String, locks: Array<LockType>): Boolean {
            if (isLocked(name, locks)) // Already in use
                return false

            val lock: SpellLock = SpellLock(spell, name, locks)
            if (LOCKED[name] == null)
                LOCKED[name] = mutableSetOf()

            LOCKED[name]!!.add(lock)
            return true
        }

        private fun unlock(spell: AbstractSpell, name: String) {
            val locked: MutableSet<SpellLock>? = LOCKED[name]
            if (locked.isNullOrEmpty())
                return

            locked.removeIf { it.spell == spell }
            if (locked.isEmpty())
                LOCKED.remove(name)
        }

        private fun isLocked(name: String, locks: Array<LockType>): Boolean {
            val instances: MutableSet<SpellLock>? = LOCKED[name]
            if (!instances.isNullOrEmpty())
                return locks.any { lock -> instances.any { it.locks.contains(lock) } }
            return false
        }

        private fun getLock(name: String, lock: LockType): SpellLock?
            = LOCKED[name]?.find { lock in it.locks }

        fun AbstractSpell.isLocked(entity: Entity, locks: Array<LockType>): Boolean
            = isLocked(getLockName(entity), locks)
        fun AbstractSpell.isLocked(block: Block, locks: Array<LockType>): Boolean
            = isLocked(getLockName(block), locks)

        fun AbstractSpell.lock(entity: Entity, locks: Array<LockType>): Boolean
            = lock(this, getLockName(entity), locks)
        fun AbstractSpell.lock(block: Block, locks: Array<LockType>): Boolean
            = lock(this, getLockName(block), locks)

        fun AbstractSpell.getLock(entity: Entity, lock: LockType): SpellLock?
            = getLock(getLockName(entity), lock)
        fun AbstractSpell.getLock(block: Block, lock: LockType): SpellLock?
            = getLock(getLockName(block), lock)

        fun AbstractSpell.unlock(entity: Entity)
            = unlock(this, getLockName(entity))
        fun AbstractSpell.unlock(block: Block)
            = unlock(this, getLockName(block))

        fun AbstractSpell.unlockAll()
            = LOCKED.values.forEach { it.filter { it.spell == this }.forEach { unlock(this, it.name) } }
    }

    enum class LockType { Displacement }

    val spell: AbstractSpell
    val name: String
    val locks: Array<LockType>

    private constructor(spell: AbstractSpell, name: String, locks: Array<LockType>) {
        this.spell = spell
        this.name = name
        this.locks = locks
    }

    constructor(spell: AbstractSpell, entity: Entity, locks: Array<LockType>) : this(spell, getLockName(entity), locks)
    constructor(spell: AbstractSpell, block: Block, locks: Array<LockType>) : this(spell, getLockName(block), locks)
}