package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ServiceItem(
  val id: String = "",
  val name: String = "",
  val durationMin: Long = 30L,
  val price: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
  val id: String = "",
  val name: String = "",
)

@Keep
@IgnoreExtraProperties
data class Business(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val bookingCode: String = "",
  val name: String = "",
  val businessType: String = "salon",
  val whatsappNumber: String = "",
  val openHour: Long = 9L,
  val closeHour: Long = 18L,
  val closedSun: Boolean = true,
  val published: Boolean = true,
  val depositNote: String = "",
  val autoConfirmWhatsApp: Boolean = true,
  val autoReminderWhatsApp: Boolean = true,
  val reminderLeadHours: Long = 24L,
  val whatsappTemplateConfirm: String = "",
  val whatsappTemplateReminder: String = "",
  val whatsappLanguageCode: String = "en_US",
  val services: List<ServiceItem> = emptyList(),
  val staff: List<StaffMember> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BusySlot(
  @DocumentId val id: String = "",
  val businessId: String = "",
  val businessOwnerId: String = "",
  val customerId: String = "",
  val staffId: String = "",
  val date: String = "",
  val time: String = "",
  val durationMin: Long = 30L,
  val status: String = "booked",
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Booking(
  @DocumentId val id: String = "",
  val businessId: String = "",
  val businessName: String = "",
  val businessOwnerId: String = "",
  val customerId: String = "",
  val serviceId: String = "",
  val serviceName: String = "",
  val servicePrice: Long = 0L,
  val staffId: String = "",
  val staffName: String = "",
  val date: String = "",
  val time: String = "",
  val durationMin: Long = 30L,
  val customerName: String = "",
  val customerPhone: String = "",
  val status: String = "booked",
  val notes: String = "",
  val confirmationStatus: String = "",
  val reminderStatus: String = "",
  val reminderScheduledFor: Long = 0L,
  @ServerTimestamp val confirmationSentAt: Timestamp? = null,
  @ServerTimestamp val reminderSentAt: Timestamp? = null,
  val lastWhatsAppError: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BusinessPrivateConfig(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val pin: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class BookingStatus(val wire: String, val label: String) {
  BOOKED("booked", "Booked"),
  DONE("done", "Done"),
  NOSHOW("noshow", "No-show"),
  CANCELLED("cancelled", "Cancelled");

  companion object {
    fun fromWire(raw: String?): BookingStatus =
      entries.firstOrNull { it.wire == raw } ?: BOOKED
  }
}

enum class MessageDeliveryStatus(val wire: String, val label: String) {
  PENDING("pending", "Pending"),
  SCHEDULED("scheduled", "Scheduled"),
  SENT("sent", "Sent"),
  FAILED("failed", "Failed"),
  NOT_CONFIGURED("not_configured", "Setup needed"),
  CANCELLED("cancelled", "Cancelled");

  companion object {
    fun fromWire(raw: String?): MessageDeliveryStatus? =
      entries.firstOrNull { it.wire == raw }
  }
}

enum class BusinessPreset(
  val key: String,
  val displayName: String,
  val staffLabel: String,
  val defaultBusinessName: String,
  val defaultStaff: List<StaffMember>,
  val defaultServices: List<ServiceItem>,
) {
  SALON(
    key = "salon",
    displayName = "Salon or barber",
    staffLabel = "Stylist",
    defaultBusinessName = "Salon Lagoon",
    defaultStaff = listOf(
      StaffMember("p1", "Priya"),
      StaffMember("p2", "Kevin"),
    ),
    defaultServices = listOf(
      ServiceItem("s1", "Women's cut", 45L, 600L),
      ServiceItem("s2", "Men's cut", 30L, 350L),
      ServiceItem("s3", "Blow-dry", 30L, 400L),
      ServiceItem("s4", "Colour", 90L, 1500L),
      ServiceItem("s5", "Manicure", 45L, 500L),
    ),
  ),
  CLINIC(
    key = "clinic",
    displayName = "Dental clinic",
    staffLabel = "Dentist",
    defaultBusinessName = "Lagoon Dental",
    defaultStaff = listOf(
      StaffMember("p1", "Dr Sarah Johnson"),
      StaffMember("p2", "Dr Ramgoolam"),
      StaffMember("p3", "Dr Lee"),
    ),
    defaultServices = listOf(
      ServiceItem("s1", "Teeth Cleaning", 45L, 1200L),
      ServiceItem("s2", "Teeth Whitening", 60L, 2500L),
      ServiceItem("s3", "Dental Implants", 90L, 12000L),
      ServiceItem("s4", "Orthodontics", 60L, 4500L),
      ServiceItem("s5", "Dental Checkup", 30L, 800L),
    ),
  ),
  GUEST(
    key = "guest",
    displayName = "Guesthouse (tours & stays)",
    staffLabel = "Host",
    defaultBusinessName = "Lagoon Guesthouse",
    defaultStaff = listOf(
      StaffMember("p1", "Host"),
      StaffMember("p2", "Driver"),
    ),
    defaultServices = listOf(
      ServiceItem("s1", "Island tour", 180L, 2500L),
      ServiceItem("s2", "Airport pickup", 60L, 1200L),
      ServiceItem("s3", "Beachfront room (day)", 240L, 3500L),
    ),
  ),
  RESTO(
    key = "resto",
    displayName = "Restaurant (tables)",
    staffLabel = "Table",
    defaultBusinessName = "Bistro Lagoon",
    defaultStaff = listOf(
      StaffMember("p1", "Table 1"),
      StaffMember("p2", "Table 2"),
      StaffMember("p3", "Table 3"),
      StaffMember("p4", "Table 4"),
    ),
    defaultServices = listOf(
      ServiceItem("s1", "Table for 2", 90L, 0L),
      ServiceItem("s2", "Table for 4", 120L, 0L),
      ServiceItem("s3", "Group table (6+)", 120L, 0L),
    ),
  );

  companion object {
    fun fromKey(key: String?): BusinessPreset =
      entries.firstOrNull { it.key == key } ?: SALON
  }
}
