package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.Booking
import com.example.data.model.Business

object WhatsappHelper {

  fun normalizePhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length == 8) "230$digits" else digits
  }

  fun buildCustomerConfirmationMessage(business: Business, booking: Booking): String {
    val dayText = SlotCalculator.formatDayFull(booking.date)
    return "Hello ${business.name}, I booked ${booking.serviceName} on $dayText at ${booking.time} under the name ${booking.customerName}."
  }

  fun buildOwnerReminderMessage(business: Business, booking: Booking): String {
    val dayText = SlotCalculator.formatDayFull(booking.date)
    return "Hello ${booking.customerName}, a reminder of your appointment at ${business.name} on $dayText at ${booking.time} (${booking.serviceName}). Reply to confirm or reschedule."
  }

  fun openWhatsApp(context: Context, rawPhone: String, message: String): Boolean {
    val normalized = normalizePhone(rawPhone)
    if (normalized.isBlank()) return false
    val url = "https://wa.me/$normalized?text=${Uri.encode(message)}"
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun openSmsReminder(context: Context, rawPhone: String, message: String): Boolean {
    val digits = rawPhone.filter { it.isDigit() || it == '+' }
    if (digits.isBlank()) return false
    return try {
      val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$digits")).apply {
        putExtra("sms_body", message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun shareBookingLink(context: Context, business: Business) {
    val deepLink = "rendezvous://book?code=${business.bookingCode}"
    val text = "Book your next appointment at ${business.name} on Rendez-vous!\nBooking Code: ${business.bookingCode}\nLink: $deepLink"
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Book at ${business.name}")
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share booking link"))
  }
}
