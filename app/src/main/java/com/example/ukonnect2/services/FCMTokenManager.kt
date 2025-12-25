package com.example.ukonnect2.services

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ukonnect2.network.FcmTokenRequest
import com.example.ukonnect2.network.RetrofitClient
import com.example.ukonnect2.network.SessionManager
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fcm_token")

class FCMTokenManager(private val context: Context) {

    companion object {
        private const val TAG = "FCMTokenManager"
    }

    private val api = RetrofitClient.instance
    private val TOKEN_KEY = stringPreferencesKey("fcm_token")
    private val ioScope = CoroutineScope(Dispatchers.IO)

    /** Simpan token ke DataStore */
    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
        Log.d(TAG, "[OK] Token disimpan ke DataStore")
    }

    /** Ambil token dari DataStore */
    suspend fun getToken(): String? {
        return context.dataStore.data
            .map { it[TOKEN_KEY] }
            .first()
    }

    /** Kirim token ke server */
    suspend fun sendTokenToServer(token: String) {
        Log.d(TAG, "[SEND] Mengirim token ke server...")
        try {
            // Ambil userId dari SessionManager (jika sudah login)
            val userId = try {
                SessionManager.getUserId()
            } catch (e: Exception) {
                null
            }
            Log.d(TAG, "[INFO] userId dari SessionManager: $userId")
            
            val request = FcmTokenRequest(token, userId)
            val response = api.updateFCMToken(request)
            Log.d(TAG, "[OK] Server response: ${response.message}")
            saveToken(token)
        } catch (e: Exception) {
            Log.e(TAG, "[ERROR] Gagal kirim token ke server: ${e.message}", e)
        }
    }

    /** Initialize FCM token - dipanggil dari MainActivity */
    fun initializeFCMToken() {
        Log.d(TAG, "[START] Memulai inisialisasi FCM Token...")
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    Log.d(TAG, "[OK] Token berhasil didapat!")
                    Log.d(TAG, "════════════════════════════════════════")
                    Log.d(TAG, "FCM TOKEN: $token")
                    Log.d(TAG, "════════════════════════════════════════")
                    
                    // Kirim token ke server
                    ioScope.launch {
                        sendTokenToServer(token)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "[ERROR] Gagal mendapatkan token: ${e.message}", e)
                }
                .addOnCanceledListener {
                    Log.w(TAG, "[WARN] Request token dibatalkan")
                }
        } catch (e: Exception) {
            Log.e(TAG, "[ERROR] Exception saat init FCM: ${e.message}", e)
        }
    }
}
