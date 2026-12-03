package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.header
import io.ktor.server.response.respond
import io.ktor.util.*
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster

private val header: String = "Authorisation"
private val key = AttributeKey<Caster>("RequestCaster")

val ApplicationCall.caster: Caster
    get() = attributes[key]

val AuthCaster = createApplicationPlugin(name = "AuthCaster") {
    onCall { call ->
        val token: String = call.request.header(header)
            ?: return@onCall

        val caster: Caster = Voidtongue.webService.getCasterByToken(token)
            ?: return@onCall call.respond(HttpStatusCode.Unauthorized, StatusResponse(false, "Unauthorised."))

        call.attributes.put(key, caster)
    }
}