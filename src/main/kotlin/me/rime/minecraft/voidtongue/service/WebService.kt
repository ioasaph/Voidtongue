package me.rime.minecraft.voidtongue.service

import io.ktor.http.ContentType.Application.Json
import io.ktor.server.application.Application
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.config
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.event.CasterLoadEvent
import me.rime.minecraft.voidtongue.event.CasterRemoveEvent
import me.rime.minecraft.voidtongue.service.web.RecogniserData
import me.rime.minecraft.voidtongue.service.web.SpellResponse
import me.rime.minecraft.voidtongue.service.web.game
import me.rime.minecraft.voidtongue.util.log
import me.rime.minecraft.voidtongue.util.task
import org.bukkit.event.EventHandler
import kotlin.io.encoding.Base64
import kotlin.random.Random

class WebService : AbstractService {
    companion object {
        const val TOKEN_LENGTH: Int = 64
        val TOKEN_CHARSET: CharArray = "1234567890AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz"
            .toCharArray()
    }

    val spellList: Array<SpellResponse>

    private val _tokens: MutableMap<String, Caster>
    private val _server: EmbeddedServer<*, *>

    private var _prefix: String

    constructor() : super() {
        this._tokens = mutableMapOf()
        this._server = embeddedServer(
            factory = Netty,
            port = config.getInt("web.port"),
            host = config.getString("web.host")!!,
        ) { game()}

        this.spellList = Voidtongue.spellService.spells
            .map { meta -> SpellResponse(meta.id, meta.phrases) }
            .toTypedArray()

        this._prefix = "http://"
        this._server.start(wait = false)
    }

    @EventHandler
    fun onCasterLoad(event: CasterLoadEvent) {
        this.createNewSession(event.caster)
    }

    @EventHandler
    fun onCasterRemove(event: CasterRemoveEvent) {
        this.removeToken(event.caster)
    }

    fun getCasterByToken(token: String): Caster? = this._tokens[token]

    fun createNewSession(caster: Caster) {
        val api: String = "${config.getString("web.host")}:${config.getString("web.port")}"
        val data: RecogniserData = RecogniserData(this.resetToken(caster), api)

        val encoded: String = Base64.encode(
            Json { }
                .encodeToString(data)
                .encodeToByteArray()
        )

        val link: String = "${this._prefix}${config.getString("web.recogniser")}?data=$encoded"
        task {
            caster.log("New session created,<yellow><click:open_url:$link> [CLICK HERE] </click><reset>to open")
            caster.log("Reset your session by running<yellow><click:run_command:/session> /session </click><reset>or rejoining")
        }
    }

    private fun resetToken(caster: Caster): String {
        val token: String = this.generateToken()

        this.removeToken(caster)
        this._tokens[token] = caster
        return token
    }

    private fun removeToken(caster: Caster) = this._tokens.entries.removeIf { it.value == caster }

    private fun generateToken(): String {
        val random: Random = Random.Default
        val token: Array<Char> = Array(TOKEN_LENGTH) {
            TOKEN_CHARSET[random.nextInt(0, TOKEN_CHARSET.count())]
        }

        return token.joinToString("")
    }

    override fun stop() {
        this._server.stop()
    }
}