package com.example.routes

import com.example.models.Album
import com.example.models.ErrorMessage
import com.example.services.AlbumService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.albumRoutes() {
    route("/albumes") {

        post {
            try {
                val albumRequest = call.receive<Album>()
                val newAlbum = AlbumService.createAlbum(albumRequest)
                call.respond(HttpStatusCode.Created, newAlbum)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("Fallo en crear album", e.localizedMessage))
            }
        }

        get {
            val albums = AlbumService.getAllAlbums()
            call.respond(HttpStatusCode.OK, albums)
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ErrorMessage("falta album ID")
            )

            AlbumService.getAlbumById(id)?.let { album ->
                call.respond(HttpStatusCode.OK, album)
            } ?: call.respond(
                HttpStatusCode.NotFound,
                ErrorMessage("el album no existe", "ID: $id")
            )
        }

        put("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta album ID")
                )

                val albumData = call.receive<Album>()

                if (AlbumService.updateAlbum(id, albumData)) {
                    call.respond(HttpStatusCode.OK, albumData.copy(id = id))
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Album no encontrado", "ID: $id"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("actualizar falló", e.localizedMessage))
            }
        }

        delete("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta album ID")
                )

                if (AlbumService.deleteAlbum(id)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Album no encontrado", "ID: $id"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.Conflict,
                    ErrorMessage("no se pude borrar", e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.localizedMessage))
            }
        }
    }
}