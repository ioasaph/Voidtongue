package me.rime.minecraft.voidtongue.data.registry

abstract class AbstractRegistry<T : Identifiable> : Iterable<T> {
    private val items: MutableMap<String, T> = mutableMapOf()

    protected open fun <V : T> register(item: V): V {
        items[item.id] = item
        return item
    }

    fun get(id: String): T? = this.items[id]

    override fun iterator(): Iterator<T> = this.items.values.iterator()
}