package me.rime.minecraft.voidtongue.spell.spells

import de.slikey.effectlib.EffectType
import de.slikey.effectlib.effect.HelixEffect
import me.rime.minecraft.voidtongue.Voidtongue.Companion.effectManager
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.lock
import me.rime.minecraft.voidtongue.util.canAffect
import me.rime.minecraft.voidtongue.util.collisionRadius
import me.rime.minecraft.voidtongue.util.playSound
import me.rime.minecraft.voidtongue.util.raytraceEntity
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.entity.Entity

@SpellMeta(
    id = "launch_entity",
    name = "Flipendo",
    phrases = ["flip-en-dough", "flip-in-dough"],
    colour = "#5988D9"
)
class SpellLaunchEntity(context: SpellContext) : AbstractSpell(context) {
    private val _force by 1.5.option()

    private val _origin: Location = controls.castOrigin

    private lateinit var _target: Entity
    private lateinit var _effect: HelixEffect

    override fun init() {
        super.init()

        val entity: Entity? = raytraceEntity()?.hitEntity
        if (entity == null || !lock(entity, setOf(SpellLock.LockType.Displacement)))
            return cancel()

        _target = entity
        _origin.pitch = -90.0f

        _effect = HelixEffect(effectManager)
        _effect.strands = 1
        _effect.particles = 10
        _effect.radius = (_target.collisionRadius() * 1.2).toFloat()
        _effect.orient = true
        _effect.enableRotation = true
        _effect.iterations = 10
        _effect.type = EffectType.INSTANT
        _effect.particle = Particle.SMALL_GUST

        _target.velocity = _origin.direction.clone().multiply(_force)
        _origin.playSound(Sound.ENTITY_WITHER_SHOOT, volume = 0.25f, pitch = 0.65f)
    }

    override fun tick() {
        if (
            !canAffect(_target)
            || _target.isDead
            || runningTicks > _effect.iterations
        ) return cancel()

        _effect.location = _target.location.setDirection(_origin.direction)
        _effect.onRun()
    }
}