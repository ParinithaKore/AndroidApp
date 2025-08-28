package com.example.secureintruder.screenrecording

import android.Manifest
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.util.Log
import com.example.secureintruder.security.AESEncryption
import com.example.secureintruder.utils.PermissionHelper
import java.io.File
import javax.crypto.SecretKey

/**
 * ScreenRecordingManager handles continuous screen recording during intruder sessions
 */
class ScreenRecordingManager(private val context: Context) {
    
    private var mediaRecorder: MediaRecorder? = null
    private var mediaProjection: MediaProjection? = null
    private var isRecording = false
    private var currentRecordingFile: File? = null
    private var recordingStartTime: Long = 0
    private var chunkNumber = 0
    
    companion object {
        private const val TAG = "ScreenRecordingManager"
        private const val MAX_CHUNK_DURATION = 120000L // 2 minutes per chunk
    }
    
    /**
     * Start screen recording
     */
    fun startRecording(
        mediaProjectionManager: MediaProjectionManager,
        resultCode: Int,
        data: Intent,
        outputDirectory: File,
        encryptionKey: SecretKey
    ): Boolean {
        try {
            // Check for required permissions
            if (!PermissionHelper.hasPermission(context, Manifest.permission.RECORD_AUDIO)) {
                Log.w(TAG, "Record audio permission not granted")
                return false
            }
            
            // Stop any existing recording
            stopRecording()
            
            // Create media projection
            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)
            
            // Create new recording file
            currentRecordingFile = createRecordingFile(outputDirectory)
            
            // Set up media recorder
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setOutputFile(currentRecordingFile?.absolutePath)
                setVideoEncodingBitRate(4 * 1024 * 1024) // 4Mbps
                setVideoFrameRate(30)
                setVideoSize(1080, 1920) // Standard resolution
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setMaxDuration(MAX_CHUNK_DURATION.toInt()) // Limit recording duration
                
                // Set listener for max duration reached
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        Log.d(TAG, "Max duration reached, creating new chunk")
                        createNewRecordingChunk(outputDirectory, encryptionKey)
                    }
                }
                
                prepare()
                start()
            }
            
            // Set recording state
            isRecording = true
            recordingStartTime = System.currentTimeMillis()
            chunkNumber = 0
            
            Log.d(TAG, "Screen recording started")
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error starting screen recording", e)
            stopRecording()
            return false
        }
    }
    
    /**
     * Stop screen recording
     */
    fun stopRecording(): File? {
        try {
            if (isRecording) {
                mediaRecorder?.apply {
                    stop()
                    release()
                }
                
                mediaProjection?.stop()
                
                isRecording = false
                val recordedFile = currentRecordingFile
                
                // Reset variables
                mediaRecorder = null
                mediaProjection = null
                currentRecordingFile = null
                recordingStartTime = 0
                chunkNumber = 0
                
                Log.d(TAG, "Screen recording stopped")
                return recordedFile
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping screen recording", e)
        }
        
        return null
    }
    
    /**
     * Create a new recording chunk
     */
    private fun createNewRecordingChunk(outputDirectory: File, encryptionKey: SecretKey) {
        try {
            // Stop current recording
            mediaRecorder?.apply {
                stop()
                release()
            }
            
            // Encrypt the completed chunk
            currentRecordingFile?.let { file ->
                val encryptedFile = File(outputDirectory, "recording_${chunkNumber}_encrypted.mp4")
                if (AESEncryption.encryptFile(file, encryptedFile, encryptionKey)) {
                    Log.d(TAG, "Encrypted recording chunk $chunkNumber")
                    // Delete the unencrypted file
                    file.delete()
                }
            }
            
            // Create new recording file
            currentRecordingFile = createRecordingFile(outputDirectory, ++chunkNumber)
            
            // Set up new media recorder
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setOutputFile(currentRecordingFile?.absolutePath)
                setVideoEncodingBitRate(4 * 1024 * 1024) // 4Mbps
                setVideoFrameRate(30)
                setVideoSize(1080, 1920) // Standard resolution
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setMaxDuration(MAX_CHUNK_DURATION.toInt()) // Limit recording duration
                
                // Set listener for max duration reached
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        Log.d(TAG, "Max duration reached, creating new chunk")
                        createNewRecordingChunk(outputDirectory, encryptionKey)
                    }
                }
                
                prepare()
                start()
            }
            
            Log.d(TAG, "Created new recording chunk $chunkNumber")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating new recording chunk", e)
        }
    }
    
    /**
     * Create a recording file
     */
    private fun createRecordingFile(outputDirectory: File, chunk: Int = 0): File {
        val fileName = "recording_${System.currentTimeMillis()}_$chunk.mp4"
        return File(outputDirectory, fileName)
    }
    
    /**
     * Check if currently recording
     */
    fun isRecording(): Boolean {
        return isRecording
    }
    
    /**
     * Get recording duration
     */
    fun getRecordingDuration(): Long {
        return if (isRecording) {
            System.currentTimeMillis() - recordingStartTime
        } else {
            0
        }
    }
}