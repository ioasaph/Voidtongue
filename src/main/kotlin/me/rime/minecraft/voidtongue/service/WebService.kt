package me.rime.minecraft.voidtongue.service

import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.event.CasterLoadEvent
import me.rime.minecraft.voidtongue.event.CasterRemoveEvent
import org.bukkit.event.EventHandler
import kotlin.random.Random

class WebService : AbstractService {
    companion object {
        const val TOKEN_LENGTH: Int = 64
        val TOKEN_CHARSET: CharArray = "1234567890AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz"
            .toCharArray()
    }

    private val _tokens: MutableMap<String, Caster>

    constructor() : super() {
        this._tokens = mutableMapOf()
    }

    @EventHandler fun onCasterLoad(event: CasterLoadEvent) = this.resetToken(event.caster)
    @EventHandler fun onCasterRemove(event: CasterRemoveEvent) = this.removeTokens(event.caster)

    fun getCasterByToken(token: String): Caster? = this._tokens[token]

    fun resetToken(caster: Caster): String {
        val token: String = this.generateToken()

        this.removeTokens(caster)
        this._tokens[token] = caster
        return token
    }

    private fun removeTokens(caster: Caster) = this._tokens.entries.removeIf { it.value == caster }

    private fun generateToken(): String {
        val random: Random = Random.Default
        val token: Array<Char> = Array(TOKEN_LENGTH) {
            TOKEN_CHARSET[random.nextInt(0, TOKEN_LENGTH)]
        }

        return token.joinToString("")
    }

    override fun stop() {
    }
}