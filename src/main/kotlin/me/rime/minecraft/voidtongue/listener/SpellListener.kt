package me.rime.minecraft.voidtongue.listener

import me.rime.minecraft.voidtongue.event.SpellCancelEvent
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.unlockAll
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

class SpellListener : Listener {
    @EventHandler
    fun onSpellCancel(event: SpellCancelEvent) {
        event.spell.unlockAll()
    }
}