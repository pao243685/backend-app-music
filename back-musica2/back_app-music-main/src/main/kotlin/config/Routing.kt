package com.example.config

import com.example.routes.albumRoutes
import com.example.routes.artistaRoutes
import com.example.routes.trackRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        route("/api") {
            artistaRoutes()
            albumRoutes()
            trackRoutes()
        }
    }
}