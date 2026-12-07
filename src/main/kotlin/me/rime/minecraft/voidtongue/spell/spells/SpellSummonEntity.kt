package me.rime.minecraft.voidtongue.spell.spells

import de.slikey.effectlib.EffectType
import de.slikey.effectlib.effect.HelixEffect
import me.rime.minecraft.voidtongue.Voidtongue.Companion.effectManager
import me.rime.minecraft.voidtongue.spell.*
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.isLocked
import me.rime.minecraft.voidtongue.spell.SpellLock.Companion.lock
import me.rime.minecraft.voidtongue.util.*
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.LivingEntity
import org.bukkit.event.entity.CreatureSpawnEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector

@SpellMeta(
    id = "summon_entity",
    name = "Accio",
    phrases = ["ack-e-oh"],
    policy = [SpellPolicy.Online, SpellPolicy.Channelling, SpellPolicy.SameWorld, SpellPolicy.Alive],
    colour = "#7EB53F"
)
class SpellSummonEntity(context: SpellContext) : AbstractSpell(context) {
    private val _range by 32.0.option()
    private val _snapDistance by 0.5.option()
    private val _force by 1.1.option()
    private val _maxDuration by 200.option()

    private lateinit var _target: Entity
    private lateinit var _effect: HelixEffect

    override fun init() {
        super.init()

        val entity: Entity? = raytraceEntity(
            range = _range,
            filter = { player.canAffect(it) && (it is LivingEntity || it is Item) }
        )?.hitEntity
        if (entity == null) return cancel()

        _target = entity
        if (_target is Item) {
            val item: ItemStack = (_target as Item).itemStack.clone()
            _target =
                _target.world.spawn(_target.location, ItemDisplay::class.java, CreatureSpawnEvent.SpawnReason.CUSTOM) {
                    it.isPersistent = false
                    it.teleportDuration = 4
                    it.setItemStack(item)
                    it.rescale(0.5)
                }
            entity.remove()
        }

        if (!lock(_target, setOf(SpellLock.LockType.Displacement))) return cancel()

        _effect = HelixEffect(effectManager)
        _effect.strands = 2
        _effect.particles = 10
        _effect.radius = (_target.collisionRadius() * 1.2).toFloat()
        _effect.orient = true
        _effect.enableRotation = true
        _effect.type = EffectType.INSTANT
        _effect.particle = Particle.SMALL_GUST

        controls.castOrigin.sound(Sound.ENTITY_FISHING_BOBBER_THROW, SoundCategory.PLAYERS, 0.5f, 0.5f)
        _target.location.sound(Sound.ENTITY_WITHER_SHOOT, SoundCategory.PLAYERS, 0.25f, 0.65f)
        (_target as? LivingEntity)?.setWeightless(true)
    }

    override fun tick() {
        if (
            _target.isDead
            || !canAffect(_target)
            || !isLocked(_target, setOf(SpellLock.LockType.Displacement))
        )
            return cancel()

        (_target as? LivingEntity)?.noDamageTicks = 5

        val dest: Location = if (_target is ItemDisplay)
            if (player.equipment.itemInOffHand.isEmpty) controls.offHand else controls.mainHandExtreme
        else
            controls.castOrigin.add(controls.castDirection.normalize().multiply(1.5))

        val dir: Vector = _target.location.towards(dest)
        val step: Location = _target.location
            .setDirection(dir)
            .add(dir.normalize().multiply(_force))

        _effect.location = step.clone().add(0.0, _target.height * 0.5, 0.0)
        _effect.onRun()

        if (runningTicks >= _maxDuration || step.distance(dest) <= _snapDistance) {
            _target.teleport(dest)

            if (_target is ItemDisplay) {
                val item: ItemStack = (_target as ItemDisplay).itemStack
                if (player.equipment.itemInOffHand.isEmpty)
                    player.equipment.setItemInOffHand(item)
                else
                    _target.world.dropItem(dest, item) {
                        it.owner = player.uniqueId
                        it.thrower = player.uniqueId
                        it.pickupDelay = 0
                    }
            }

            return cancel()
        }

        _target.teleport(step)
    }

    override fun cancel(reason: SpellCancelReason) {
        super.cancel(reason)

        ::_target.ifInit {
            if (it is LivingEntity) {
                it.setWeightless(false)
            } else if (it is ItemDisplay) {
                it.remove()
                if (reason != SpellCancelReason.Finished)
                    it.world.dropItem(it.location, it.itemStack) {
                        it.owner = player.uniqueId
                        it.thrower = player.uniqueId
                        it.pickupDelay = 0
                    }
            }
        }
    }
}