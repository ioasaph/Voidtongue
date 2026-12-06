package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.Voidtongue.Companion.plugin
import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.util.camelToSnakeCase
import me.rime.minecraft.voidtongue.util.log
import me.rime.minecraft.voidtongue.util.task
import org.bukkit.scheduler.BukkitTask
import kotlin.reflect.KProperty


class ConfigService : AbstractService {
    companion object {
        private const val DELAY_AUTO_SAVE: Long = 20

        private const val PATH_SPELL_OPTION: String = "casting.spells.%s.%s"
    }

    private var autoSave: BukkitTask?

    constructor() : super() {
        this.autoSave = null
        this.load()
    }

    fun load() {
        plugin.saveDefaultConfig()
        plugin.reloadConfig()
    }

    private fun save() = plugin.saveConfig()

    private fun queueSave() {
        if (this.autoSave != null)
            return

        this.autoSave = task(delay = DELAY_AUTO_SAVE) {
            this.save()
            this.autoSave = null
            log("Autosaved config.")
        }
    }

    fun <T> getSpellOption(spell: AbstractSpell, property: KProperty<*>, default: T): T {
        val option: String = camelToSnakeCase(property.name.removePrefix("_"))
        val path: String = getSpellOptionPath(spell.meta.id, option)

        @Suppress("UNCHECKED_CAST")
        var value: T = plugin.config.get(path) as T
        if (value == null) {
            plugin.config.set(path, default)
            value = default

            log("Defaulted spell option $path: $value")
            queueSave()
        }

        return value
    }

    private fun getSpellOptionPath(id: String, option: String): String = PATH_SPELL_OPTION.format(id, option)

    override fun stop() {
        this.save()
    }
}