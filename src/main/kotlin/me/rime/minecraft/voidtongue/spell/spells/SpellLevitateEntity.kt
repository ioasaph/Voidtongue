package me.rime.minecraft.voidtongue.spell.spells

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.isLocked
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.lock
import me.rime.minecraft.voidtongue.util.canAffect
import me.rime.minecraft.voidtongue.util.collisionRadius
import me.rime.minecraft.voidtongue.util.format
import me.rime.minecraft.voidtongue.util.playSound
import me.rime.minecraft.voidtongue.util.raytraceEntity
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
    private val _forceMove by 0.8.option()
    private val _forceThrow by 2.0.option()

    private lateinit var _target: LivingEntity
    private lateinit var _indicator: TextDisplay

    private lateinit var _weightless: AttributeModifier

    override fun init() {
        super.init()

        val entity: Entity? = raytraceEntity(
            range = _range,
            filter = { player.canAffect(it) && it is LivingEntity }
        )?.hitEntity
        if (entity == null || !lock(entity, arrayOf(SpellLock.LockType.Displacement)))
            return cancel()

        _target = entity as LivingEntity

        _indicator = _target.world.spawn(
            indicatorLocation(),
            TextDisplay::class.java,
            CreatureSpawnEvent.SpawnReason.CUSTOM
        ) { i ->
            i.isPersistent = false
            i.isShadowed = false
            i.billboard = Display.Billboard.VERTICAL
            i.backgroundColor = Color.fromARGB(0, 0, 0, 0)
            i.alignment = TextDisplay.TextAlignment.CENTER
            i.brightness = Display.Brightness(15, 15)
            i.teleportDuration = 4
            i.text(format("<colour:${meta.colour}>\uD83D\uDD18"))

            val transformation: Transformation = i.transformation
            transformation.scale.set(indicatorSize())
            i.transformation = transformation
        }

        _weightless = AttributeModifier(Voidtongue.getNamespace("gravity"), -1.0, AttributeModifier.Operation.MULTIPLY_SCALAR_1)
        _target.getAttribute(Attribute.GRAVITY)?.addTransientModifier(_weightless)
    }

    private fun indicatorSize(): Double = 1.1 * _target.collisionRadius()
    private fun indicatorLocation(): Location {
        val loc: Location = _target.location.subtract(0.0, _target.height * 0.5, 0.0)
        loc.pitch = 0.0f
        return loc
    }

    private fun resizeIndicator() {
        val transformation: Transformation = _indicator.transformation
        transformation.scale.set(indicatorSize())

        _indicator.interpolationDelay = 0
        _indicator.interpolationDuration = 10

        _indicator.transformation = transformation
    }

    override fun tick() {
        if (this._target.isDead || !canAffect(this._target) || !isLocked(this._target, arrayOf(SpellLock.LockType.Displacement)))
            return cancel()

        if (controls.swinging) {
            this._target.velocity = controls.castOrigin.direction.multiply(_forceThrow)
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

        val force = if (distance <= _forceMove * 0.5) 0.0 else _forceMove

        _target.fallDistance = 0.0f
        _target.velocity = targetLoc
            .towards(dest)
            .normalize()
            .multiply(force)

        _indicator.teleport(indicatorLocation())
        resizeIndicator()

        if (this.runningTicks % 15 == 0)
            targetLoc.playSound(Sound.ENTITY_BREEZE_IDLE_GROUND, SoundCategory.PLAYERS, 0.5f, 0.5f)
    }

    override fun cancel(reason: SpellCancelReason) {
        super.cancel(reason)

        _indicator.remove()
        _target.getAttribute(Attribute.GRAVITY)?.removeModifier(_weightless)
    }
}