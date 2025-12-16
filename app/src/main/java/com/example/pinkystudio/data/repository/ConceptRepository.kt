package com.example.pinkystudio.data.repository

import com.example.pinkystudio.data.model.Concept
import com.example.pinkystudio.data.model.Comment
import com.example.pinkystudio.data.source.firebase.FirebaseConceptSource

class ConceptRepository(private val source: FirebaseConceptSource = FirebaseConceptSource()) {

    suspend fun getAllConcepts(): List<Concept> {
        return source.getAllConcepts()
    }

    suspend fun getConceptById(id: String): Concept? {
        return source.getConceptById(id)
    }

    suspend fun addConcept(concept: Concept) {
        source.addConcept(concept)
    }

    suspend fun updateConcept(concept: Concept) {
        source.updateConcept(concept)
    }

    suspend fun deleteConcept(id: String) {
        source.deleteConcept(id)
    }

    suspend fun addComment(conceptId: String, comment: Comment) {
        source.addComment(conceptId, comment)
    }

    suspend fun updateRating(conceptId: String, newRating: Double) {
        source.updateRating(conceptId, newRating)
    }

    suspend fun updateFavorite(conceptId: String, isFavorite: Boolean, numOfFavorites: Int) {
        source.updateFavorite(conceptId, isFavorite, numOfFavorites)
    }
}