package com.example.secureintruder

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import com.example.secureintruder.security.SecurePreferences
import io.mockk.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Unit tests for SecurePreferences
 */
@RunWith(RobolectricTestRunner::class)
class SecurePreferencesTest {
    
    private lateinit var context: Context
    private lateinit var securePreferences: SecurePreferences
    private lateinit var mockSharedPreferences: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor
    
    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        
        // Mock SharedPreferences and Editor
        mockSharedPreferences = mockk()
        mockEditor = mockk()
        
        // Mock EncryptedSharedPreferences.create to return our mock
        mockkStatic(EncryptedSharedPreferences::class)
        every {
            EncryptedSharedPreferences.create(
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns mockSharedPreferences
        
        // Mock editor methods
        every { mockEditor.putString(any(), any()) } returns mockEditor
        every { mockEditor.putBoolean(any(), any()) } returns mockEditor
        every { mockEditor.putInt(any(), any()) } returns mockEditor
        every { mockEditor.putLong(any(), any()) } returns mockEditor
        every { mockEditor.remove(any()) } returns mockEditor
        every { mockEditor.clear() } returns mockEditor
        every { mockEditor.apply() } just runs
        
        // Mock shared preferences methods
        every { mockSharedPreferences.edit() } returns mockEditor
        every { mockSharedPreferences.getString(any(), any()) } returns "test_value"
        every { mockSharedPreferences.getBoolean(any(), any()) } returns true
        every { mockSharedPreferences.getInt(any(), any()) } returns 42
        every { mockSharedPreferences.getLong(any(), any()) } returns 1234567890L
        every { mockSharedPreferences.contains(any()) } returns true
        
        securePreferences = SecurePreferences.getInstance(context)
    }
    
    @After
    fun tearDown() {
        unmockkAll()
    }
    
    @Test
    fun `test putString saves value`() {
        // When
        securePreferences.putString("test_key", "test_value")
        
        // Then
        verify { mockEditor.putString("test_key", "test_value") }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test getString returns value`() {
        // When
        val result = securePreferences.getString("test_key", "default_value")
        
        // Then
        assertEquals("test_value", result)
        verify { mockSharedPreferences.getString("test_key", "default_value") }
    }
    
    @Test
    fun `test putBoolean saves value`() {
        // When
        securePreferences.putBoolean("test_key", true)
        
        // Then
        verify { mockEditor.putBoolean("test_key", true) }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test getBoolean returns value`() {
        // When
        val result = securePreferences.getBoolean("test_key", false)
        
        // Then
        assertTrue(result)
        verify { mockSharedPreferences.getBoolean("test_key", false) }
    }
    
    @Test
    fun `test putInt saves value`() {
        // When
        securePreferences.putInt("test_key", 42)
        
        // Then
        verify { mockEditor.putInt("test_key", 42) }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test getInt returns value`() {
        // When
        val result = securePreferences.getInt("test_key", 0)
        
        // Then
        assertEquals(42, result)
        verify { mockSharedPreferences.getInt("test_key", 0) }
    }
    
    @Test
    fun `test putLong saves value`() {
        // When
        securePreferences.putLong("test_key", 1234567890L)
        
        // Then
        verify { mockEditor.putLong("test_key", 1234567890L) }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test getLong returns value`() {
        // When
        val result = securePreferences.getLong("test_key", 0L)
        
        // Then
        assertEquals(1234567890L, result)
        verify { mockSharedPreferences.getLong("test_key", 0L) }
    }
    
    @Test
    fun `test remove deletes key`() {
        // When
        securePreferences.remove("test_key")
        
        // Then
        verify { mockEditor.remove("test_key") }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test clear removes all`() {
        // When
        securePreferences.clear()
        
        // Then
        verify { mockEditor.clear() }
        verify { mockEditor.apply() }
    }
    
    @Test
    fun `test contains checks key existence`() {
        // When
        val result = securePreferences.contains("test_key")
        
        // Then
        assertTrue(result)
        verify { mockSharedPreferences.contains("test_key") }
    }
    
    @Test
    fun `test getInstance returns singleton`() {
        // When
        val instance1 = SecurePreferences.getInstance(context)
        val instance2 = SecurePreferences.getInstance(context)
        
        // Then
        assertSame(instance1, instance2)
    }
}