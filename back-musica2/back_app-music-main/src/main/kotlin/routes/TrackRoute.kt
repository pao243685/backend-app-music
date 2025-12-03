package com.example.routes

import com.example.models.ErrorMessage
import com.example.models.Track
import com.example.services.TrackService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.trackRoutes() {
    route("/tracks") {

        post {
            try {
                val trackRequest = call.receive<Track>()
                val newTrack = TrackService.createTrack(trackRequest)
                call.respond(HttpStatusCode.Created, newTrack)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.message, "track"))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("no se pudo crear", e.localizedMessage))
            }
        }

        get {
            val tracks = TrackService.getAllTracks()
            call.respond(HttpStatusCode.OK, tracks)
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ErrorMessage("falta Track ID", null, "id")
            )

            TrackService.getTrackById(id)?.let { track ->
                call.respond(HttpStatusCode.OK, track)
            } ?: call.respond(
                HttpStatusCode.NotFound,
                ErrorMessage("Track no encontrado", "ID: $id", "id")
            )
        }

        put("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@put call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta Track ID", null, "id")
                )

                val trackData = call.receive<Track>()

                if (TrackService.updateTrack(id, trackData)) {
                    call.respond(HttpStatusCode.OK, trackData.copy(id = id))
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Track no encontrado", "ID: $id", "id"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error", e.message, "track"))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorMessage("fallo actualizaar", e.localizedMessage))
            }
        }

        delete("/{id}") {
            try {
                val id = call.parameters["id"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorMessage("falta Track ID", null, "id")
                )

                if (TrackService.deleteTrack(id)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound,
                        ErrorMessage("Track no encontrada", "ID: $id", "id"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest,
                    ErrorMessage("error al borrar", e.localizedMessage))
            }
        }
    }
}