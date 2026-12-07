package me.rime.minecraft.voidtongue.command

import com.sun.tools.javac.tree.TreeInfo.args
import io.papermc.paper.command.brigadier.BasicCommand
import io.papermc.paper.command.brigadier.CommandSourceStack
import me.rime.minecraft.voidtongue.Voidtongue.Companion.spellService
import me.rime.minecraft.voidtongue.data.caster
import me.rime.minecraft.voidtongue.util.format
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class CastCommand : BasicCommand {
    override fun execute(
        source: CommandSourceStack,
        args: Array<out String>
    ) {
        if (source.executor !is Player) {
            source.sendReply(format("<red>Only players can run this command."))
            return
        }

        (source.executor as? Player)?.caster?.let { caster ->
            spellService
                .getSpellById(args[0])
                ?.let { spellService.castSpell(caster, it) }
        }
    }

    override fun canUse(sender: CommandSender): Boolean = sender.isOp
}