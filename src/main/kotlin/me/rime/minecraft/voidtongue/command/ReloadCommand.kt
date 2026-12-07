package me.rime.minecraft.voidtongue.command

import io.papermc.paper.command.brigadier.BasicCommand
import io.papermc.paper.command.brigadier.CommandSourceStack
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.util.format
import me.rime.minecraft.voidtongue.util.task
import org.bukkit.command.CommandSender

class ReloadCommand : BasicCommand {
    override fun execute(
        source: CommandSourceStack,
        args: Array<out String>
    ) {
        source.sendReply(format("Reloading config..."))

        task {
            Voidtongue.configService.load()
            source.sendReply(format("<green>Reloaded config."))
        }
    }

    override fun canUse(sender: CommandSender): Boolean = sender.isOp
}