package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.listener.CasterListener
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import kotlin.collections.toSet

class CasterService : AbstractService {
    private val casters: MutableMap<Player, Caster> = mutableMapOf()

    constructor() {
        Voidtongue.registerListener(CasterListener())
    }

    fun getCaster(player: Player): Caster? = this.casters[player]

    fun loadCaster(player: Player): Caster {
        var user: Caster? = this.getCaster(player)
        if (user != null)
            return user

        user = Caster(player)
        this.casters[player] = user

        return user
    }

    fun saveCaster(caster: Caster) {
        // TODO: Save user data
    }

    fun removeCaster(caster: Caster) {
        this.saveCaster(caster)
        this.casters.remove(caster.player)
    }

    fun removeCaster(player: Player) {
        val caster: Caster? = this.getCaster(player)
        if (caster != null)
            this.removeCaster(caster)
    }

    override fun stop() {
        this.casters.values
            .toSet()
            .forEach(this::removeCaster)
    }
}