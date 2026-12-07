package me.rime.minecraft.voidtongue

import de.slikey.effectlib.EffectManager
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import me.rime.minecraft.voidtongue.command.CastCommand
import me.rime.minecraft.voidtongue.command.ReloadCommand
import me.rime.minecraft.voidtongue.data.registry.ItemRegistry
import me.rime.minecraft.voidtongue.service.CasterService
import me.rime.minecraft.voidtongue.service.ConfigService
import me.rime.minecraft.voidtongue.service.SpellService
import me.rime.minecraft.voidtongue.service.WebService
import me.rime.minecraft.voidtongue.util.log
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

val config: FileConfiguration; get() = Voidtongue.plugin.config

class Voidtongue : JavaPlugin() {
    companion object {
        lateinit var plugin: Voidtongue

        lateinit var effectManager: EffectManager

        lateinit var casterService: CasterService
        lateinit var spellService: SpellService
        lateinit var configService: ConfigService
        lateinit var webService: WebService

        lateinit var items: ItemRegistry

        fun getNamespace(id: String): NamespacedKey = NamespacedKey(plugin, id)

        fun registerListener(listener: Listener) {
            Bukkit.getPluginManager().registerEvents(listener, plugin)
            log("Registered listeners from ${listener.javaClass.canonicalName}")
        }
    }

    override fun onEnable() {
        plugin = this

        effectManager = EffectManager(this)

        casterService = CasterService()
        spellService = SpellService()
        configService = ConfigService()
        webService = WebService()

        items = ItemRegistry()

        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) {
            it.registrar().register("vtr", ReloadCommand())
            it.registrar().register("cast", CastCommand())
        }
    }

    override fun onDisable() {
        casterService.stop()
    }
}