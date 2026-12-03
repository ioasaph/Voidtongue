package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.Voidtongue
import org.bukkit.event.Listener

abstract class AbstractService : Listener {
    protected constructor() {
        Voidtongue.registerListener(this)
    }

    abstract fun stop()
}