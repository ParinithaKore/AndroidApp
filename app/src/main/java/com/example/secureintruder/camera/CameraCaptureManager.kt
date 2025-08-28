package com.example.secureintruder.camera

import android.Manifest
import android.content.Context
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.secureintruder.utils.PermissionHelper
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume

/**
 * CameraCaptureManager handles silent camera capture for intruder photos
 */
class CameraCaptureManager(private val context: Context) {
    
    private var imageCapture: ImageCapture? = null
    private var cameraProvider: ProcessCameraProvider? = null
    
    companion object {
        private const val TAG = "CameraCaptureManager"
    }
    
    /**
     * Initialize the camera
     */
    suspend fun initializeCamera(): Boolean = suspendCancellableCoroutine { continuation ->
        // Check for camera permission
        if (!PermissionHelper.hasPermission(context, Manifest.permission.CAMERA)) {
            Log.w(TAG, "Camera permission not granted")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        
        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                Log.d(TAG, "Camera provider initialized")
                continuation.resume(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing camera provider", e)
                continuation.resume(false)
            }
        }, ContextCompat.getMainExecutor(context))
    }
    
    /**
     * Capture a photo silently
     */
    suspend fun capturePhoto(outputFile: File): Boolean = suspendCancellableCoroutine { continuation ->
        // Check if camera is initialized
        if (cameraProvider == null) {
            Log.w(TAG, "Camera not initialized")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        // Check for camera permission
        if (!PermissionHelper.hasPermission(context, Manifest.permission.CAMERA)) {
            Log.w(TAG, "Camera permission not granted")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        // Create image capture use case
        imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setTargetResolution(Size(1080, 1920)) // Standard resolution
            .setFlashMode(ImageCapture.FLASH_MODE_OFF) // Silent capture, no flash
            .build()
        
        try {
            // Set up camera use cases
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
            
            cameraProvider?.unbindAll()
            cameraProvider?.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                cameraSelector,
                imageCapture
            )
            
            // Take the picture
            imageCapture?.takePicture(
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        Log.d(TAG, "Photo saved to: ${output.savedUri}")
                        continuation.resume(true)
                    }
                    
                    override fun onError(exception: ImageCaptureException) {
                        Log.e(TAG, "Photo capture failed", exception)
                        continuation.resume(false)
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error capturing photo", e)
            continuation.resume(false)
        }
    }
    
    /**
     * Capture a photo silently without preview (headless capture)
     */
    suspend fun capturePhotoHeadless(outputFile: File): Boolean = suspendCancellableCoroutine { continuation ->
        // Check if camera is initialized
        if (cameraProvider == null) {
            Log.w(TAG, "Camera not initialized")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        // Check for camera permission
        if (!PermissionHelper.hasPermission(context, Manifest.permission.CAMERA)) {
            Log.w(TAG, "Camera permission not granted")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        try {
            // Create image capture use case
            val imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setTargetResolution(Size(1080, 1920)) // Standard resolution
                .setFlashMode(ImageCapture.FLASH_MODE_OFF) // Silent capture, no flash
                .build()
            
            // Set up camera use cases
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
            
            cameraProvider?.unbindAll()
            cameraProvider?.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                cameraSelector,
                imageCapture
            )
            
            // Take the picture
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        Log.d(TAG, "Headless photo saved to: ${output.savedUri}")
                        continuation.resume(true)
                    }
                    
                    override fun onError(exception: ImageCaptureException) {
                        Log.e(TAG, "Headless photo capture failed", exception)
                        continuation.resume(false)
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error capturing headless photo", e)
            continuation.resume(false)
        }
    }
    
    /**
     * Release camera resources
     */
    fun releaseCamera() {
        try {
            cameraProvider?.unbindAll()
            imageCapture = null
            cameraProvider = null
            Log.d(TAG, "Camera resources released")
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing camera resources", e)
        }
    }
}