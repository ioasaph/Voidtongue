package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import me.rime.minecraft.voidtongue.Voidtongue
import kotlin.time.Duration.Companion.seconds

fun cleanPhrase(phrase: String): String = phrase.trim().lowercase().replace('-', ' ')

fun Application.game() {
    install(ContentNegotiation) { json(Json) }
    install(RateLimit) {
        register(RateLimitName("game")) {
            rateLimiter(limit = 60, refillPeriod = 60.seconds)
            requestKey { call -> call.request.origin.remoteHost }
        }
    }

    routing {
        get("/") {
            call.respond(HttpStatusCode.OK, StatusResponse())
        }

        rateLimit(RateLimitName("game")) {
            install(AuthCaster)

            get("/spells") {
                call.respond(HttpStatusCode.OK, Voidtongue.webService.spellList)
            }
        }

        route("{...}") {
            handle {
                call.respond(HttpStatusCode.NotFound, StatusResponse(false))
            }
        }
    }
}