package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.Voidtongue.Companion.registerListener
import org.bukkit.event.Listener

abstract class AbstractService : Listener {
    protected constructor() {
        registerListener(this)
    }

    abstract fun stop()
}