package me.rime.minecraft.voidtongue.util

import me.rime.minecraft.voidtongue.Voidtongue
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.entity.Player
import java.util.logging.Level

private val mm: MiniMessage = MiniMessage.miniMessage()
private val prefix: Component = format(
    "<!i><dark_grey><shadow:white:0.25>[<colour:#b162cc><shadow:#5a206e:1><b>Stands</b></shadow><dark_grey>]<reset>"
)

fun log(message: String, level: Level = Level.INFO) =
    Voidtongue.plugin.logger.log(level, message)

fun format(message: String): Component = mm.deserialize(message)

fun Player.notify(message: String) =
    this.sendMessage(prefix.appendSpace().append(format(message)))