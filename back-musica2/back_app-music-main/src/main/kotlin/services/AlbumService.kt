package com.example.services

import com.example.models.Album
import com.example.repositories.AlbumRepository
import com.example.repositories.ArtistRepository
import com.example.repositories.TrackRepository

object AlbumService {

    fun createAlbum(albumData: Album): Album {

        require(albumData.releaseYear >= 1900) { "releaseyear debe estar arriba de 1900" }
        require(albumData.artistId.isNotBlank()) { "faltaa Artista ID" }

        val artista = ArtistRepository.getById(albumData.artistId)
        require(artista != null) { "Artista con ID ${albumData.artistId} no existe" }

        return AlbumRepository.save(albumData)
    }

    fun getAllAlbums() = AlbumRepository.getAll()

    fun getAlbumById(id: String) = AlbumRepository.getById(id)

    fun updateAlbum(id: String, albumData: Album): Boolean {
        require(id.isNotBlank()) { "falta Album ID" }

        require(albumData.releaseYear >= 1900) { "releaseyear debe estar arriba de 1900" }
        require(albumData.artistId.isNotBlank()) { "faltaa Artista ID" }

        val albumExists = AlbumRepository.exists(id)
        require(albumExists) { "Album con ID $id no existe" }

        val artista = ArtistRepository.getById(albumData.artistId)
        require(artista != null) { "Artista con ID ${albumData.artistId} no existe" }

        return AlbumRepository.update(id, albumData)
    }

    fun deleteAlbum(id: String): Boolean {
        require(id.isNotBlank()) { "falta Album ID" }

        val trackCount = TrackRepository.countByAlbumId(id)
        require(trackCount == 0) { "el album tiene canciones sociadas  $trackCount " }

        return AlbumRepository.delete(id)
    }
}