package com.example.pinkystudio.data.source.firebase

import android.util.Log
import com.example.pinkystudio.data.model.Concept
import com.example.pinkystudio.data.model.Comment
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseConceptSource {
    private val db = FirebaseFirestore.getInstance()
    private val conceptRef = db.collection("pinkystudio")

    suspend fun getAllConcepts(): List<Concept> {
        return try {
            conceptRef.get().await().toObjects(Concept::class.java)
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error getting all concepts: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getConceptById(id: String): Concept? {
        return try {
            val doc = conceptRef.document(id).get().await()
            if (doc.exists()) {
                val concept = doc.toObject(Concept::class.java)?.copy(id = doc.id)
                val comments = conceptRef.document(id).collection("comments").get().await()
                    .toObjects(Comment::class.java)
                concept?.copy(comments = comments)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error getting concept $id: ${e.message}", e)
            null
        }
    }

    suspend fun addConcept(concept: Concept) {
        try {
            val doc = conceptRef.document()
            conceptRef.document(doc.id).set(concept.copy(id = doc.id)).await()
            Log.d("FirebaseConceptSource", "Concept ${doc.id} added successfully")
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error adding Concept: ${e.message}", e)
        }
    }

    suspend fun updateConcept(concept: Concept) {
        try {
            conceptRef.document(concept.id).set(concept).await()
            Log.d("FirebaseConceptSource", "Concept ${concept.id} updated successfully")
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error updating Concept: ${e.message}", e)
        }
    }

    suspend fun deleteConcept(id: String) {
        try {
            conceptRef.document(id).delete().await()
            Log.d("FirebaseConceptSource", "Concept $id deleted successfully")
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error deleting Concept: ${e.message}", e)
        }
    }

    suspend fun updateRating(conceptId: String, newRating: Double) {
        try {
            val conceptDocRef = conceptRef.document(conceptId)
            val snapshot = conceptDocRef.get().await()
            if (snapshot.exists()) {
                conceptDocRef.update("rating", newRating).await()
                Log.d("FirebaseConceptSource", "Rating updated for Concept $conceptId")
            } else {
                Log.w("FirebaseConceptSource", "Concept $conceptId does not exist")
            }
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error updating rating: ${e.message}", e)
        }
    }

    suspend fun updateFavorite(conceptId: String, isFavorite: Boolean, numOfFavorites: Int) {
        try {
            val conceptDocRef = conceptRef.document(conceptId)
            val snapshot = conceptDocRef.get().await()
            if (snapshot.exists()) {
                conceptDocRef.update(
                    mapOf(
                        "isFavorite" to isFavorite,
                        "numOfFavorites" to numOfFavorites
                    )
                ).await()
                Log.d("FirebaseConceptSource", "Favorite updated for Concept $conceptId")
            } else {
                Log.w("FirebaseConceptSource", "Concept $conceptId does not exist")
            }
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error updating favorite: ${e.message}", e)
        }
    }

    suspend fun addComment(conceptId: String, comment: Comment) {
        try {
            val commentId = comment.id
            val conceptDocRef = conceptRef.document(conceptId)
            val conceptSnapshot = conceptDocRef.get().await()
            if (conceptSnapshot.exists()) {
                conceptDocRef.collection("comments").document(commentId)
                    .set(comment).await()
                Log.d("FirebaseConceptSource", "Comment $commentId added to Concept $conceptId")
            } else {
                Log.w("FirebaseConceptSource", "Concept $conceptId does not exist")
            }
        } catch (e: Exception) {
            Log.e("FirebaseConceptSource", "Error adding comment: ${e.message}", e)
        }
    }
}