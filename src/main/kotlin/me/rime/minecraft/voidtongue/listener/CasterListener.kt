package me.rime.minecraft.voidtongue.listener

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.event.CasterLoadEvent
import me.rime.minecraft.voidtongue.item.Items
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class CasterListener : Listener {
    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        Voidtongue.casterService.loadCaster(event.player)
    }

    @EventHandler
    fun onPlayerLeave(event: PlayerQuitEvent) {
        Voidtongue.casterService.removeCaster(event.player)
    }

    @EventHandler
    fun onCasterLoaded(event: CasterLoadEvent) {
        if (!Items.wand.hasWand(event.caster.player))
            event.caster.player.give(Items.wand.create())
    }
}