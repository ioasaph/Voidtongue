package me.rime.minecraft.voidtongue.event

import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellCancelReason
import me.rime.minecraft.voidtongue.spell.SpellContext
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

class SpellCastEvent : Cancellable, PlayerEvent {
    companion object {
        private val HANDLERS: HandlerList = HandlerList()
        fun getHandlerList(): HandlerList = HANDLERS
    }

    override fun getHandlers(): HandlerList = HANDLERS

    val spell: AbstractSpell
    val context: SpellContext; get() = this.spell.context

    private var _cancelled: Boolean

    constructor(spell: AbstractSpell) : super(spell.caster.player) {
        this.spell = spell
        this._cancelled = spell.cancelled
    }

    override fun isCancelled(): Boolean = this._cancelled

    override fun setCancelled(cancelled: Boolean) {
        this._cancelled = cancelled
    }
}