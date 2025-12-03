package com.example.repositories

import com.example.models.Album
import com.example.tables.Albumes
import com.example.tables.Artistas
import com.example.tables.Tracks
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

object AlbumRepository {

    fun save(album: Album): Album = transaction {
        val newId = Albumes.insertAndGetId {
            it[title] = album.title
            it[releaseYear] = album.releaseYear
            it[artistId] = UUID.fromString(album.artistId)
            it[createdAt] = Instant.now()
            it[updatedAt] = Instant.now()
        }
        album.copy(id = newId.toString())
    }

    fun getAll(): List<Album> = transaction {
        Albumes.selectAll().map { row ->
            Album(
                id = row[Albumes.id].toString(),
                title = row[Albumes.title],
                releaseYear = row[Albumes.releaseYear],
                artistId = row[Albumes.artistId].toString()
            )
        }
    }

    fun getById(id: String): Album? = transaction {
        try {
            Albumes.select { Albumes.id eq UUID.fromString(id) }
                .firstOrNull()?.let { row ->
                    Album(
                        id = row[Albumes.id].toString(),
                        title = row[Albumes.title],
                        releaseYear = row[Albumes.releaseYear],
                        artistId = row[Albumes.artistId].toString()
                    )
                }
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    fun update(id: String, album: Album): Boolean = transaction {
        try {
            Albumes.update({ Albumes.id eq UUID.fromString(id) }) {
                it[title] = album.title
                it[releaseYear] = album.releaseYear
                it[artistId] = UUID.fromString(album.artistId)
                it[updatedAt] = Instant.now()
            } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun delete(id: String): Boolean = transaction {
        try {
            Albumes.deleteWhere { Albumes.id eq UUID.fromString(id) } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun exists(id: String): Boolean = transaction {
        try {
            Albumes.select { Albumes.id eq UUID.fromString(id) }.count() > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }
}