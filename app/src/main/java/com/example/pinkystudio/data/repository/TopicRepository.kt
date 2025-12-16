package com.example.pinkystudio.data.repository

import com.example.pinkystudio.data.model.Topic
import com.example.pinkystudio.data.source.firebase.FirebaseTopicSource

class TopicRepository(private val source: FirebaseTopicSource = FirebaseTopicSource()) {

    suspend fun getAllTopics(): List<Topic> {
        return source.getAllTopics()
    }

    suspend fun getTopicById(id: String): Topic? {
        return source.getTopicById(id)
    }

    suspend fun addTopic(topic: Topic) {
        source.addTopic(topic)
    }

    suspend fun updateTopic(topic: Topic) {
        source.updateTopic(topic)
    }

    suspend fun deleteTopic(id: String) {
        source.deleteTopic(id)
    }
}