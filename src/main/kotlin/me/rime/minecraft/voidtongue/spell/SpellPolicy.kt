package me.rime.minecraft.voidtongue.spell

import com.google.common.base.Predicate
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.Voidtongue.Companion.items

/// The policies for a spell that must be true at all times, or it will be cancelled.
enum class SpellPolicy(val predicate: Predicate<AbstractSpell>, val precast: Boolean = false) {
    /// The player isn't already casting the spell.
    Singular({ Voidtongue.spellService.hasSpellInstance(it.caster, it.meta) }, precast = true),

    /// The player is online.
    Online({ it.player.isOnline }),
    /// The player is alive.
    Alive({ !it.player.isDead }),
    /// The player is holding their wand.
    Channelling({ items.wand.hasWandEquipped(it.player) }),
    /// The player is in the same world the spell was cast in.
    SameWorld({ it.player.world == it.context.origin.world })
}