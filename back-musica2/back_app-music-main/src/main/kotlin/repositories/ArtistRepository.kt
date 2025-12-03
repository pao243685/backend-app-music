package com.example.repositories

import com.example.models.Artista
import com.example.tables.Artistas
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

object ArtistRepository {

    fun save(artista: Artista): Artista = transaction {
        val newId = Artistas.insertAndGetId {
            it[name] = artista.name
            it[genre] = artista.genre
            it[createdAt] = Instant.now()
            it[updatedAt] = Instant.now()
        }
        artista.copy(id = newId.toString())
    }

    fun getAll(): List<Artista> = transaction {
        Artistas.selectAll().map { row ->
            Artista(
                id = row[Artistas.id].toString(),
                name = row[Artistas.name],
                genre = row[Artistas.genre]
            )
        }
    }

    fun getById(id: String): Artista? = transaction {
        try {
            Artistas.select { Artistas.id eq UUID.fromString(id) }
                .firstOrNull()?.let { row ->
                    Artista(
                        id = row[Artistas.id].toString(),
                        name = row[Artistas.name],
                        genre = row[Artistas.genre]
                    )
                }
        } catch (e: IllegalArgumentException) {
            null
        }
    }


    fun update(id: String, artista: Artista): Boolean = transaction {
        try {
            Artistas.update({ Artistas.id eq UUID.fromString(id) }) {
                it[name] = artista.name
                it[genre] = artista.genre
                it[updatedAt] = Instant.now()
            } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun delete(id: String): Boolean = transaction {
        try {
            Artistas.deleteWhere { Artistas.id eq UUID.fromString(id) } > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun exists(id: String): Boolean = transaction {
        try {
            Artistas.select { Artistas.id eq UUID.fromString(id) }.count() > 0
        } catch (e: IllegalArgumentException) {
            false
        }
    }
}