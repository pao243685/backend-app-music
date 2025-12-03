package com.example.services

import com.example.models.Artista
import com.example.repositories.ArtistRepository

object ArtistService {

    fun createArtista(artistaData: Artista): Artista {
        require(artistaData.name.isNotBlank()) { "Artista nombre no puede estar vacio" }
        require(artistaData.name.length <= 100) { "Artista nombre no puede exceder 200 caracteres" }
        artistaData.genre?.let {
            require(it.length <= 50) { "genero no puede exceder 50 caracteres" }
        }

        return ArtistRepository.save(artistaData)
    }

    fun getAllArtistas() = ArtistRepository.getAll()

    fun getArtistaById(id: String) = ArtistRepository.getById(id)

    fun updateArtista(id: String, artistaData: Artista): Boolean {
        require(id.isNotBlank()) { "Artist ID no puede estar vacio" }


        require(artistaData.name.isNotBlank()) { "Artista nombre no puede estar vacio" }
        require(artistaData.name.length <= 100) { "Artista nombre no puede exceder 200 caracteres" }
        artistaData.genre?.let {
            require(it.length <= 50) { "genero no puede exceder 50 caracteres" }
        }

        val artistaExists = ArtistRepository.exists(id)
        require(artistaExists) { "Artista con ID $id no existe" }

        return ArtistRepository.update(id, artistaData)
    }

    fun deleteArtista(id: String): Boolean {
        require(id.isNotBlank()) { "Artist ID es requerido" }

        return ArtistRepository.delete(id)
    }

}