package com.example.secureintruder.email

import android.util.Log
import com.example.secureintruder.security.SecurePreferences
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart
import javax.mail.util.ByteArrayDataSource
import kotlin.coroutines.resume

/**
 * EmailSender handles sending evidence via email
 */
class EmailSender {
    
    companion object {
        private const val TAG = "EmailSender"
        private const val SMTP_HOST = "smtp.gmail.com"
        private const val SMTP_PORT = "587"
    }
    
    /**
     * Send evidence email with photo and GPS location
     */
    suspend fun sendEvidenceEmail(
        securePreferences: SecurePreferences,
        photoFile: File?,
        location: String?,
        timestamp: String
    ): Boolean = suspendCancellableCoroutine { continuation ->
        try {
            // Get email configuration from secure preferences
            val senderEmail = securePreferences.getString("owner_email", null)
            val senderPassword = securePreferences.getString("email_password", null)
            val recipientEmail = securePreferences.getString("recipient_email", senderEmail)
            
            if (senderEmail == null || senderPassword == null) {
                Log.w(TAG, "Email configuration not found")
                continuation.resume(false)
                return@suspendCancellableCoroutine
            }
            
            // Set up email properties
            val properties = Properties().apply {
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.ssl.protocols", "TLSv1.2")
                put("mail.smtp.ssl.trust", SMTP_HOST)
            }
            
            // Create session with authentication
            val session = Session.getInstance(properties, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(senderEmail, senderPassword)
                }
            })
            
            // Create message
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderEmail))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                subject = "Intruder Detected - $timestamp"
                
                // Create multipart message
                val multipart = MimeMultipart()
                
                // Add text body
                val textBody = MimeBodyPart()
                val locationText = location ?: "Location not available"
                textBody.setText("An intruder was detected on your device at $timestamp.\n\nLocation: $locationText")
                multipart.addBodyPart(textBody)
                
                // Add photo attachment if available
                photoFile?.let { file ->
                    if (file.exists()) {
                        val photoBody = MimeBodyPart()
                        photoBody.attachFile(file)
                        photoBody.fileName = "intruder_photo.jpg"
                        multipart.addBodyPart(photoBody)
                    }
                }
                
                setContent(multipart)
            }
            
            // Send email
            Transport.send(message)
            Log.d(TAG, "Evidence email sent successfully")
            continuation.resume(true)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending evidence email", e)
            continuation.resume(false)
        }
    }
    
    /**
     * Send video evidence email
     */
    suspend fun sendVideoEvidenceEmail(
        securePreferences: SecurePreferences,
        videoFiles: List<File>,
        location: String?,
        timestamp: String
    ): Boolean = suspendCancellableCoroutine { continuation ->
        try {
            // Get email configuration from secure preferences
            val senderEmail = securePreferences.getString("owner_email", null)
            val senderPassword = securePreferences.getString("email_password", null)
            val recipientEmail = securePreferences.getString("recipient_email", senderEmail)
            
            if (senderEmail == null || senderPassword == null) {
                Log.w(TAG, "Email configuration not found")
                continuation.resume(false)
                return@suspendCancellableCoroutine
            }
            
            // Set up email properties
            val properties = Properties().apply {
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.ssl.protocols", "TLSv1.2")
                put("mail.smtp.ssl.trust", SMTP_HOST)
            }
            
            // Create session with authentication
            val session = Session.getInstance(properties, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(senderEmail, senderPassword)
                }
            })
            
            // Create message
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderEmail))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                subject = "Intruder Video Evidence - $timestamp"
                
                // Create multipart message
                val multipart = MimeMultipart()
                
                // Add text body
                val textBody = MimeBodyPart()
                val locationText = location ?: "Location not available"
                textBody.setText("Video evidence of intruder detected on your device at $timestamp.\n\nLocation: $locationText")
                multipart.addBodyPart(textBody)
                
                // Add video attachments
                videoFiles.forEach { file ->
                    if (file.exists()) {
                        val videoBody = MimeBodyPart()
                        videoBody.attachFile(file)
                        videoBody.fileName = file.name
                        multipart.addBodyPart(videoBody)
                    }
                }
                
                setContent(multipart)
            }
            
            // Send email
            Transport.send(message)
            Log.d(TAG, "Video evidence email sent successfully")
            continuation.resume(true)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending video evidence email", e)
            continuation.resume(false)
        }
    }
    
    /**
     * Test email configuration
     */
    suspend fun testEmailConfiguration(
        securePreferences: SecurePreferences
    ): Boolean = suspendCancellableCoroutine { continuation ->
        try {
            // Get email configuration from secure preferences
            val senderEmail = securePreferences.getString("owner_email", null)
            val senderPassword = securePreferences.getString("email_password", null)
            
            if (senderEmail == null || senderPassword == null) {
                Log.w(TAG, "Email configuration not found")
                continuation.resume(false)
                return@suspendCancellableCoroutine
            }
            
            // Set up email properties
            val properties = Properties().apply {
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.ssl.protocols", "TLSv1.2")
                put("mail.smtp.ssl.trust", SMTP_HOST)
            }
            
            // Create session with authentication
            val session = Session.getInstance(properties, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(senderEmail, senderPassword)
                }
            })
            
            // Test connection
            val transport = session.transport
            transport.connect()
            transport.close()
            
            Log.d(TAG, "Email configuration test successful")
            continuation.resume(true)
        } catch (e: Exception) {
            Log.e(TAG, "Email configuration test failed", e)
            continuation.resume(false)
        }
    }
}