package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.spell.SpellMeta

private const val prefix: String = "vt"

// Spells
private const val spells: String = "$prefix.spell."

fun SpellMeta.localise(key: String): String = "$spells.${this.id}.$key"
val SpellMeta.name: String; get() = "<tr_or:${localise("name")}:'${this.id}'>"