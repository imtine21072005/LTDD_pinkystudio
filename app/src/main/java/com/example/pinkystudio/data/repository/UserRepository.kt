package com.example.pinkystudio.data.repository

import com.example.pinkystudio.data.model.User
import com.example.pinkystudio.data.source.firebase.FirebaseUserSource

class UserRepository(private val source: FirebaseUserSource = FirebaseUserSource()) {

    suspend fun getUserById(id: String): User? {
        return source.getUserById(id)
    }

    suspend fun createUser(user: User) {
        source.createUser(user)
    }

    suspend fun updateUser(user: User) {
        source.updateUser(user)
    }

    suspend fun deleteUser(userId: String) {
        source.deleteUser(userId)
    }

    suspend fun updateUserRole(userId: String, isAdmin: Boolean) {
        source.updateUserRole(userId, isAdmin)
    }

    suspend fun getAllUsers(): List<User> {
        return source.getAllUsers()
    }

    suspend fun getBookingData(userId: String): List<String> {
        return source.getBookingData(userId)
    }

    suspend fun saveBookingData(userId: String, conceptId: String) {
        source.saveBookingData(userId, conceptId)
    }

    suspend fun saveFavoriteConcept(userId: String, conceptId: String) {
        source.saveFavoriteConcept(userId, conceptId)
    }
    suspend fun getFavoriteConceptIds(userId: String): List<String> {
        return source.getFavoriteConceptIds(userId)
    }

    suspend fun addChatToUser(userId: String, chatId: String) {
        source.addChatToUser(userId, chatId)
    }

    suspend fun getChatIds(userId: String): List<String> {
        return source.getChatIds(userId)
    }
}
