package me.rime.minecraft.voidtongue.spell

import me.rime.minecraft.voidtongue.Voidtongue
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty

fun <T> T.option() = PropertyDelegateProvider<AbstractSpell, ReadOnlyProperty<AbstractSpell, T>> {
    spell, property ->
        ReadOnlyProperty { _, _ -> Voidtongue.configService.getSpellOption(spell, property, this@option) }
}