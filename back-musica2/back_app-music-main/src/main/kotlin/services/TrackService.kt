package com.example.services

import com.example.models.Track
import com.example.repositories.AlbumRepository
import com.example.repositories.TrackRepository

object TrackService {

    fun createTrack(trackData: Track): Track {

        require(trackData.duration > 0) { "Duracion debe ser maoyr a 0" }
        require(trackData.albumId.isNotBlank()) { "falta Album ID" }

        val albumExists = AlbumRepository.exists(trackData.albumId)
        require(albumExists) { "Album con ID ${trackData.albumId} no existe" }

        return TrackRepository.save(trackData)
    }

    fun getAllTracks() = TrackRepository.getAll()

    fun getTrackById(id: String) = TrackRepository.getById(id)

    fun updateTrack(id: String, trackData: Track): Boolean {
        require(id.isNotBlank()) { "falta Track ID" }

        require(trackData.duration > 0) { "Duracion debe ser maoyr a 0" }
        require(trackData.albumId.isNotBlank()) { "falta Album ID" }

        val trackExists = TrackRepository.exists(id)
        require(trackExists) { "Track con ID $id no existe" }

        val albumExists = AlbumRepository.exists(trackData.albumId)
        require(albumExists) { "Album con ID ${trackData.albumId} no existe" }

        return TrackRepository.update(id, trackData)
    }

    fun deleteTrack(id: String): Boolean {
        require(id.isNotBlank()) { "falta Track ID " }
        return TrackRepository.delete(id)
    }

}