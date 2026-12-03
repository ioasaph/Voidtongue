package me.rime.minecraft.voidtongue.event

import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellCancelReason
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

class SpellCancelEvent : PlayerEvent {
    companion object {
        private val HANDLERS: HandlerList = HandlerList()

        @JvmStatic fun getHandlerList(): HandlerList = HANDLERS
    }


    override fun getHandlers(): HandlerList = HANDLERS

    val spell: AbstractSpell
    val reason: SpellCancelReason

    constructor(spell: AbstractSpell, reason: SpellCancelReason) : super(spell.caster.player) {
        this.spell = spell
        this.reason = reason
    }
}