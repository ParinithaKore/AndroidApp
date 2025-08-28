package com.example.secureintruder.data.repository

import com.example.secureintruder.data.local.dao.FaceEmbeddingDao
import com.example.secureintruder.data.local.entity.FaceEmbeddingEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for face embedding operations
 * This class abstracts the data layer and provides a clean API for the domain layer
 */
class FaceEmbeddingRepository private constructor(
    private val faceEmbeddingDao: FaceEmbeddingDao
) {
    
    /**
     * Insert a new face embedding
     */
    suspend fun insertFaceEmbedding(faceEmbedding: FaceEmbeddingEntity): Long {
        return faceEmbeddingDao.insert(faceEmbedding)
    }
    
    /**
     * Update an existing face embedding
     */
    suspend fun updateFaceEmbedding(faceEmbedding: FaceEmbeddingEntity) {
        faceEmbeddingDao.update(faceEmbedding)
    }
    
    /**
     * Delete a face embedding
     */
    suspend fun deleteFaceEmbedding(id: Long) {
        faceEmbeddingDao.deleteById(id)
    }
    
    /**
     * Delete all face embeddings
     */
    suspend fun deleteAllFaceEmbeddings() {
        faceEmbeddingDao.deleteAll()
    }
    
    /**
     * Get all face embeddings as a Flow
     */
    fun getAllFaceEmbeddings(): Flow<List<FaceEmbeddingEntity>> {
        return faceEmbeddingDao.getAllFaceEmbeddings()
    }
    
    /**
     * Get all owner face embeddings as a Flow
     */
    fun getOwnerFaceEmbeddings(): Flow<List<FaceEmbeddingEntity>> {
        return faceEmbeddingDao.getOwnerFaceEmbeddings()
    }
    
    /**
     * Get a specific face embedding by ID
     */
    suspend fun getFaceEmbeddingById(id: Long): FaceEmbeddingEntity? {
        return faceEmbeddingDao.getFaceEmbeddingById(id)
    }
    
    /**
     * Get the latest owner face embedding
     */
    suspend fun getLatestOwnerFaceEmbedding(): FaceEmbeddingEntity? {
        return faceEmbeddingDao.getLatestOwnerFaceEmbedding()
    }
    
    /**
     * Get all face embeddings for a specific label as a Flow
     */
    fun getFaceEmbeddingsByLabel(label: String): Flow<List<FaceEmbeddingEntity>> {
        return faceEmbeddingDao.getFaceEmbeddingsByLabel(label)
    }
    
    /**
     * Count the number of face embeddings
     */
    suspend fun getFaceEmbeddingCount(): Int {
        return faceEmbeddingDao.getFaceEmbeddingCount()
    }
    
    /**
     * Count the number of owner face embeddings
     */
    suspend fun getOwnerFaceEmbeddingCount(): Int {
        return faceEmbeddingDao.getOwnerFaceEmbeddingCount()
    }
    
    companion object {
        @Volatile
        private var INSTANCE: FaceEmbeddingRepository? = null
        
        fun getInstance(faceEmbeddingDao: FaceEmbeddingDao): FaceEmbeddingRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FaceEmbeddingRepository(faceEmbeddingDao).also { INSTANCE = it }
            }
        }
    }
}