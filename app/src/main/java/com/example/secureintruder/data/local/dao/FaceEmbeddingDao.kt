package com.example.secureintruder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.secureintruder.data.local.entity.FaceEmbeddingEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO interface for face embedding operations
 */
@Dao
interface FaceEmbeddingDao {
    
    /**
     * Insert a new face embedding
     */
    @Insert
    suspend fun insert(faceEmbedding: FaceEmbeddingEntity): Long
    
    /**
     * Update an existing face embedding
     */
    @Update
    suspend fun update(faceEmbedding: FaceEmbeddingEntity)
    
    /**
     * Delete a face embedding
     */
    @Query("DELETE FROM face_embeddings WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    /**
     * Delete all face embeddings
     */
    @Query("DELETE FROM face_embeddings")
    suspend fun deleteAll()
    
    /**
     * Get all face embeddings
     */
    @Query("SELECT * FROM face_embeddings")
    fun getAllFaceEmbeddings(): Flow<List<FaceEmbeddingEntity>>
    
    /**
     * Get all owner face embeddings
     */
    @Query("SELECT * FROM face_embeddings WHERE isOwner = 1")
    fun getOwnerFaceEmbeddings(): Flow<List<FaceEmbeddingEntity>>
    
    /**
     * Get a specific face embedding by ID
     */
    @Query("SELECT * FROM face_embeddings WHERE id = :id")
    suspend fun getFaceEmbeddingById(id: Long): FaceEmbeddingEntity?
    
    /**
     * Get the latest owner face embedding
     */
    @Query("SELECT * FROM face_embeddings WHERE isOwner = 1 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestOwnerFaceEmbedding(): FaceEmbeddingEntity?
    
    /**
     * Get all face embeddings for a specific label
     */
    @Query("SELECT * FROM face_embeddings WHERE label = :label")
    fun getFaceEmbeddingsByLabel(label: String): Flow<List<FaceEmbeddingEntity>>
    
    /**
     * Count the number of face embeddings
     */
    @Query("SELECT COUNT(*) FROM face_embeddings")
    suspend fun getFaceEmbeddingCount(): Int
    
    /**
     * Count the number of owner face embeddings
     */
    @Query("SELECT COUNT(*) FROM face_embeddings WHERE isOwner = 1")
    suspend fun getOwnerFaceEmbeddingCount(): Int
}