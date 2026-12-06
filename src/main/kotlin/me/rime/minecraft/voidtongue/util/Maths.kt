package me.rime.minecraft.voidtongue.util

import com.sun.tools.javac.jvm.Items
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.caster
import me.rime.minecraft.voidtongue.item.ItemWand
import me.rime.minecraft.voidtongue.spell.AbstractSpell
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.attribute.Attribute
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.Container
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.Waterlogged
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.inventory.MainHand
import org.bukkit.util.Vector
import org.joml.Quaternionf
import kotlin.math.*


val CARDINALS = arrayOf(
    BlockFace.NORTH,
    BlockFace.EAST,
    BlockFace.SOUTH,
    BlockFace.WEST
)

fun Vector.rotateAround(axis: Vector, degrees: Double): Vector {
    if (axis.lengthSquared() == 0.0)
        return clone()

    val unit = axis.clone().normalize()
    val angle = Math.toRadians(degrees)
    val cos = cos(angle)
    val sin = sin(angle)

    return clone().multiply(cos)
        .add(unit.clone().crossProduct(this).multiply(sin))
        .add(unit.multiply(unit.dot(this) * (1.0 - cos)))
}

fun Vector.orthogonal(degrees: Double = 0.0, length: Double = 1.0): Vector {
    if (length == 0.0)
        return Vector()

    val axis = clone()
    if (axis.lengthSquared() == 0.0) return Vector(length, 0.0, 0.0)

    val reference = if (abs(axis.normalize().x) < 0.9)
        Vector(1.0, 0.0, 0.0)
    else
        Vector(0.0, 1.0, 0.0)

    return axis.crossProduct(reference).normalize()
        .multiply(length)
        .rotateAround(axis, degrees)
}

fun Location.towards(target: Location): Vector = target.toVector().subtract(toVector())

fun Location.awayFrom(other: Location): Vector = other.toVector().subtract(toVector())

fun Location.lerp(target: Location, scale: Double): Location {
    require(world == target.world) { "Locations must belong to the same world" }

    return this.clone()
        .add(
            target.toVector().subtract(toVector())
                .multiply(scale)
        )
}

fun Location.centre(other: Location): Location = lerp(other, 0.5)

fun Location.pointsBetween(other: Location, segments: Int): List<Location> {
    require(segments >= 1) { "Segments must be at least 1" }
    if (world != other.world)
        return emptyList()

    return (1 until segments).map { lerp(other, it.toDouble() / segments) }
}

fun Location.bezierPoint(control: Location, end: Location, t: Double): Location {
    require(world == control.world && world == end.world) {
        "Locations must belong to the same world"
    }

    val inverse = 1.0 - t

    return clone().multiply(inverse * inverse)
        .add(control.clone().multiply(2.0 * inverse * t))
        .add(end.clone().multiply(t * t))
}

fun Location.bezierCurve(control: Location, end: Location, segments: Int): List<Location> {
    require(segments >= 1) { "Segments must be at least 1" }

    return (1 until segments).map {
        bezierPoint(control, end, it.toDouble() / segments)
    }
}

fun Location.getLeftSide(distance: Double): Location {
    val angle = Math.toRadians(yaw.toDouble())
    return clone().add(Vector(cos(angle), 0.0, sin(angle)).multiply(distance))
}

fun Location.getRightSide(distance: Double): Location = getLeftSide(-distance)

fun Player.getLeftHandLocation(): Location =
    location.getLeftSide(0.55)
        .add(0.0, 1.2 - if (isSneaking) 0.4 else 0.0, 0.0)
        .add(location.direction.multiply(0.4))

fun Player.getRightHandLocation(): Location =
    location.getRightSide(0.55)
        .add(0.0, 1.2 - if (isSneaking) 0.4 else 0.0, 0.0)
        .add(location.direction.multiply(0.4))

fun Player.getHandLocation(hand: MainHand): Location
    = if (hand == MainHand.LEFT) getLeftHandLocation() else getRightHandLocation()

val Player.offHand; get() = if (mainHand == MainHand.RIGHT) MainHand.LEFT else MainHand.RIGHT

fun Location.canFitPlayer(): Boolean =
    block.let {
        it.getRelative(0, 1, 0).isPassable &&
                it.getRelative(0, 2, 0).isPassable
    }

fun Location.nearbyEntities(radius: Double): List<Entity> =
    world.getNearbyEntities(this, radius, radius, radius).toList()

fun Location.nearbySpells(
    radius: Double,
    vararg types: Class<out AbstractSpell>
): List<AbstractSpell> {
    val radiusSquared = radius * radius

    return Voidtongue.spellService.activeSpells.filter { spell ->
        (types.isEmpty() || types.any { it == spell.javaClass }) &&
                spell.getLocations().any {
                    it.world == world && it.distanceSquared(this) <= radiusSquared
                }
    }
}

fun Location.sendBlockChange(data: BlockData) {
    Bukkit.getOnlinePlayers().forEach { it.sendBlockChange(this, data) }
}

fun Entity.collisionRadius(): Double = sqrt(height * height + width * width) / 2.0

fun Location.isObstructed(other: Location): Boolean {
    if (world != other.world) return true

    val direction = towards(other)
    val distance = direction.length()

    if (distance == 0.0) return false

    direction.normalize()

    for (i in 0..ceil(distance).toInt()) {
        val material = clone()
            .add(
                direction
                    .clone()
                    .multiply(i.coerceAtMost((distance + 1).toInt()))
            )
            .block.type

        if (!material.isAir && !material.isWater())
            return true
    }

    return false
}

// Block and material extensions
fun Material.isTransparent(): Boolean =
    !isOccluding && !isSolid

fun Material.isWater(): Boolean =
    this in setOf(
        Material.WATER,
        Material.SEAGRASS,
        Material.TALL_SEAGRASS,
        Material.KELP_PLANT,
        Material.KELP,
        Material.BUBBLE_COLUMN
    )

fun BlockData.isWater(): Boolean = (this as? Waterlogged)?.isWaterlogged ?: material.isWater()

fun Block.isWater(): Boolean = state !is Container && this.blockData.isWater()

fun Location.nearbyBlocks(radius: Double): List<Block> {
    require(radius >= 0.0) { "Radius cannot be negative" }

    val radiusSquared = radius * radius
    val range = ceil(radius).toInt()

    return buildList {
        for (x in blockX - range..blockX + range)
            for (y in blockY - range..blockY + range)
                for (z in blockZ - range..blockZ + range) {
                    val block = world.getBlockAt(x, y, z)
                    if (block.location.distanceSquared(this@nearbyBlocks) <= radiusSquared)
                        add(block)
                }
    }
}

fun Location.heightFromGround(max: Int): Int {
    var block = block

    repeat(max) { height ->
        block = block.getRelative(BlockFace.DOWN)
        if (block.isSolid) return height
    }

    return max
}

fun Location.zigZags(target: Location): Int = (distance(target) * 0.6).toInt().coerceAtLeast(1)

fun Quaternionf.fromArray(array: FloatArray): Quaternionf {
    require(array.size >= 4) { "A quaternion requires four components" }
    return Quaternionf(array[1], array[2], array[3], array[0])
}

fun Vector.toQuaternion(): Quaternionf =
    Quaternionf(x.toFloat(), y.toFloat(), z.toFloat(), 0f)

fun Location.isPointingAt(target: Location, threshold: Double): Boolean {
    val direction = direction
    val towards = towards(target)

    if (towards.lengthSquared() == 0.0) return true

    return direction.normalize().dot(towards.normalize()) >= threshold
}