package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.R
import com.example.data.RendezvousRepository
import com.example.data.WhatsAppCloudClient
import com.example.data.WhatsAppSendResult
import com.example.data.model.MessageDeliveryStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val bookingId = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_BOOKING_ID).orEmpty()
    val businessName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_BUSINESS_NAME).orEmpty()
    val customerName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_CUSTOMER_NAME).orEmpty()
    val customerPhone = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_CUSTOMER_PHONE).orEmpty()
    val serviceName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_SERVICE_NAME).orEmpty()
    val date = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_DATE).orEmpty()
    val time = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_TIME).orEmpty()
    val templateName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_TEMPLATE_NAME).orEmpty()
    val languageCode = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_LANGUAGE_CODE).orEmpty()

    if (bookingId.isBlank() || customerPhone.isBlank()) return

    val pendingResult = goAsync()
    val appContext = context.applicationContext

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val dayText = SlotCalculator.formatDayFull(date)
        val reminderText = "Hello $customerName, a reminder of your appointment at $businessName on $dayText at $time ($serviceName). Reply to confirm or reschedule."
        val sendResult = WhatsAppCloudClient.sendReminder(
          businessName = businessName,
          customerName = customerName,
          customerPhone = customerPhone,
          serviceName = serviceName,
          date = date,
          time = time,
          templateName = templateName,
          languageCode = languageCode,
        )

        val (status, errorText) = when (sendResult) {
          is WhatsAppSendResult.Sent -> MessageDeliveryStatus.SENT to ""
          is WhatsAppSendResult.NotConfigured -> MessageDeliveryStatus.NOT_CONFIGURED to ""
          is WhatsAppSendResult.Failed -> MessageDeliveryStatus.FAILED to sendResult.errorMessage
        }

        if (Firebase.auth.currentUser != null) {
          try {
            val dbId = appContext.getString(R.string.firestore_database_id)
            val repo = RendezvousRepository(FirebaseFirestore.getInstance(dbId))
            repo.updateReminderDelivery(
              bookingId = bookingId,
              status = status,
              scheduledForMillis = 0L,
              errorMessage = errorText,
            )
          } catch (e: Exception) {
            Log.w("ReminderAlarm", "Could not update reminder status in Firestore: ${e.message}")
          }
        }

        when (sendResult) {
          is WhatsAppSendResult.Sent -> AppointmentReminderScheduler.postReminderNotification(
            context = appContext,
            bookingId = bookingId,
            title = "WhatsApp reminder sent",
            body = "Sent to $customerName for $serviceName at $time.",
            customerPhone = customerPhone,
            whatsappPrefillMessage = reminderText,
            includeWhatsAppAction = false,
          )
          is WhatsAppSendResult.NotConfigured -> AppointmentReminderScheduler.postReminderNotification(
            context = appContext,
            bookingId = bookingId,
            title = "Reminder due: $customerName",
            body = "$serviceName at $time ($dayText). Tap to send on WhatsApp.",
            customerPhone = customerPhone,
            whatsappPrefillMessage = reminderText,
            includeWhatsAppAction = true,
          )
          is WhatsAppSendResult.Failed -> AppointmentReminderScheduler.postReminderNotification(
            context = appContext,
            bookingId = bookingId,
            title = "Auto reminder failed: $customerName",
            body = "${sendResult.errorMessage}. Tap to send manually on WhatsApp.",
            customerPhone = customerPhone,
            whatsappPrefillMessage = reminderText,
            includeWhatsAppAction = true,
          )
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
