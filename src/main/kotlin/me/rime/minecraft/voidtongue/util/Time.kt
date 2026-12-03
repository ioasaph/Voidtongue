package me.rime.minecraft.voidtongue.util

import org.bukkit.Bukkit

val now: Int; get() = Bukkit.getCurrentTick()

fun elapsedTicksSince(timestamp: Int): Int = now - timestamp

/// A debounce of a given time: returns true when the debounce period is over
typealias Debounce = () -> Boolean

fun debounce(ticks: Int): Debounce {
    val start: Int = now
    return { elapsedTicksSince(start) >= ticks }
}