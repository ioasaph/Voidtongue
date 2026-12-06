package me.rime.minecraft.voidtongue.listener

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.Voidtongue.Companion.items
import me.rime.minecraft.voidtongue.data.caster
import me.rime.minecraft.voidtongue.event.CasterLoadEvent
import me.rime.minecraft.voidtongue.spell.SpellCasterDeath
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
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
        if (!items.wand.hasWand(event.caster.player))
            event.caster.player.give(items.wand.create())
    }

    @EventHandler
    fun onCasterDeath(event: PlayerDeathEvent) {
        val death: SpellCasterDeath? = event.player.caster?.death
        if (death != null && !death.expired())
            event.deathMessage(death.message)
    }
}