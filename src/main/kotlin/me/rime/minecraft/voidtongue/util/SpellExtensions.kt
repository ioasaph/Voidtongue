@file:Suppress("DEPRECATION")

package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.data.caster
import me.rime.minecraft.voidtongue.spell.AbstractSpell
import me.rime.minecraft.voidtongue.spell.SpellCasterDeath
import me.rime.minecraft.voidtongue.spell.SpellCasterDeathCause
import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.attribute.Attribute
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MainHand
import org.bukkit.metadata.MetadataValue

private val unbreakable = setOf(Material.BEDROCK, Material.BARRIER)

// Permissions
fun Player.canAffect(block: Block): Boolean =
    block.type !in unbreakable

fun Player.canAffect(entity: Entity): Boolean {
    if (entity is Player) {
        if (entity.isVanished())
            return false
        else if (caster?.immune == true || entity.gameMode.isInvulnerable)
            return false
    }

    return entity == this
}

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


// Entity attributes

val LivingEntity.maxHealth: Double; get() = this.getAttribute(Attribute.MAX_HEALTH)?.value ?: 0.0