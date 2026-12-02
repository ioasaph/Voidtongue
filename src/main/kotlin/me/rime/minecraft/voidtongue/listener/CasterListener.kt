package me.rime.minecraft.voidtongue.listener

import me.rime.minecraft.voidtongue.Voidtongue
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
}