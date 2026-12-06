package me.rime.minecraft.voidtongue.data.registry

import me.rime.minecraft.voidtongue.Voidtongue.Companion.registerListener
import me.rime.minecraft.voidtongue.item.AbstractItem
import me.rime.minecraft.voidtongue.item.ItemWand
import me.rime.minecraft.voidtongue.util.log

class ItemRegistry : AbstractRegistry<AbstractItem>() {
    val wand = register(ItemWand())

    override fun <V : AbstractItem> register(item: V): V {
        registerListener(item)
        super.register(item)

        return item
    }
}