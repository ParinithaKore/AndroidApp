package com.example.secureintruder.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.secureintruder.data.local.dao.FaceEmbeddingDao
import com.example.secureintruder.data.local.dao.IntruderLogDao
import com.example.secureintruder.data.local.entity.FaceEmbeddingEntity
import com.example.secureintruder.data.local.entity.IntruderLogEntity
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [FaceEmbeddingEntity::class, IntruderLogEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun faceEmbeddingDao(): FaceEmbeddingDao
    abstract fun intruderLogDao(): IntruderLogDao
    
    companion object {
        const val DATABASE_NAME = "secure_intruder_db"
        
        fun getPassphrase(): ByteArray {
            // In a real implementation, this should be derived from a secure source
            // For example, using Android Keystore or biometric authentication
            return "secure_intruder_passphrase".toByteArray()
        }
        
        fun getSupportFactory(): SupportFactory {
            return SupportFactory(getPassphrase())
        }
    }
}