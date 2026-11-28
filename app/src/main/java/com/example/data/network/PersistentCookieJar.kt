package com.example.data.network

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.security.KeyStore
import java.util.concurrent.CopyOnWriteArrayList
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.pohCookieDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "poh_admin_session_store"
)

@JsonClass(generateAdapter = true)
internal data class StoredCookieDto(
    val name: String,
    val value: String,
    val expiresAt: Long,
    val domain: String,
    val path: String,
    val secure: Boolean,
    val httpOnly: Boolean,
    val hostOnly: Boolean
)

/**
 * Persistent OkHttp CookieJar storing session cookies (including poh_admin_session)
 * encrypted with Android Keystore AES-256-GCM inside Jetpack DataStore.
 */
class PersistentCookieJar(context: Context) : CookieJar {

    private val appContext = context.applicationContext
    private val keyCookies = stringPreferencesKey("encrypted_cookies_v1")
    private val keyAlias = "poh_order_admin_cookie_key_v1"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val listAdapter = moshi.adapter<List<StoredCookieDto>>(
        Types.newParameterizedType(List::class.java, StoredCookieDto::class.java)
    )

    private val cache = CopyOnWriteArrayList<Cookie>()

    init {
        loadFromDisk()
    }

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val now = System.currentTimeMillis()
        cookies.forEach { incoming ->
            cache.removeAll { existing ->
                existing.name == incoming.name &&
                    existing.domain == incoming.domain &&
                    existing.path == incoming.path
            }
            if (incoming.expiresAt > now && incoming.value.isNotEmpty()) {
                cache.add(incoming)
            }
        }
        persistToDisk()
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        var removedExpired = false
        val valid = mutableListOf<Cookie>()
        val iterator = cache.iterator()
        while (iterator.hasNext()) {
            val cookie = iterator.next()
            if (cookie.expiresAt <= now) {
                cache.remove(cookie)
                removedExpired = true
            } else if (cookie.matches(url)) {
                valid.add(cookie)
            }
        }
        if (removedExpired) {
            persistToDisk()
        }
        return valid
    }

    @Synchronized
    fun hasValidSessionCookie(): Boolean {
        val now = System.currentTimeMillis()
        return cache.any { it.name == "poh_admin_session" && it.expiresAt > now && it.value.isNotBlank() }
    }

    @Synchronized
    fun clearCookies() {
        cache.clear()
        runBlocking {
            appContext.pohCookieDataStore.edit { prefs ->
                prefs.remove(keyCookies)
            }
        }
    }

    private fun loadFromDisk() {
        try {
            val encrypted = runBlocking {
                appContext.pohCookieDataStore.data.first()[keyCookies]
            } ?: return
            val json = decrypt(encrypted) ?: return
            val dtos = listAdapter.fromJson(json) ?: return
            val now = System.currentTimeMillis()
            cache.clear()
            dtos.filter { it.expiresAt > now && it.value.isNotEmpty() }.forEach { dto ->
                val builder = Cookie.Builder()
                    .name(dto.name)
                    .value(dto.value)
                    .expiresAt(dto.expiresAt)
                    .path(dto.path)
                if (dto.hostOnly) builder.hostOnlyDomain(dto.domain) else builder.domain(dto.domain)
                if (dto.secure) builder.secure()
                if (dto.httpOnly) builder.httpOnly()
                cache.add(builder.build())
            }
        } catch (_: Exception) {
            cache.clear()
        }
    }

    private fun persistToDisk() {
        try {
            val dtos = cache.map { c ->
                StoredCookieDto(
                    name = c.name,
                    value = c.value,
                    expiresAt = c.expiresAt,
                    domain = c.domain,
                    path = c.path,
                    secure = c.secure,
                    httpOnly = c.httpOnly,
                    hostOnly = c.hostOnly
                )
            }
            val json = listAdapter.toJson(dtos)
            val encrypted = encrypt(json)
            runBlocking {
                appContext.pohCookieDataStore.edit { prefs ->
                    prefs[keyCookies] = encrypted
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + cipherBytes.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherBytes, 0, combined, iv.size, cipherBytes.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        val combined = Base64.decode(encoded, Base64.NO_WRAP)
        if (combined.size <= 12) return null
        val iv = combined.copyOfRange(0, 12)
        val cipherBytes = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, Charsets.UTF_8)
    }
}
