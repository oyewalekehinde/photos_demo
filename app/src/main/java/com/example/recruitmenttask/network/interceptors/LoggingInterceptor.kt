package com.example.recruitmenttask.network.interceptors

import android.util.Log
import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

class LoggingInterceptor : Interceptor {
    companion object {
        const val TAG = "HTTP"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        Log.v(TAG, "Request --> ${request.url}")
        try {
            val response = chain.proceed(request)
            Log.v(TAG, "Response <== ${request.url}")
            return response
        } catch (e: IOException) {
            Log.e(TAG, "Failure <== ${request.url}")
            throw e
        }
    }
}
