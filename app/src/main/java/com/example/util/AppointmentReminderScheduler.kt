package com.example.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.Booking
import com.example.data.model.Business
import java.text.SimpleDateFormat
import java.util.Locale

object AppointmentReminderScheduler {
  const val CHANNEL_ID = "rendezvous_reminders"
  const val EXTRA_BOOKING_ID = "extra_booking_id"
  const val EXTRA_BUSINESS_ID = "extra_business_id"
  const val EXTRA_BUSINESS_NAME = "extra_business_name"
  const val EXTRA_CUSTOMER_NAME = "extra_customer_name"
  const val EXTRA_CUSTOMER_PHONE = "extra_customer_phone"
  const val EXTRA_SERVICE_NAME = "extra_service_name"
  const val EXTRA_DATE = "extra_date"
  const val EXTRA_TIME = "extra_time"
  const val EXTRA_TEMPLATE_NAME = "extra_template_name"
  const val EXTRA_LANGUAGE_CODE = "extra_language_code"

  private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

  fun computeAppointmentMillis(date: String, time: String): Long? {
    return try {
      dateTimeFormat.parse("$date $time")?.time
    } catch (_: Exception) {
      null
    }
  }

  fun computeReminderTriggerMillis(
    date: String,
    time: String,
    leadHours: Long,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long? {
    val apptMillis = computeAppointmentMillis(date, time) ?: return null
    if (apptMillis <= nowMillis) return null
    val leadMillis = leadHours.coerceIn(1L, 72L) * 3_600_000L
    val scheduled = apptMillis - leadMillis
    return if (scheduled > nowMillis + 10_000L) scheduled else null
  }

  fun scheduleReminder(
    context: Context,
    business: Business,
    booking: Booking,
  ): Long? {
    if (!business.autoReminderWhatsApp) {
      cancelReminder(context, booking.id)
      return null
    }
    val triggerAt = computeReminderTriggerMillis(
      date = booking.date,
      time = booking.time,
      leadHours = business.reminderLeadHours,
    ) ?: return null

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
    val pendingIntent = buildPendingIntent(context, business, booking) ?: return null

    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      triggerAt,
      pendingIntent,
    )
    return triggerAt
  }

  fun cancelReminder(context: Context, bookingId: String) {
    if (bookingId.isBlank()) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, ReminderAlarmReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      requestCodeFor(bookingId),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
    ) ?: return
    alarmManager.cancel(pendingIntent)
    pendingIntent.cancel()
  }

  private fun buildPendingIntent(
    context: Context,
    business: Business,
    booking: Booking,
  ): PendingIntent? {
    if (booking.id.isBlank()) return null
    val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
      putExtra(EXTRA_BOOKING_ID, booking.id)
      putExtra(EXTRA_BUSINESS_ID, business.id)
      putExtra(EXTRA_BUSINESS_NAME, business.name)
      putExtra(EXTRA_CUSTOMER_NAME, booking.customerName)
      putExtra(EXTRA_CUSTOMER_PHONE, booking.customerPhone)
      putExtra(EXTRA_SERVICE_NAME, booking.serviceName)
      putExtra(EXTRA_DATE, booking.date)
      putExtra(EXTRA_TIME, booking.time)
      putExtra(EXTRA_TEMPLATE_NAME, business.whatsappTemplateReminder)
      putExtra(EXTRA_LANGUAGE_CODE, business.whatsappLanguageCode)
    }
    return PendingIntent.getBroadcast(
      context,
      requestCodeFor(booking.id),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun requestCodeFor(bookingId: String): Int =
    (bookingId.hashCode() and 0x7FFFFFFF)

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          "Appointment reminders",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "Automated WhatsApp confirmation and reminder delivery updates."
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun postReminderNotification(
    context: Context,
    bookingId: String,
    title: String,
    body: String,
    customerPhone: String,
    whatsappPrefillMessage: String,
    includeWhatsAppAction: Boolean,
  ) {
    ensureNotificationChannel(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_chat)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)

    if (includeWhatsAppAction) {
      val normalized = WhatsappHelper.normalizePhone(customerPhone)
      if (normalized.isNotBlank()) {
        val waUrl = "https://wa.me/$normalized?text=${Uri.encode(whatsappPrefillMessage)}"
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val waPending = PendingIntent.getActivity(
          context,
          requestCodeFor("wa_$bookingId"),
          waIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        builder.addAction(
          R.drawable.ic_chat,
          "Send on WhatsApp",
          waPending,
        )
      }
    }

    try {
      NotificationManagerCompat.from(context).notify(requestCodeFor(bookingId), builder.build())
    } catch (_: SecurityException) {
      // Notification permission revoked by user.
    }
  }
}
