package me.rime.minecraft.voidtongue.data

import me.rime.minecraft.voidtongue.Voidtongue
import org.bukkit.entity.Player

val Player.caster: Caster?
    get() = Voidtongue.casterService.getCaster(this)

class Caster {
    val player: Player

    var lastCastTick: Int

    constructor(player: Player) {
        this.player = player

        this.lastCastTick = -1
    }
}