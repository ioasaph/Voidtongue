package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.Voidtongue.Companion.registerListener
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.event.CasterLoadEvent
import me.rime.minecraft.voidtongue.event.CasterRemoveEvent
import me.rime.minecraft.voidtongue.listener.CasterListener
import org.bukkit.entity.Player

class CasterService : AbstractService {
    private val casters: MutableMap<Player, Caster> = mutableMapOf()

    constructor() : super() {
        registerListener(CasterListener())
    }

    fun getCaster(player: Player): Caster? = this.casters[player]

    fun loadCaster(player: Player): Caster {
        var caster: Caster? = this.getCaster(player)
        if (caster != null)
            return caster

        caster = Caster(player)
        this.casters[player] = caster

        CasterLoadEvent(caster).callEvent()
        return caster
    }

    fun saveCaster(caster: Caster) {
        // TODO: Save user data
    }

    fun removeCaster(caster: Caster) {
        CasterRemoveEvent(caster).callEvent()

        this.saveCaster(caster)
        this.casters.remove(caster.player)
    }

    fun removeCaster(player: Player) {
        val caster: Caster? = this.getCaster(player)
        if (caster != null)
            this.removeCaster(caster)
    }

    override fun stop() {
        this.casters.values.forEach(this::removeCaster)
    }
}