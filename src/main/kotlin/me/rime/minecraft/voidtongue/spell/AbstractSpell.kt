package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.data.Controls
import me.rime.minecraft.voidtongue.event.SpellCancelEvent
import me.rime.minecraft.voidtongue.util.now
import org.bukkit.Location
import org.bukkit.entity.Player

abstract class AbstractSpell {
    val context: SpellContext

    var initialised: Boolean
        private set
    var cancelled: Boolean
        private set

    val startTime: Int
    val runningTicks: Int
        get() = now - startTime

    val meta: SpellMeta; get() = this.context.meta

    val caster: Caster; get() = this.context.caster
    val player: Player; get() = this.caster.player

    protected val controls: Controls; get() = this.caster.controls

    protected constructor(context: SpellContext) {
        this.context = context

        this.initialised = false
        this.cancelled = false

        this.startTime = now
    }

    open fun init() {
        require(!this.initialised)
        this.initialised = true
    }

    open fun getLocations(): Set<Location> = setOf()

    abstract fun tick()

    open fun cancel(reason: SpellCancelReason = SpellCancelReason.Finished) {
        if (this.cancelled)
            return

        this.cancelled = true
        SpellCancelEvent(this, reason).callEvent()
    }
}