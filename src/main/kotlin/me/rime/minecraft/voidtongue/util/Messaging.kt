package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.entity.Player
import java.util.logging.Level

private val mm: MiniMessage = MiniMessage.miniMessage()
private val prefix: Component = format(
    "<!i><b><gradient:#6a25cc:#b586f7:#6a25cc>Voidtongue</gradient></b> <grey>•</grey> <reset>"
)

fun log(message: String, level: Level = Level.INFO) =
    Voidtongue.plugin.logger.log(level, message)

fun format(message: String): Component = mm.deserialize(message)

fun Player.log(message: String)
    = this.sendMessage(prefix.append(format(message)))

fun Player.action(message: String)
    = this.sendActionBar(format("<grey>»<reset> $message <reset><grey>«"))

fun Caster.log(message: String) = this.player.log(message)
fun Caster.action(message: String) = this.player.action(message)