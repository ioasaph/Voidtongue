package me.rime.minecraft.voidtongue.service.web

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer.json

fun Application.casting() {
    install(ContentNegotiation) {
        json()
    }

    routing {
        get {

        }
    }
}