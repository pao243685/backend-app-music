package com.example

import com.example.config.configureDatabases
import com.example.config.configureRouting
import com.example.config.configureSerialization
import com.example.config.configureStatusPages
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 3000, host = "0.0.0.0") {
        configureSerialization()
        configureDatabases()
        configureRouting()
        configureStatusPages()
    }.start(wait = true)
}