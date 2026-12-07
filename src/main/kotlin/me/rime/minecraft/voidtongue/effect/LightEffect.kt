package me.rime.minecraft.voidtongue.effect

import de.slikey.effectlib.Effect
import de.slikey.effectlib.EffectManager
import de.slikey.effectlib.EffectType
import de.slikey.effectlib.util.MathUtils.clamp
import me.rime.minecraft.voidtongue.util.sendBlockChange
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.data.type.Light


class LightEffect(effectManager: EffectManager) : Effect(effectManager) {
    companion object {
        private const val LIGHT_LEVEL_MAX = 15
        private const val LIGHT_LEVEL_MIN = 0
    }

    var desiredLevel: Int = 2
    var startLevel: Int = 12

    var increment: Int = -1

    private var _current: Int = -1

    init {
        type = EffectType.REPEATING
        period = 1
        iterations = LIGHT_LEVEL_MAX
        asynchronous = false
    }

    override fun onRun() {
        if (_current == -1) _current = startLevel

        val loc: Location = location
        if (
            this._current == this.desiredLevel
            || this.desiredLevel > LIGHT_LEVEL_MAX
            || this.desiredLevel < LIGHT_LEVEL_MIN
            || !loc.block.isEmpty
        ) {
            loc.sendBlockChange(loc.block.blockData)
            return cancel()
        }

        val light = Material.LIGHT.createBlockData() as Light
        light.level = _current
        loc.sendBlockChange(light)
        this._current += increment
    }
}