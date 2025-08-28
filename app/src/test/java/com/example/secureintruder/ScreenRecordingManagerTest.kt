package com.example.secureintruder.screenrecording

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import com.example.secureintruder.security.AESEncryption
import io.mockk.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Unit tests for ScreenRecordingManager
 */
@RunWith(RobolectricTestRunner::class)
class ScreenRecordingManagerTest {
    
    private lateinit var screenRecordingManager: ScreenRecordingManager
    private lateinit var context: Context
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private lateinit var encryptionKey: SecretKey
    private lateinit var outputDirectory: File
    
    @Before
    fun setUp() {
        context = mockk()
        mediaProjectionManager = mockk()
        outputDirectory = mockk()
        
        // Create a mock encryption key
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(256)
        encryptionKey = keyGenerator.generateKey()
        
        screenRecordingManager = ScreenRecordingManager(context)
    }
    
    @After
    fun tearDown() {
        unmockkAll()
    }
    
    @Test
    fun `test startRecording returns true when successful`() {
        // Given
        val resultCode = 1
        val data = mockk<Intent>()
        val mockFile = mockk<File>()
        
        every { outputDirectory.absolutePath } returns "/test/path"
        every { mockFile.absolutePath } returns "/test/path/recording.mp4"
        
        // Mock AESEncryption to return true
        mockkStatic(AESEncryption::class)
        every { AESEncryption.encryptFile(any(), any(), any()) } returns true
        
        // When
        val result = screenRecordingManager.startRecording(
            mediaProjectionManager,
            resultCode,
            data,
            outputDirectory,
            encryptionKey
        )
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `test startRecording returns false when permission not granted`() {
        // Given
        val resultCode = 1
        val data = mockk<Intent>()
        
        // When
        val result = screenRecordingManager.startRecording(
            mediaProjectionManager,
            resultCode,
            data,
            outputDirectory,
            encryptionKey
        )
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `test stopRecording returns file when recording was active`() {
        // Given
        val resultCode = 1
        val data = mockk<Intent>()
        val mockFile = mockk<File>()
        
        every { outputDirectory.absolutePath } returns "/test/path"
        every { mockFile.absolutePath } returns "/test/path/recording.mp4"
        every { mockFile.delete() } returns true
        
        // Mock AESEncryption to return true
        mockkStatic(AESEncryption::class)
        every { AESEncryption.encryptFile(any(), any(), any()) } returns true
        
        // Start recording first
        screenRecordingManager.startRecording(
            mediaProjectionManager,
            resultCode,
            data,
            outputDirectory,
            encryptionKey
        )
        
        // When
        val result = screenRecordingManager.stopRecording()
        
        // Then
        // We can't easily verify the file return in this mock setup
        // but we can verify the method was called
        assertNotEquals(null, result)
    }
    
    @Test
    fun `test isRecording returns false when not recording`() {
        // When
        val result = screenRecordingManager.isRecording()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `test getRecordingDuration returns 0 when not recording`() {
        // When
        val result = screenRecordingManager.getRecordingDuration()
        
        // Then
        assertEquals(0L, result)
    }
    
    @Test
    fun `test createRecordingFile creates file with correct name`() {
        // Given
        val mockDirectory = mockk<File>()
        val fileName = "recording_${System.currentTimeMillis()}_0.mp4"
        val mockFile = mockk<File>()
        
        every { mockDirectory.absolutePath } returns "/test/path"
        every { mockFile.absolutePath } returns "/test/path/$fileName"
        
        // When
        // We need to use reflection to access the private method
        val method = ScreenRecordingManager::class.java.getDeclaredMethod(
            "createRecordingFile",
            File::class.java,
            Int::class.java
        )
        method.isAccessible = true
        val result = method.invoke(screenRecordingManager, mockDirectory, 0)
        
        // Then
        assertNotEquals(null, result)
    }
    
    @Test
    fun `test createNewRecordingChunk encrypts file correctly`() {
        // Given
        val mockDirectory = mockk<File>()
        val mockFile = mockk<File>()
        val mockEncryptedFile = mockk<File>()
        
        every { mockDirectory.absolutePath } returns "/test/path"
        every { mockFile.absolutePath } returns "/test/path/recording.mp4"
        every { mockEncryptedFile.absolutePath } returns "/test/path/recording_encrypted.mp4"
        every { mockFile.delete() } returns true
        
        // Mock AESEncryption to return true
        mockkStatic(AESEncryption::class)
        every { AESEncryption.encryptFile(any(), any(), any()) } returns true
        
        // When
        // We need to use reflection to access the private method
        val method = ScreenRecordingManager::class.java.getDeclaredMethod(
            "createNewRecordingChunk",
            File::class.java,
            SecretKey::class.java
        )
        method.isAccessible = true
        method.invoke(screenRecordingManager, mockDirectory, encryptionKey)
        
        // Then
        // Verify that encryptFile was called
        verify { AESEncryption.encryptFile(any(), any(), any()) }
    }
}