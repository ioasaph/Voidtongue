package me.rime.minecraft.voidtongue.event

import me.rime.minecraft.voidtongue.data.Caster
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

class CasterRemoveEvent : PlayerEvent {
    companion object {
        private val HANDLERS: HandlerList = HandlerList()

        @JvmStatic fun getHandlerList(): HandlerList = HANDLERS
    }

    override fun getHandlers(): HandlerList = HANDLERS

    val caster: Caster

    constructor(caster: Caster) : super(caster.player) {
        this.caster = caster
    }
}