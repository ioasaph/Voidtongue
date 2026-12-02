package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.Voidtongue.Companion.plugin
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask

fun task(delay: Long = 0, task: () -> Unit?): BukkitTask =
    object : BukkitRunnable() {
        override fun run() = task() ?: Unit
    }.runTaskLater(plugin, delay)