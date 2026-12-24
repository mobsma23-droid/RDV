package com.example.data

import com.example.BuildConfig
import com.example.data.model.Booking
import com.example.data.model.Business
import com.example.util.SlotCalculator
import com.example.util.WhatsappHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

sealed interface WhatsAppSendResult {
  data class Sent(val messageId: String) : WhatsAppSendResult
  data object NotConfigured : WhatsAppSendResult
  data class Failed(val errorMessage: String) : WhatsAppSendResult
}

object WhatsAppCloudClient {
  private const val GRAPH_API_VERSION = "v21.0"
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 15_000

  fun isConfigured(): Boolean {
    val token = BuildConfig.WHATSAPP_CLOUD_API_TOKEN.trim()
    val phoneId = BuildConfig.WHATSAPP_PHONE_NUMBER_ID.trim()
    return token.isNotBlank() &&
      !token.startsWith("MY_") &&
      phoneId.isNotBlank() &&
      !phoneId.startsWith("MY_")
  }

  suspend fun sendConfirmation(
    business: Business,
    booking: Booking,
  ): WhatsAppSendResult {
    val dayText = SlotCalculator.formatDayFull(booking.date)
    val templateName = business.whatsappTemplateConfirm.trim()
    val langCode = business.whatsappLanguageCode.trim().ifBlank { "en_US" }
    val bodyMessage = "Hello ${booking.customerName}, your appointment at ${business.name} is confirmed for $dayText at ${booking.time} (${booking.serviceName} with ${booking.staffName}). Reply here if you need to reschedule."
    val params = listOf(booking.customerName, business.name, booking.serviceName, dayText, booking.time)
    return sendMessage(
      rawPhone = booking.customerPhone,
      templateName = templateName,
      languageCode = langCode,
      templateBodyParams = params,
      fallbackText = bodyMessage,
    )
  }

  suspend fun sendReminder(
    businessName: String,
    customerName: String,
    customerPhone: String,
    serviceName: String,
    date: String,
    time: String,
    templateName: String,
    languageCode: String,
  ): WhatsAppSendResult {
    val dayText = SlotCalculator.formatDayFull(date)
    val cleanLang = languageCode.trim().ifBlank { "en_US" }
    val bodyMessage = "Hello $customerName, a reminder of your appointment at $businessName on $dayText at $time ($serviceName). Reply to confirm or reschedule."
    val params = listOf(customerName, businessName, serviceName, dayText, time)
    return sendMessage(
      rawPhone = customerPhone,
      templateName = templateName.trim(),
      languageCode = cleanLang,
      templateBodyParams = params,
      fallbackText = bodyMessage,
    )
  }

  private suspend fun sendMessage(
    rawPhone: String,
    templateName: String,
    languageCode: String,
    templateBodyParams: List<String>,
    fallbackText: String,
  ): WhatsAppSendResult = withContext(Dispatchers.IO) {
    if (!isConfigured()) return@withContext WhatsAppSendResult.NotConfigured

    val recipient = WhatsappHelper.normalizePhone(rawPhone)
    if (recipient.length < 7) {
      return@withContext WhatsAppSendResult.Failed("Invalid WhatsApp recipient number.")
    }

    val payload = buildPayload(
      recipient = recipient,
      templateName = templateName,
      languageCode = languageCode,
      templateBodyParams = templateBodyParams,
      fallbackText = fallbackText,
    )

    val endpoint = "https://graph.facebook.com/$GRAPH_API_VERSION/${BuildConfig.WHATSAPP_PHONE_NUMBER_ID.trim()}/messages"
    var connection: HttpURLConnection? = null
    try {
      connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = CONNECT_TIMEOUT_MS
        readTimeout = READ_TIMEOUT_MS
        doOutput = true
        setRequestProperty("Authorization", "Bearer ${BuildConfig.WHATSAPP_CLOUD_API_TOKEN.trim()}")
        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
      }
      OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
        writer.write(payload.toString())
        writer.flush()
      }

      val statusCode = connection.responseCode
      val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
      val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

      if (statusCode in 200..299) {
        val messageId = try {
          JSONObject(responseText).optJSONArray("messages")?.optJSONObject(0)?.optString("id").orEmpty()
        } catch (_: Exception) {
          ""
        }
        WhatsAppSendResult.Sent(messageId)
      } else {
        val errMsg = try {
          JSONObject(responseText).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Exception) {
          ""
        }.ifBlank { "WhatsApp API error ($statusCode)" }
        WhatsAppSendResult.Failed(errMsg.take(240))
      }
    } catch (e: Exception) {
      WhatsAppSendResult.Failed((e.localizedMessage ?: "Network error sending WhatsApp message").take(240))
    } finally {
      connection?.disconnect()
    }
  }

  private fun buildPayload(
    recipient: String,
    templateName: String,
    languageCode: String,
    templateBodyParams: List<String>,
    fallbackText: String,
  ): JSONObject {
    return if (templateName.isNotBlank()) {
      val parameters = JSONArray().apply {
        templateBodyParams.forEach { value ->
          put(JSONObject().apply {
            put("type", "text")
            put("text", value.take(200))
          })
        }
      }
      val components = JSONArray().apply {
        put(JSONObject().apply {
          put("type", "body")
          put("parameters", parameters)
        })
      }
      JSONObject().apply {
        put("messaging_product", "whatsapp")
        put("to", recipient)
        put("type", "template")
        put("template", JSONObject().apply {
          put("name", templateName)
          put("language", JSONObject().apply {
            put("code", languageCode)
          })
          put("components", components)
        })
      }
    } else {
      JSONObject().apply {
        put("messaging_product", "whatsapp")
        put("recipient_type", "individual")
        put("to", recipient)
        put("type", "text")
        put("text", JSONObject().apply {
          put("preview_url", false)
          put("body", fallbackText)
        })
      }
    }
  }
}
