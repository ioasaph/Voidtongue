package me.rime.minecraft.voidtongue.item

import me.rime.minecraft.voidtongue.util.format
import me.rime.minecraft.voidtongue.util.log
import org.bukkit.Material
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class ItemWand : AbstractItem("wand", 0.3) {
    override fun build(): ItemStack {
        val wand: ItemStack = ItemStack(Material.STICK, 1)

        wand.editMeta { meta: ItemMeta ->
            meta.customName(format("<!i><yellow>Wand"))
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS)
            meta.setMaxStackSize(1)
        }

        return wand
    }

    fun containsWand(inventory: Inventory?): Boolean =
        inventory?.storageContents?.any(this::isInstance) == true

    fun hasWand(holder: InventoryHolder?): Boolean = this.containsWand(holder?.inventory)
    fun hasWandEquipped(caster: LivingEntity?): Boolean = this.isInstance(caster?.equipment?.itemInMainHand)

    @EventHandler
    fun onWandDropDeath(event: PlayerDeathEvent) { // Prevent wands being lost on death
        event.drops.removeIf(this::isInstance) // Does remove duplicates
        event.itemsToKeep.add(this.build())
    }

    @EventHandler
    fun onWandDrop(event: PlayerDropItemEvent) {
        if (!this.isInstance(event.itemDrop.itemStack))
            return

        if (event.player.inventory.count(this::isInstance) == 0) { // Have at least one wand
            event.isCancelled = true
            event.player.log("<red>You can't drop your only wand.")
        }
    }
}