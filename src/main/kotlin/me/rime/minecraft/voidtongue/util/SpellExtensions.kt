@file:Suppress("DEPRECATION")

package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.Voidtongue.Companion.getNamespace
import me.rime.minecraft.voidtongue.data.caster
import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellCasterDeath
import me.rime.minecraft.voidtongue.spell.SpellCasterDeathCause
import org.bukkit.FluidCollisionMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.Tag
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.block.Block
import org.bukkit.entity.Boss
import org.bukkit.entity.Display
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MainHand
import org.bukkit.metadata.MetadataValue
import org.bukkit.util.RayTraceResult
import org.bukkit.util.Vector
import java.util.function.Predicate
import kotlin.reflect.KMutableProperty0

private val unbreakable = setOf(Material.BEDROCK, Material.BARRIER)

// Permissions
fun Player.canAffect(block: Block): Boolean =
    block.type !in unbreakable

fun Player.canAffect(entity: Entity): Boolean {
    if (entity is Player) {
        if (entity == this || entity.isVanished())
            return false
        else if (caster?.immune == true || entity.gameMode.isInvulnerable)
            return false
    } else if (entity is Boss)
        return false

    return true
}

fun AbstractSpell.canAffect(entity: Entity?): Boolean = entity != null && player.canAffect(entity)
fun AbstractSpell.canAffect(block: Block?): Boolean = block != null && player.canAffect(block)

fun Entity.isVanished(): Boolean =
    getMetadata("vanished").any(MetadataValue::asBoolean)

// Blocks

fun Material.isBreakable(): Boolean =
    this !in unbreakable

fun Block.isBreakable(): Boolean =
    type.isBreakable()

fun Player.changeBlock(
    block: Block,
    material: Material
): Boolean {
    if (block.type == material || !canAffect(block)) return false

    val state = block.state

    state.type = material
    state.update(true)

    return true
}

fun Block.changeTo(
    player: Player,
    material: Material,
): Boolean = player.changeBlock(this, material)

@SafeVarargs
fun Material.isTagged(vararg tags: Tag<Material>): Boolean =
    tags.any { it.isTagged(this) }

// Damage

fun AbstractSpell.damage(
    victim: LivingEntity,
    amount: Double,
    cause: SpellCasterDeathCause
): Boolean {
    if (!this.player.canAffect(victim) || victim.noDamageTicks > 1)
        return false

    (victim as? Player)?.caster?.death = SpellCasterDeath(cause, victim, this.player)
    victim.damage(amount, this.player)
    return true
}

// Inventory

private fun Inventory.canStore(item: ItemStack): Boolean {
    var remaining = item.amount

    for (stack in storageContents) {
        remaining -= when {
            stack == null || stack.type.isAir -> item.maxStackSize
            stack.isSimilar(item) ->
                (stack.maxStackSize - stack.amount).coerceAtLeast(0)
            else -> 0
        }

        if (remaining <= 0) return true
    }

    return false
}

fun Player.getHeldItem(hand: MainHand): ItemStack
    = if (hand == mainHand) equipment.itemInMainHand else equipment.itemInOffHand

// Common functions
fun AbstractSpell.raytrace(
    origin: Location = caster.controls.castOrigin,
    direction: Vector = caster.controls.castDirection,
    range: Double = 32.0,
    hitbox: Double = 1.0,
    fluidCollision: FluidCollisionMode = FluidCollisionMode.NEVER,
    lineOfSight: Boolean = true,
    entityFilter: Predicate<Entity> = { it != player && player.canAffect(it) },
    blockFilter: Predicate<Block> = { it.isSolid }
): RayTraceResult? = origin.world.rayTrace(
    origin,
    direction,
    range,
    fluidCollision,
    lineOfSight,
    hitbox,
    entityFilter,
    blockFilter
)

private val standardHitboxes: Array<Double> = arrayOf(0.0, 0.05, 0.25, 0.5, 0.75, 1.0, 1.25, 1.5)
fun AbstractSpell.raytraceEntity(
    range: Double = 32.0,
    hitboxes: Array<Double> = standardHitboxes,
    lineOfSight: Boolean = true,
    filter: Predicate<Entity> = { player.canAffect(it) }
): RayTraceResult? {
    repeat(hitboxes.size) {
        val result: RayTraceResult? = raytrace(range = range, hitbox = hitboxes[it], lineOfSight = lineOfSight, entityFilter = filter)
        if (result?.hitEntity != null && result.hitEntity != player)
            return result
    }

    return null
}

fun Location.sound(
    sound: Sound,
    category: SoundCategory = SoundCategory.MASTER,
    volume: Float = 1.0f,
    pitch: Float = 1.0f
) {
    this.world.playSound(this, sound, category, volume, pitch)
}

fun Display.rescale(x: Float, y: Float, z: Float) {
    val t = transformation
    t.scale.set(x, y, z)
    transformation = t
}

fun Display.rescale(d: Double) {
    rescale(d.toFloat(), d.toFloat(), d.toFloat())
}

inline fun <T> KMutableProperty0<T>.ifInit(block: (T) -> Unit) {
    runCatching(::get).getOrNull()?.let(block)
}

// Entity attributes

fun LivingEntity.setWeightless(weightless: Boolean) {
    getAttribute(Attribute.GRAVITY)?.let { attr ->
        val modifier: AttributeModifier = AttributeModifier(
            getNamespace("attribute/weightless"),
            -1.0,
            AttributeModifier.Operation.MULTIPLY_SCALAR_1
        )

        if (weightless)
            attr.addTransientModifier(modifier)
        else
            attr.removeModifier(modifier)
    }
}

val LivingEntity.maxHealth: Double; get() = this.getAttribute(Attribute.MAX_HEALTH)?.value ?: 0.0