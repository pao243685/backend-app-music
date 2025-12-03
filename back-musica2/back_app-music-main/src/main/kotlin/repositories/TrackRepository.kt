package com.example.repositories

import com.example.models.Track
import com.example.tables.Tracks
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

object TrackRepository {

    fun save(track: Track): Track = transaction {
        val newId = Tracks.insertAndGetId {
            it[title] = track.title
            it[duration] = track.duration
            it[albumId] = UUID.fromString(track.albumId)
            it[createdAt] = Instant.now()
            it[updatedAt] = Instant.now()
        }
        track.copy(id = newId.toString())
    }

    fun getAll(): List<Track> = transaction {
        Tracks.selectAll().map { row ->
            Track(
                id = row[Tracks.id].toString(),
                title = row[Tracks.title],
                duration = row[Tracks.duration],
                albumId = row[Tracks.albumId].toString()
            )
        }
    }

    fun getById(id: String): Track? = transaction {
        try {
            Tracks.select { Tracks.id eq UUID.fromString(id) }
                .firstOrNull()?.let { row ->
                    Track(
                        id = row[Tracks.id].toString(),
                        title = row[Tracks.title],
                        duration = row[Tracks.duration],
                        albumId = row[Tracks.albumId].toString()
                    )
                }
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    fun update(id: String, track: Track): Boolean = transaction {
        try {
            Tracks.update({ Tracks.id eq UUID.fromString(id) }) {
                it[title] = track.title
                it[duration] = track.duration
                it[albumId] = UUID.fromString(track.albumId)
                it[updatedAt] = Instant.now()
            } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun delete(id: String): Boolean = transaction {
        try {
            Tracks.deleteWhere { Tracks.id eq UUID.fromString(id) } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun exists(id: String): Boolean = transaction {
        try {
            Tracks.select { Tracks.id eq UUID.fromString(id) }.count() > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun countByAlbumId(albumId: String): Int = transaction {
        try {
            Tracks.select { Tracks.albumId eq UUID.fromString(albumId) }.count()
        } catch (e: IllegalArgumentException) {
            0
        }.toInt()
    }

}