package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.*
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.config
import me.rime.minecraft.voidtongue.data.Caster

val cf: Boolean = config.getBoolean("web.cf_tunnel")
const val cfConnectingIp: String = "CF-Connecting-IP"

private val key = AttributeKey<Caster>("RequestCaster")

val ApplicationCall.caster: Caster
    get() = attributes[key]

val AuthCaster = createRouteScopedPlugin(name = "AuthCaster") {
    onCall { call ->
        val token: String? = call.request.header(HttpHeaders.Authorization)
        if (token == null) {
            call.respond(HttpStatusCode.Unauthorized, StatusResponse(false, "Missing ${HttpHeaders.Authorization} header."))
            return@onCall
        }

        val caster: Caster? = Voidtongue.webService.getCasterByToken(token)
        if (caster == null) {
            call.respond(HttpStatusCode.Unauthorized, StatusResponse(false, "Invalid token."))
            return@onCall
        }

        var requestIp: String = call.request.origin.remoteHost
        if (cf)
            requestIp = call.request.header(cfConnectingIp) ?: requestIp

        val casterIp: String = caster.player.address?.address?.hostAddress ?: "0.0.0.0"
        if (requestIp != casterIp) {
            call.respond(HttpStatusCode.Forbidden, StatusResponse(false, "Identity mismatch."))
            return@onCall
        }

        call.attributes.put(key, caster)
    }
}