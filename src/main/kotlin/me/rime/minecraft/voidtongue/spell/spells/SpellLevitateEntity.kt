package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.isLocked
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.lock
import me.rime.minecraft.voidtongue.util.canAffect
import me.rime.minecraft.voidtongue.util.collisionRadius
import me.rime.minecraft.voidtongue.util.format
import me.rime.minecraft.voidtongue.util.ifInit
import me.rime.minecraft.voidtongue.util.playSound
import me.rime.minecraft.voidtongue.util.raytraceEntity
import me.rime.minecraft.voidtongue.util.rescale
import me.rime.minecraft.voidtongue.util.towards
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.*
import org.bukkit.event.entity.CreatureSpawnEvent
import org.bukkit.util.Transformation


@SpellMeta(
    id = "levitate_entity",
    name = "Levicorpus",
    phrases = ["levy-core-pus"],
    policy = [SpellPolicy.Online, SpellPolicy.Singular, SpellPolicy.Channelling, SpellPolicy.SameWorld, SpellPolicy.Alive],
    colour = "#FCBA03"
)
class SpellLevitateEntity(context: SpellContext) : AbstractSpell(context) {
    private val _range by 32.0.option()
    private val _minDistance by 6.0.option()
    private val _moveForce by 0.8.option()
    private val _throwForce by 2.0.option()

    private lateinit var _target: LivingEntity
    private lateinit var _indicator: TextDisplay

    override fun init() {
        super.init()

        val entity: Entity? = raytraceEntity(
            range = _range,
            filter = { player.canAffect(it) && it is LivingEntity }
        )?.hitEntity
        if (entity == null || !lock(entity, setOf(SpellLock.LockType.Displacement)))
            return cancel()

        _target = entity as LivingEntity

        _indicator = _target.world.spawn(
            indicatorLocation(),
            TextDisplay::class.java,
            CreatureSpawnEvent.SpawnReason.CUSTOM
        ) {
            it.isPersistent = false
            it.isShadowed = false
            it.billboard = Display.Billboard.VERTICAL
            it.backgroundColor = Color.fromARGB(0, 0, 0, 0)
            it.alignment = TextDisplay.TextAlignment.CENTER
            it.brightness = Display.Brightness(15, 15)
            it.teleportDuration = 4
            it.interpolationDelay = 0
            it.interpolationDuration = 10
            it.rescale(indicatorSize())
            it.text(format("<colour:${meta.colour}>\uD83D\uDD18"))
        }

       _target.setGravity(false)
    }

    private fun indicatorSize(): Double = 1.1 * _target.collisionRadius()
    private fun indicatorLocation(): Location {
        val loc: Location = _target.location.subtract(0.0, _target.height * 0.5, 0.0)
        loc.pitch = 0.0f
        return loc
    }

    override fun tick() {
        if (
            _target.isDead
            || !canAffect(_target)
            || !isLocked(_target, setOf(SpellLock.LockType.Displacement))
        )
            return cancel()

        if (controls.swinging) {
            this._target.velocity = controls.castOrigin.direction.multiply(_throwForce)
            return cancel()
        }

        (_target as? Creature)?.target = null

        val dest: Location = controls.castOrigin
            .add(controls.castDirection.multiply(_minDistance))
            .subtract(0.0, _target.height * 0.5, 0.0)

        val targetLoc: Location = _target.location
        val distance = targetLoc.distance(dest)
        if (distance > (this._range * 1.25))
            return cancel()

        val force = if (distance <= _moveForce * 0.5) 0.0 else _moveForce

        _target.fallDistance = 0.0f
        _target.velocity = targetLoc
            .towards(dest)
            .normalize()
            .multiply(force)

        _indicator.rescale(indicatorSize())
        _indicator.teleport(indicatorLocation())

        if (this.runningTicks % 15 == 0)
            targetLoc.playSound(Sound.ENTITY_BREEZE_IDLE_GROUND, SoundCategory.PLAYERS, 0.5f, 0.5f)
    }

    override fun cancel(reason: SpellCancelReason) {
        super.cancel(reason)

        ::_target.ifInit { it.setGravity(true) }
        ::_indicator.ifInit { it.remove() }
    }
}