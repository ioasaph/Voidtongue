package me.rime.minecraft.voidtongue

import me.rime.minecraft.voidtongue.service.CasterService
import me.rime.minecraft.voidtongue.service.SpellService
import me.rime.minecraft.voidtongue.util.log
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

class Voidtongue : JavaPlugin() {
    companion object {
        lateinit var plugin: Voidtongue

        lateinit var casterService: CasterService
        lateinit var spellService: SpellService

        fun getNamespace(id: String): NamespacedKey = NamespacedKey(plugin, id)

        fun registerListener(listener: Listener) {
            Bukkit.getPluginManager().registerEvents(listener, plugin)
            log("Registered listeners from ${listener.javaClass.canonicalName}")
        }
    }

    override fun onEnable() {
        plugin = this

        casterService = CasterService()
        spellService = SpellService()
    }

    override fun onDisable() {
        casterService.stop()
    }
}