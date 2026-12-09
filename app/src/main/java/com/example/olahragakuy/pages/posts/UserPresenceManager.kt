package com.example.olahragakuy.pages.posts

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.chat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG_USER_PRESENCE = "UserPresenceManager"
private const val USERS_COLLECTION_FOR_PRESENCE = "users"

/** Interval detak kehadiran (*heartbeat*) saat aplikasi aktif di foreground. */
const val PRESENCE_HEARTBEAT_INTERVAL_MS: Long = 45_000L

/** Batas usia maksimum `lastActiveAt` sebelum pengguna otomatis dianggap Offline (anti-nyangkut). */
const val PRESENCE_ONLINE_TTL_MS: Long = 90_000L

/** Batas waktu tunggu penandaan Offline saat logout agar tidak menahan alur keluar saat offline. */
const val PRESENCE_LOGOUT_TIMEOUT_MS: Long = 600L

/**
 * Menentukan apakah pengguna berstatus Online secara efektif berdasarkan flag `isOnline`
 * dan timestamp `lastActiveAt` dengan batas kedaluwarsa [ttlMillis].
 *
 * Aman terhadap sedikit perbedaan jam perangkat (*clock skew* negatif tetap dianggap Online
 * selama [isOnlineFlag] bernilai `true` dan [lastActiveAtMillis] > 0).
 */
fun isUserPresenceOnline(
    isOnlineFlag: Boolean,
    lastActiveAtMillis: Long,
    nowMillis: Long,
    ttlMillis: Long = PRESENCE_ONLINE_TTL_MS,
): Boolean {
    if (!isOnlineFlag || lastActiveAtMillis <= 0L) return false
    val safeTtl = ttlMillis.coerceAtLeast(0L)
    val ageMillis = nowMillis - lastActiveAtMillis
    return ageMillis <= safeTtl
}

/**
 * Memformat label kehadiran pada Header DM.
 * Sengaja hanya menampilkan `"Online"` atau `"Offline"` tanpa informasi jam *last seen*
 * demi menjaga privasi pengguna.
 */
fun formatDirectChatPresenceLabel(
    isOnline: Boolean,
    language: AppLanguage = AppLanguage.ID,
): String {
    val chatStrings = AppStringsProvider.get(language).chat
    return if (isOnline) chatStrings.presenceOnline else chatStrings.presenceOffline
}

/**
 * Pengelola status kehadiran Online/Offline pengguna berbasis siklus hidup Activity
 * (`onStart`/`onStop`) dan detak *heartbeat* berkala di Main Thread.
 *
 * Selaras ketat dengan `validPresenceUpdate()` di `firestore.rules`: hanya memperbarui
 * field `isOnline` (Boolean) dan `lastActiveAt` (`FieldValue.serverTimestamp()`) via `.update(...)`.
 */
object UserPresenceManager {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var isForeground: Boolean = false

    private val heartbeatRunnable = object : Runnable {
        override fun run() {
            if (!isForeground) return
            val uid = currentAuthUid()
            if (uid.isNotEmpty()) {
                writePresence(uid = uid, isOnline = true)
            }
            mainHandler.postDelayed(this, PRESENCE_HEARTBEAT_INTERVAL_MS)
        }
    }

    /** Dipanggil dari `MainActivity.onStart()` saat aplikasi masuk ke foreground. */
    fun onAppForegrounded() {
        runOnMainThread {
            isForeground = true
            mainHandler.removeCallbacks(heartbeatRunnable)
            val uid = currentAuthUid()
            if (uid.isNotEmpty()) {
                writePresence(uid = uid, isOnline = true)
            }
            mainHandler.postDelayed(heartbeatRunnable, PRESENCE_HEARTBEAT_INTERVAL_MS)
        }
    }

    /** Dipanggil dari `MainActivity.onStop()` saat aplikasi masuk ke background. */
    fun onAppBackgrounded() {
        runOnMainThread {
            isForeground = false
            mainHandler.removeCallbacks(heartbeatRunnable)
            val uid = currentAuthUid()
            if (uid.isNotEmpty()) {
                writePresence(uid = uid, isOnline = false)
            }
        }
    }

    /**
     * Menghentikan heartbeat dan menandai akun [uid] sebagai Offline sebelum `FirebaseAuth.signOut()`.
     * Dijamin memanggil [onComplete] tepat satu kali di Main Thread baik saat berhasil, gagal,
     * maupun perangkat offline (timeout guard [PRESENCE_LOGOUT_TIMEOUT_MS]).
     */
    fun markOfflineForLogout(
        uid: String?,
        onComplete: () -> Unit,
    ) {
        val completed = AtomicBoolean(false)
        val finishOnce: () -> Unit = {
            if (completed.compareAndSet(false, true)) {
                runOnMainThread(onComplete)
            }
        }

        runOnMainThread {
            isForeground = false
            mainHandler.removeCallbacks(heartbeatRunnable)

            val cleanUid = uid?.trim().orEmpty().ifEmpty { currentAuthUid() }
            if (cleanUid.isEmpty()) {
                finishOnce()
                return@runOnMainThread
            }

            val timeoutRunnable = Runnable { finishOnce() }
            mainHandler.postDelayed(timeoutRunnable, PRESENCE_LOGOUT_TIMEOUT_MS)

            try {
                FirebaseFirestore.getInstance()
                    .collection(USERS_COLLECTION_FOR_PRESENCE)
                    .document(cleanUid)
                    .update(
                        mapOf(
                            "isOnline" to false,
                            "lastActiveAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    .addOnCompleteListener { task ->
                        if (!task.isSuccessful) {
                            Log.w(
                                TAG_USER_PRESENCE,
                                "Gagal menandai offline saat logout uid=$cleanUid: ${task.exception?.message}",
                            )
                        }
                        mainHandler.removeCallbacks(timeoutRunnable)
                        finishOnce()
                    }
            } catch (error: Exception) {
                Log.w(
                    TAG_USER_PRESENCE,
                    "Exception saat menandai offline saat logout uid=$cleanUid: ${error.message}",
                )
                mainHandler.removeCallbacks(timeoutRunnable)
                finishOnce()
            }
        }
    }

    private fun writePresence(uid: String, isOnline: Boolean) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        try {
            FirebaseFirestore.getInstance()
                .collection(USERS_COLLECTION_FOR_PRESENCE)
                .document(cleanUid)
                .update(
                    mapOf(
                        "isOnline" to isOnline,
                        "lastActiveAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .addOnFailureListener { error ->
                    Log.w(
                        TAG_USER_PRESENCE,
                        "Gagal memperbarui presence uid=$cleanUid isOnline=$isOnline: ${error.message}",
                    )
                }
        } catch (error: Exception) {
            Log.w(
                TAG_USER_PRESENCE,
                "Exception saat memperbarui presence uid=$cleanUid isOnline=$isOnline: ${error.message}",
            )
        }
    }

    private fun currentAuthUid(): String {
        return runCatching {
            FirebaseAuth.getInstance().currentUser?.uid?.trim().orEmpty()
        }.getOrDefault("")
    }

    private fun runOnMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }
}
