package com.example.secureintruder.data.local.database

import androidx.room.TypeConverter
import java.util.Date

/**
 * Type converters for Room database
 */
class Converters {
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    @TypeConverter
    fun fromByteArray(value: ByteArray?): String? {
        return value?.joinToString(",")
    }
    
    @TypeConverter
    fun toByteArray(value: String?): ByteArray? {
        return value?.split(",")?.map { it.toByte() }?.toByteArray()
    }
}