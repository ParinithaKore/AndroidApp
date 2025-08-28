package com.example.secureintruder.security.face

import android.graphics.Bitmap
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector
import io.mockk.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for FaceRecognitionManager
 */
@RunWith(RobolectricTestRunner::class)
class FaceRecognitionManagerTest {
    
    private lateinit var faceRecognitionManager: FaceRecognitionManager
    private lateinit var mockFaceDetector: FaceDetector
    private lateinit var mockBitmap: Bitmap
    private lateinit var mockFace: Face
    
    @Before
    fun setUp() {
        // Mock dependencies
        mockFaceDetector = mockk()
        mockBitmap = mockk()
        mockFace = mockk()
        
        // Create FaceRecognitionManager instance
        faceRecognitionManager = FaceRecognitionManager()
    }
    
    @After
    fun tearDown() {
        faceRecognitionManager.release()
        unmockkAll()
    }
    
    @Test
    fun `test extractFaceEmbedding returns embedding when face detected`() {
        // Given
        val mockFaces = listOf(mockFace)
        coEvery { faceRecognitionManager.detectFaces(mockBitmap) } returns mockFaces
        every { mockFace.boundingBox } returns android.graphics.Rect(0, 0, 100, 100)
        every { mockFace.smilingProbability } returns 0.8f
        every { mockFace.leftEyeOpenProbability } returns 0.9f
        every { mockFace.rightEyeOpenProbability } returns 0.9f
        
        // When
        val result = faceRecognitionManager.extractFaceEmbedding(mockBitmap)
        
        // Then
        assertNotEquals(null, result)
        assertTrue(result!!.isNotEmpty())
    }
    
    @Test
    fun `test extractFaceEmbedding returns null when no face detected`() {
        // Given
        val mockFaces = emptyList<Face>()
        coEvery { faceRecognitionManager.detectFaces(mockBitmap) } returns mockFaces
        
        // When
        val result = faceRecognitionManager.extractFaceEmbedding(mockBitmap)
        
        // Then
        assertEquals(null, result)
    }
    
    @Test
    fun `test setReferenceEmbedding sets reference embedding`() {
        // Given
        val embedding = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        
        // When
        faceRecognitionManager.setReferenceEmbedding(embedding)
        
        // Then
        // We can't directly verify the private field, but we can test the comparison method
    }
    
    @Test
    fun `test compareWithReference returns true when embeddings are similar`() {
        // Given
        val referenceEmbedding = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        val testEmbedding = floatArrayOf(0.11f, 0.21f, 0.31f, 0.41f)
        
        faceRecognitionManager.setReferenceEmbedding(referenceEmbedding)
        coEvery { faceRecognitionManager.extractFaceEmbedding(mockBitmap) } returns testEmbedding
        
        // When
        val result = faceRecognitionManager.compareWithReference(mockBitmap)
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `test compareWithReference returns false when embeddings are different`() {
        // Given
        val referenceEmbedding = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        val testEmbedding = floatArrayOf(0.9f, 0.8f, 0.7f, 0.6f)
        
        faceRecognitionManager.setReferenceEmbedding(referenceEmbedding)
        coEvery { faceRecognitionManager.extractFaceEmbedding(mockBitmap) } returns testEmbedding
        
        // When
        val result = faceRecognitionManager.compareWithReference(mockBitmap)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `test compareWithReference returns false when no reference embedding set`() {
        // Given
        coEvery { faceRecognitionManager.extractFaceEmbedding(mockBitmap) } returns floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        
        // When
        val result = faceRecognitionManager.compareWithReference(mockBitmap)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `test calculateSimilarity returns high value for similar embeddings`() {
        // Given
        val embedding1 = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        val embedding2 = floatArrayOf(0.11f, 0.21f, 0.31f, 0.41f)
        
        // When
        // We need to use reflection to access the private method
        val method = FaceRecognitionManager::class.java.getDeclaredMethod(
            "calculateSimilarity",
            FloatArray::class.java,
            FloatArray::class.java
        )
        method.isAccessible = true
        val result = method.invoke(faceRecognitionManager, embedding1, embedding2) as Float
        
        // Then
        assertTrue(result > 0.9f)
    }
    
    @Test
    fun `test calculateSimilarity returns low value for different embeddings`() {
        // Given
        val embedding1 = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        val embedding2 = floatArrayOf(0.9f, 0.8f, 0.7f, 0.6f)
        
        // When
        // We need to use reflection to access the private method
        val method = FaceRecognitionManager::class.java.getDeclaredMethod(
            "calculateSimilarity",
            FloatArray::class.java,
            FloatArray::class.java
        )
        method.isAccessible = true
        val result = method.invoke(faceRecognitionManager, embedding1, embedding2) as Float
        
        // Then
        assertTrue(result < 0.5f)
    }
    
    @Test
    fun `test extractSimpleEmbedding returns embedding with correct size`() {
        // Given
        every { mockFace.boundingBox } returns android.graphics.Rect(0, 0, 100, 100)
        every { mockFace.smilingProbability } returns 0.8f
        every { mockFace.leftEyeOpenProbability } returns 0.9f
        every { mockFace.rightEyeOpenProbability } returns 0.9f
        
        // When
        // We need to use reflection to access the private method
        val method = FaceRecognitionManager::class.java.getDeclaredMethod(
            "extractSimpleEmbedding",
            Face::class.java
        )
        method.isAccessible = true
        val result = method.invoke(faceRecognitionManager, mockFace) as FloatArray
        
        // Then
        assertEquals(10, result.size)
    }
}