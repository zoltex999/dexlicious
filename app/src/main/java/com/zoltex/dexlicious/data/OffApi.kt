package com.zoltex.dexlicious.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OffApi(userAgent: String = USER_AGENT) {
    private val client = OkHttpClient.Builder()
        .callTimeout(6, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", userAgent).build())
        }
        .build()

    suspend fun lookup(barcode: String): OffResult {
        val url = "$BASE_URL/api/v2/product/$barcode.json?fields=$FIELDS"
        return try {
            client.newCall(Request.Builder().url(url).build()).await().use { response ->
                when {
                    response.code == 404 -> OffResult.NotFound
                    response.code == 429 || response.code >= 500 -> OffResult.NoConnection
                    !response.isSuccessful -> OffResult.NotFound
                    else -> {
                        val body = withContext(Dispatchers.IO) { response.body.string() }
                        OffParser.parse(barcode, body, Locale.getDefault().language)
                    }
                }
            }
        } catch (e: IOException) {
            OffResult.NoConnection
        }
    }

    suspend fun downloadImage(url: String): ByteArray? {
        val parsed = url.toHttpUrlOrNull() ?: return null
        if (!parsed.isHttps || !isOffHost(parsed.host)) return null
        return try {
            client.newCall(Request.Builder().url(parsed).build()).await().use { response ->
                if (!response.isSuccessful) null else withContext(Dispatchers.IO) { response.body.bytes() }
            }
        } catch (e: IOException) {
            null
        }
    }

    private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
        enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                continuation.resume(response) { _, value, _ -> value.close() }
            }

            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }
        })
        continuation.invokeOnCancellation { cancel() }
    }

    companion object {
        const val USER_AGENT = "Dexlicious/1.0 (github.com/zoltex999/dexlicious)"
        private const val BASE_URL = "https://world.openfoodfacts.org"
        private const val FIELDS = "code,product_name,product_name_fr,product_name_en,product_name_de,brands,image_front_url,image_url,categories_tags"

        fun isOffHost(host: String): Boolean = host == "openfoodfacts.org" || host.endsWith(".openfoodfacts.org")
    }
}
