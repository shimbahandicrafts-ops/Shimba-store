package com.example.data.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.UpiAppOption
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CreatePaymentOrderRequest(
    val orderNumber: String,
    val amountPaise: Long,
    val currency: String = "INR",
    val idempotencyKey: String,
    val upiApp: String
)

@JsonClass(generateAdapter = true)
data class CreatePaymentOrderResponse(
    val gatewayOrderId: String,
    val upiIntentUri: String? = null,
    val status: String
)

@JsonClass(generateAdapter = true)
data class VerifyPaymentRequest(
    val gatewayOrderId: String,
    val upiTxnRef: String,
    val orderNumber: String
)

@JsonClass(generateAdapter = true)
data class VerifyPaymentResponse(
    val verified: Boolean,
    val status: String,
    val receiptNumber: String? = null,
    val message: String? = null
)

interface MerchantPaymentApi {
    @POST("api/payments/create-order")
    suspend fun createOrder(@Body request: CreatePaymentOrderRequest): CreatePaymentOrderResponse

    @POST("api/payments/verify")
    suspend fun verifyPayment(@Body request: VerifyPaymentRequest): VerifyPaymentResponse
}

object UpiPaymentHelper {

    fun buildUpiDeepLink(
        merchantVpa: String,
        merchantName: String,
        orderNumber: String,
        amountInr: Double,
        gatewayOrderId: String
    ): Uri {
        val formattedAmount = String.format(java.util.Locale.US, "%.2f", amountInr)
        return Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", merchantVpa.trim())
            .appendQueryParameter("pn", merchantName.trim())
            .appendQueryParameter("tr", gatewayOrderId)
            .appendQueryParameter("tn", "Shimba Order $orderNumber")
            .appendQueryParameter("am", formattedAmount)
            .appendQueryParameter("cu", "INR")
            .build()
    }

    fun launchUpiApp(
        context: Context,
        upiUri: Uri,
        upiApp: UpiAppOption
    ): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, upiUri).apply {
            if (!upiApp.packageName.isNullOrBlank()) {
                setPackage(upiApp.packageName)
            }
        }
        return try {
            val pm = context.packageManager
            if (intent.resolveActivity(pm) != null) {
                context.startActivity(intent)
                true
            } else {
                // Fallback to any installed UPI handler chooser
                val genericIntent = Intent(Intent.ACTION_VIEW, upiUri)
                if (genericIntent.resolveActivity(pm) != null) {
                    context.startActivity(Intent.createChooser(genericIntent, "Pay via UPI"))
                    true
                } else {
                    false
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    fun createRetrofitClient(baseUrl: String): MerchantPaymentApi? {
        val cleanUrl = baseUrl.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            return null
        }
        val normalized = if (cleanUrl.endsWith("/")) cleanUrl else "$cleanUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        return try {
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(MerchantPaymentApi::class.java)
        } catch (_: Exception) {
            null
        }
    }
}
