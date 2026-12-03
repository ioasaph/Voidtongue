package me.rime.minecraft.voidtongue.service.web

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer.json
import kotlin.time.Duration.Companion.seconds

fun cleanPhrase(phrase: String): String = phrase.trim().lowercase().replace('-', ' ')

fun Application.game() {
    install(ContentNegotiation) { json() }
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

            route("/game") {
                get("/spells") {

                }
            }
        }
    }
}