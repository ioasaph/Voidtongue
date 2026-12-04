package me.rime.minecraft.voidtongue.service.web

import io.ktor.server.application.*
import io.ktor.server.response.*

val Corp = createApplicationPlugin("Corp") {
    onCallRespond { call ->
        call.response.header("Cross-Origin-Resource-Policy", "cross-origin")
    }
}