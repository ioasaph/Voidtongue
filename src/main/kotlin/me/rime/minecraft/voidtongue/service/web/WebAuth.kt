package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.origin
import io.ktor.server.request.header
import io.ktor.server.request.host
import io.ktor.server.response.respond
import io.ktor.util.*
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster

private val header: String = "Authorisation"
private val key = AttributeKey<Caster>("RequestCaster")

val ApplicationCall.caster: Caster
    get() = attributes[key]

private fun normaliseIPV6(ip: String) = ip.removePrefix("::ffff:")

val AuthCaster = createApplicationPlugin(name = "AuthCaster") {
    onCall { call ->
        val token: String? = call.request.header(header)
        if (token == null) {
            call.respond(HttpStatusCode.Unauthorized, StatusResponse(false, "Missing $header header."))
            return@onCall
        }

        val caster: Caster? = Voidtongue.webService.getCasterByToken(token)
        if (caster == null) {
            call.respond(HttpStatusCode.Unauthorized, StatusResponse(false, "Invalid token."))
            return@onCall
        }

        val requestIp: String = normaliseIPV6(call.request.origin.remoteHost)
        val casterIp: String = caster.player.address?.address?.hostAddress ?: "0.0.0.0"
        if (requestIp != casterIp) {
            call.respond(HttpStatusCode.Forbidden, StatusResponse(false, "Identity mismatch."))
            return@onCall
        }

        call.attributes.put(key, caster)
    }
}