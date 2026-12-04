package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import me.rime.minecraft.voidtongue.Voidtongue
import me.rime.minecraft.voidtongue.data.Caster
import me.rime.minecraft.voidtongue.spell.SpellMeta
import me.rime.minecraft.voidtongue.util.task
import kotlin.time.Duration.Companion.seconds

fun Application.game() {
    install(ContentNegotiation) { json(Json) }
    install(RateLimit) {
        register(RateLimitName("game")) {
            rateLimiter(limit = 1, refillPeriod = 1.seconds)
            requestKey { call -> call.request.origin.remoteHost }
        }
    }

    routing {
        install(Corp)
        install(CORS) {
            anyHost() // TODO Restrict to recogniser domain
            allowHeader(HttpHeaders.Authorization)
            allowHeader(HttpHeaders.ContentType)
            allowMethod(HttpMethod.Get)
            allowMethod(HttpMethod.Post)

            if (cf)
                allowHeader(cfConnectingIp)
        }

        get("/") {
            call.respond(HttpStatusCode.OK, StatusResponse(true, null))
        }

        route("/game") {
            install(AuthCaster)

            rateLimit(RateLimitName("game")) {
                get("/spells") {
                    call.respond(HttpStatusCode.OK, Voidtongue.webService.spellList)
                }

                post("/cast") {
                    val request: CastRequest = call.receive<CastRequest>()
                    val meta: SpellMeta? = Voidtongue.spellService.getSpellById(request.id)
                    if (meta == null) {
                        call.respond(HttpStatusCode.BadRequest, StatusResponse(false, "Invalid spell."))
                        return@post
                    }

                    val caster: Caster = call.caster
                    if (!Voidtongue.spellService.canCastSpell(caster, meta)) {
                        call.respond(HttpStatusCode.BadRequest, StatusResponse(false, "Cannot cast spell."))
                        return@post
                    }

                    call.respond(HttpStatusCode.OK, StatusResponse(true, "Cast spell."))
                    task { Voidtongue.spellService.castSpell(caster, meta) }
                }
            }
        }

        route("{...}") {
            handle {
                call.respond(HttpStatusCode.NotFound, StatusResponse(false, "Are you lost, babygirl?"))
            }
        }
    }
}