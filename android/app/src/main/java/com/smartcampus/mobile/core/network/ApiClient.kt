package com.smartcampus.mobile.core.network

import android.util.Log
import com.google.gson.Gson
import com.smartcampus.mobile.R
import com.google.gson.GsonBuilder
import com.smartcampus.mobile.BuildConfig
import com.smartcampus.mobile.core.network.ApiServices.AuthApi
import com.smartcampus.mobile.core.network.ApiServices.SmartApi
import com.smartcampus.mobile.core.util.AppStrings
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

/** Nombre total de tentatives pour un GET (réveil d'un service Render). */
private const val MAX_ATTEMPTS = 2
private const val RETRY_DELAY_MS = 500L
private val RETRYABLE_CODES = setOf(502, 503, 504)

private fun isTransient(e: IOException): Boolean =
    e is SocketTimeoutException ||
        e is EOFException ||
        e is ConnectException ||
        e.message?.contains("reset", ignoreCase = true) == true

/**
 * Configuration centrale de Retrofit et OkHttp.
 */
class ApiClient(
    cookieJar: SessionCookieJar,
    authInterceptor: AuthInterceptor
) {

    val gson: Gson = GsonBuilder()
        .serializeNulls()
        .create()

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    /**
     * Un serviceRender peut mettre 30 à 60 s à répondre au premier appel :
     * les timeouts OkHttp par défaut (10 s) provoquent alors une IOException
     * et l'écran affiche "Service indisponible". On attend plus longtemps et
     * on retente une fois les GET en cas de réponse transitoire du gateway.
     */
    private val retryInterceptor = Interceptor { chain ->
        val request = chain.request()
        var response: Response? = null
        var failure: IOException? = null
        var attempt = 0

        while (attempt < MAX_ATTEMPTS) {
            attempt++
            try {
                response = chain.proceed(request)
                val code = response?.code
                val gatewayWakingUp = request.method == "GET" &&
                    code != null && code in RETRYABLE_CODES
                if (gatewayWakingUp && attempt < MAX_ATTEMPTS) {
                    Log.w(TAG, "Retry ${request.method} ${request.url} (${response?.code})")
                    response?.close()
                    response = null
                    Thread.sleep(RETRY_DELAY_MS)
                    continue
                }
                break
            } catch (e: IOException) {
                failure = e
                if (request.method != "GET" || !isTransient(e) || attempt >= MAX_ATTEMPTS) {
                    throw e
                }
                Log.w(TAG, "Retry ${request.method} ${request.url} après ${e.javaClass.simpleName}")
                Thread.sleep(RETRY_DELAY_MS)
            }
        }

        response?.let { return@Interceptor it }
        throw failure ?: IOException("Service indisponible")
    }

    private val okHttp = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .callTimeout(3, TimeUnit.MINUTES)
        .addInterceptor(authInterceptor)
        .addInterceptor(retryInterceptor)
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)

    val smartApi: SmartApi = retrofit.create(SmartApi::class.java)

    companion object {
        private const val TAG = "ApiClient"
    }

    fun parseError(body: ResponseBody?): String {
        if (body == null) return AppStrings.get(R.string.error_server)
        return try {
            val raw = body.string().trim()
            if (raw.isBlank()) return AppStrings.get(R.string.error_server)
            if (!raw.startsWith("{")) {
                return if (raw.length < 200) raw else AppStrings.get(R.string.error_server)
            }
            val problem = gson.fromJson(raw, ProblemDetails::class.java)
            val msg = problem?.readable()
            if (msg != null && msg != AppStrings.get(R.string.error_server)) {
                msg
            } else if (raw.length < 200) {
                raw
            } else {
                AppStrings.get(R.string.error_server)
            }
        } catch (_: Exception) {
            AppStrings.get(R.string.error_server)
        }
    }
}
