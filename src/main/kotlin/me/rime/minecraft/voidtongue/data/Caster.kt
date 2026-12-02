package me.rime.minecraft.voidtongue.data

import me.rime.minecraft.voidtongue.Voidtongue
import org.bukkit.entity.Player

val Player.caster: Caster?
    get() = Voidtongue.casterService.getCaster(this)

class Caster {
    val player: Player

    constructor(player: Player) {
        this.player = player
    }
}