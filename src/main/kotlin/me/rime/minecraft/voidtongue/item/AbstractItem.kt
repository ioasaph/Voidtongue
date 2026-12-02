package me.rime.minecraft.voidtongue.item

import me.rime.minecraft.voidtongue.Voidtongue
import org.bukkit.NamespacedKey
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

/** Custom item class for special items with extended functionality. */
abstract class AbstractItem {
    /** The unique string ID of the item. */
    protected val id: String

    /** The namespaced key used to mark vanilla items as this item. */
    protected val namespace: NamespacedKey

    /**
     * Constructs a new item with the given ID.
     *
     * IDs may only contain lowercase alphanumeric characters, periods, underscores, hyphens, and forward slashes.
     * @param id The ID for the item to be recognised by
     */
    protected constructor(id: String) {
        this.id = id
        this.namespace = Voidtongue.getNamespace("item/${id}")

        if (this is Listener)
            Voidtongue.registerListener(this)
    }

    /**
     * Intermediate step to create the initial item and apply metadata.
     * @return The item with the metadata applied
     */
    protected abstract fun build(): ItemStack

    /**
     * Creates an instance of the item.
     * @return The new instance as a tangible item stack.
     */
    fun create(): ItemStack {
        val item = this.build()
        val meta = item.itemMeta
        meta.persistentDataContainer.set(this.namespace, PersistentDataType.BOOLEAN, true)
        item.itemMeta = meta

        return item
    }

    /**
     * Checks whether the given item stack is an instance of this custom item.
     * @param item The item to check
     * @return True if the item is: not null, not empty and has the same ID
     */
    fun isInstance(item: ItemStack?): Boolean {
        return item?.itemMeta?.persistentDataContainer?.has(this.namespace) == true
    }
}