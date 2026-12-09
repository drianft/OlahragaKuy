package com.example.olahragakuy.pages.posts

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.feed
import java.io.FileNotFoundException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object PostPhotoUploader {
    private var isInitialized = false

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
        try {
            val initialized = initIfNeeded(appContext)
            val uploadPreset = appContext.getString(R.string.cloudinary_upload_preset).trim()
            if (!initialized || uploadPreset.isEmpty()) {
                onError(feedStrings().uploadErrorMissingConfig)
                return
            }
            val uniquePublicId = "post_${System.currentTimeMillis()}_${(1000..9999).random()}"

            MediaManager.get().upload(uri)
                .unsigned(uploadPreset)
                .option("public_id", uniquePublicId)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}

                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as? String ?: resultData["url"] as? String
                        if (url != null) {
                            onSuccess(url)
                        } else {
                            onError(feedStrings().uploadErrorMissingUrl)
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
                        onError(message)
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) {
                        onWaiting()
                    }
                })
                .dispatch()
        } catch (_: FileNotFoundException) {
            onError(feedStrings().uploadErrorReadFileFailed)
        } catch (_: SocketTimeoutException) {
            onError(feedStrings().uploadErrorNetworkTimeout)
        } catch (_: UnknownHostException) {
            onError(feedStrings().uploadErrorNetworkTimeout)
        } catch (e: Exception) {
            onError(feedStrings().uploadErrorException(e.localizedMessage))
        }
    }
}
