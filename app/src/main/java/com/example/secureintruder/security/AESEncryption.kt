package com.example.secureintruder.security

import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * AESEncryption provides AES-GCM encryption and decryption utilities
 * for securing media files and other sensitive data
 */
class AESEncryption {
    
    companion object {
        private const val TAG = "AESEncryption"
        private const val ALGORITHM = "AES"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_LENGTH = 256
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 16
        private const val BUFFER_SIZE = 1024
        
        /**
         * Generate a random AES key
         */
        fun generateKey(): SecretKey {
            val keyGenerator = KeyGenerator.getInstance(ALGORITHM)
            keyGenerator.init(KEY_LENGTH)
            return keyGenerator.generateKey()
        }
        
        /**
         * Encrypt a file using AES-GCM
         */
        fun encryptFile(inputFile: File, outputFile: File, key: SecretKey): Boolean {
            return try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                
                // Generate random IV
                val iv = ByteArray(GCM_IV_LENGTH)
                SecureRandom().nextBytes(iv)
                
                val spec = GCMParameterSpec(GCM_TAG_LENGTH * 8, iv)
                cipher.init(Cipher.ENCRYPT_MODE, key, spec)
                
                // Write IV to output file first
                val outputStream = FileOutputStream(outputFile)
                outputStream.write(iv)
                
                // Encrypt file
                val inputStream = FileInputStream(inputFile)
                val buffer = ByteArray(BUFFER_SIZE)
                var bytesRead: Int
                
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    val output = cipher.update(buffer, 0, bytesRead)
                    if (output != null) {
                        outputStream.write(output)
                    }
                }
                
                val finalOutput = cipher.doFinal()
                outputStream.write(finalOutput)
                
                inputStream.close()
                outputStream.close()
                
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error encrypting file", e)
                false
            }
        }
        
        /**
         * Decrypt a file using AES-GCM
         */
        fun decryptFile(inputFile: File, outputFile: File, key: SecretKey): Boolean {
            return try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                
                // Read IV from input file
                val inputStream = FileInputStream(inputFile)
                val iv = ByteArray(GCM_IV_LENGTH)
                inputStream.read(iv)
                
                val spec = GCMParameterSpec(GCM_TAG_LENGTH * 8, iv)
                cipher.init(Cipher.DECRYPT_MODE, key, spec)
                
                // Decrypt file
                val outputStream = FileOutputStream(outputFile)
                val buffer = ByteArray(BUFFER_SIZE)
                var bytesRead: Int
                
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    val output = cipher.update(buffer, 0, bytesRead)
                    if (output != null) {
                        outputStream.write(output)
                    }
                }
                
                val finalOutput = cipher.doFinal()
                outputStream.write(finalOutput)
                
                inputStream.close()
                outputStream.close()
                
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error decrypting file", e)
                false
            }
        }
        
        /**
         * Encrypt a byte array using AES-GCM
         */
        fun encryptBytes(data: ByteArray, key: SecretKey): ByteArray? {
            return try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                
                // Generate random IV
                val iv = ByteArray(GCM_IV_LENGTH)
                SecureRandom().nextBytes(iv)
                
                val spec = GCMParameterSpec(GCM_TAG_LENGTH * 8, iv)
                cipher.init(Cipher.ENCRYPT_MODE, key, spec)
                
                val encryptedData = cipher.doFinal(data)
                
                // Prepend IV to encrypted data
                val result = ByteArray(iv.size + encryptedData.size)
                System.arraycopy(iv, 0, result, 0, iv.size)
                System.arraycopy(encryptedData, 0, result, iv.size, encryptedData.size)
                
                result
            } catch (e: Exception) {
                Log.e(TAG, "Error encrypting bytes", e)
                null
            }
        }
        
        /**
         * Decrypt a byte array using AES-GCM
         */
        fun decryptBytes(encryptedData: ByteArray, key: SecretKey): ByteArray? {
            return try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                
                // Extract IV from encrypted data
                val iv = ByteArray(GCM_IV_LENGTH)
                System.arraycopy(encryptedData, 0, iv, 0, iv.size)
                
                val spec = GCMParameterSpec(GCM_TAG_LENGTH * 8, iv)
                cipher.init(Cipher.DECRYPT_MODE, key, spec)
                
                // Extract actual encrypted data
                val data = ByteArray(encryptedData.size - iv.size)
                System.arraycopy(encryptedData, iv.size, data, 0, data.size)
                
                cipher.doFinal(data)
            } catch (e: Exception) {
                Log.e(TAG, "Error decrypting bytes", e)
                null
            }
        }
        
        /**
         * Convert SecretKey to byte array
         */
        fun keyToBytes(key: SecretKey): ByteArray {
            return key.encoded
        }
        
        /**
         * Convert byte array to SecretKey
         */
        fun bytesToKey(keyBytes: ByteArray): SecretKey {
            return SecretKeySpec(keyBytes, ALGORITHM)
        }
    }
}