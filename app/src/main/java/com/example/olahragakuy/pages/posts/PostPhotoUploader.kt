package com.example.olahragakuy.pages.posts

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.feed
import java.io.FileNotFoundException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

object PostPhotoUploader {
    private var isInitialized = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val uploadSequence = AtomicInteger(0)

    private fun postToMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    private fun initIfNeeded(context: Context): Boolean {
        if (isInitialized) return true
        val cloudName = context.getString(R.string.cloudinary_cloud_name).trim()
        if (cloudName.isEmpty()) return false
        try {
            val config = HashMap<String, Any>()
            config["cloud_name"] = cloudName
            MediaManager.init(context, config)
            isInitialized = true
        } catch (_: Exception) {
            isInitialized = true
        }
        return true
    }

    fun upload(
        context: Context,
        uri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onWaiting: () -> Unit
    ) {
        val appContext = context.applicationContext
        val feedStrings = { AppStringsProvider.get(appContext).feed }
        val terminalDelivered = AtomicBoolean(false)

        fun deliverSuccess(url: String) {
            if (terminalDelivered.compareAndSet(false, true)) {
                postToMain { onSuccess(url) }
            }
        }

        fun deliverError(message: String) {
            if (terminalDelivered.compareAndSet(false, true)) {
                val safeMessage = message.trim().ifEmpty { feedStrings().uploadErrorFailedGeneric }
                postToMain { onError(safeMessage) }
            }
        }

        fun deliverWaiting() {
            if (!terminalDelivered.get()) {
                postToMain { onWaiting() }
            }
        }

        try {
            val initialized = initIfNeeded(appContext)
            val uploadPreset = appContext.getString(R.string.cloudinary_upload_preset).trim()
            if (!initialized || uploadPreset.isEmpty()) {
                deliverError(feedStrings().uploadErrorMissingConfig)
                return
            }
            val uniquePublicId =
                "post_${System.currentTimeMillis()}_${uploadSequence.incrementAndGet()}_${(1000..9999).random()}"

            MediaManager.get().upload(uri)
                .unsigned(uploadPreset)
                .option("public_id", uniquePublicId)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}

                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as? String ?: resultData["url"] as? String
                        if (url != null) {
                            deliverSuccess(url)
                        } else {
                            deliverError(feedStrings().uploadErrorMissingUrl)
                        }
                    }

                    override fun onError(requestId: String, error: ErrorInfo) {
                        val description = error.description?.trim().orEmpty()
                        val strings = feedStrings()
                        val message = when {
                            description.contains("timeout", ignoreCase = true) ||
                                description.contains("network", ignoreCase = true) ||
                                description.contains("unable to resolve host", ignoreCase = true) -> {
                                strings.uploadErrorNetworkTimeout
                            }
                            description.contains("file", ignoreCase = true) &&
                                description.contains("not found", ignoreCase = true) -> {
                                strings.uploadErrorReadFileFailed
                            }
                            else -> strings.uploadErrorFailed(description)
                        }
                        deliverError(message)
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) {
                        deliverWaiting()
                    }
                })
                .dispatch()
        } catch (_: FileNotFoundException) {
            deliverError(feedStrings().uploadErrorReadFileFailed)
        } catch (_: SocketTimeoutException) {
            deliverError(feedStrings().uploadErrorNetworkTimeout)
        } catch (_: UnknownHostException) {
            deliverError(feedStrings().uploadErrorNetworkTimeout)
        } catch (e: Exception) {
            deliverError(feedStrings().uploadErrorException(e.localizedMessage))
        }
    }

    /**
     * Mengunggah hingga [POST_MAX_IMAGES] foto secara berurutan (stabil di jaringan mobile),
     * melaporkan progres dan status menunggu ke Main Thread, serta menghentikan antrean
     * bila salah satu foto gagal diunggah.
     */
    fun uploadMultiple(
        context: Context,
        uris: List<Uri>,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> },
        onWaiting: (current: Int, total: Int) -> Unit = { _, _ -> },
        onSuccess: (List<String>) -> Unit,
        onError: (String) -> Unit,
    ) {
        val appContext = context.applicationContext
        val targets = uris.take(POST_MAX_IMAGES)
        val completed = AtomicBoolean(false)

        fun finishSuccess(urls: List<String>) {
            if (completed.compareAndSet(false, true)) {
                postToMain { onSuccess(urls) }
            }
        }

        fun finishError(rawMessage: String?) {
            if (completed.compareAndSet(false, true)) {
                val fallback = AppStringsProvider.get(appContext).feed.uploadErrorFailedGeneric
                val safeMessage = rawMessage?.trim()?.takeIf { it.isNotEmpty() } ?: fallback
                postToMain { onError(safeMessage) }
            }
        }

        if (targets.isEmpty()) {
            finishSuccess(emptyList())
            return
        }

        val uploadedUrls = MutableList(targets.size) { "" }

        fun uploadNext(index: Int) {
            if (completed.get()) return
            if (index >= targets.size) {
                finishSuccess(uploadedUrls.toList())
                return
            }

            val stepNumber = index + 1
            val total = targets.size
            val stepFinished = AtomicBoolean(false)

            postToMain {
                if (!completed.get()) {
                    onProgress(stepNumber, total)
                }
            }

            upload(
                context = appContext,
                uri = targets[index],
                onSuccess = { url ->
                    if (stepFinished.compareAndSet(false, true) && !completed.get()) {
                        uploadedUrls[index] = url
                        uploadNext(index + 1)
                    }
                },
                onError = { message ->
                    if (stepFinished.compareAndSet(false, true)) {
                        finishError(message)
                    }
                },
                onWaiting = {
                    if (!stepFinished.get() && !completed.get()) {
                        postToMain { onWaiting(stepNumber, total) }
                    }
                },
            )
        }

        uploadNext(0)
    }
}
