package com.example.secureintruder.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entity class for storing face embeddings in the database
 */
@Entity(tableName = "face_embeddings")
data class FaceEmbeddingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /**
     * The face embedding data as a float array
     * In a real implementation, this would be stored as a BLOB
     */
    val embedding: ByteArray,
    
    /**
     * Timestamp when the embedding was created
     */
    val createdAt: Date = Date(),
    
    /**
     * Flag to indicate if this is the owner's embedding
     */
    val isOwner: Boolean = false,
    
    /**
     * Optional label for the embedding (e.g., "owner", "trusted_user")
     */
    val label: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FaceEmbeddingEntity

        if (id != other.id) return false
        if (!embedding.contentEquals(other.embedding)) return false
        if (createdAt != other.createdAt) return false
        if (isOwner != other.isOwner) return false
        if (label != other.label) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + embedding.contentHashCode()
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + isOwner.hashCode()
        result = 31 * result + (label?.hashCode() ?: 0)
        return result
    }
}