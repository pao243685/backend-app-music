package com.example.routes

import com.example.models.Artista
import com.example.models.ErrorMessage
import com.example.services.ArtistService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.artistaRoutes() {
    route("/artistas") {

        post {
            try {
                val artistaRequest = call.receive<Artista>()
                val createdArtista = ArtistService.createArtista(artistaRequest)
                call.respond(HttpStatusCode.Created, createdArtista)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("error al crear artista", e.localizedMessage))
            }
        }

        get {
            val artistas = ArtistService.getAllArtistas()
            call.respond(HttpStatusCode.OK, artistas)
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ErrorMessage("falta artista ID ")
            )

            ArtistService.getArtistaById(id)?.let { artista ->
                call.respond(HttpStatusCode.OK, artista)
            } ?: call.respond(
                HttpStatusCode.NotFound,
                ErrorMessage("Artista no encontrado", "ID: $id")
            )
        }

        put("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta Artista ID")
                )

                val artistaData = call.receive<Artista>()

                if (ArtistService.updateArtista(id, artistaData)) {
                    call.respond(HttpStatusCode.OK, artistaData.copy(id = id))
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Artista no encontrado", "ID: $id"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage(" error", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("error al actualizar", e.localizedMessage))
            }
        }

        delete("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta artista ID")
                )

                if (ArtistService.deleteArtista(id)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Artista no encontrado", "ID: $id"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.Conflict,
                    ErrorMessage("no se pudo borrar", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error al borrar", e.localizedMessage))
            }
        }
    }
}