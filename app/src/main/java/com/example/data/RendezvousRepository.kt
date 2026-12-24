package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusinessPreset
import com.example.data.model.BusinessPrivateConfig
import com.example.data.model.BusySlot
import com.example.data.model.MessageDeliveryStatus
import com.example.data.model.ServiceItem
import com.example.data.model.StaffMember
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class RendezvousRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun <T> wrapStreamError(flow: Flow<T>, op: OperationType, path: String, uid: String): Flow<T> =
    flow.catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val exceptionToLog = firestoreError ?: (error as? Exception)
      if (exceptionToLog != null && auth.currentUser?.uid == uid) {
        handleFirestoreError(exceptionToLog, op, path)
      }
      throw error
    }

  fun observePublishedBusinesses(): Flow<List<Business>> = flow {
    val uid = requireUserId()
    val path = "businesses"
    emitAll(
      wrapStreamError(
        db.collection(path)
          .whereEqualTo("published", true)
          .snapshots()
          .map { snap ->
            snap.toObjects(Business::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              .sortedBy { it.name.lowercase() }
          },
        OperationType.LIST,
        path,
        uid,
      )
    )
  }

  fun observeMyBusinesses(ownerId: String): Flow<List<Business>> = flow {
    val uid = requireUserId()
    check(uid == ownerId) { "Signed-in user changed; refusing cross-user query." }
    val path = "businesses"
    emitAll(
      wrapStreamError(
        db.collection(path)
          .whereEqualTo("ownerId", ownerId)
          .snapshots()
          .map { snap ->
            snap.toObjects(Business::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          },
        OperationType.LIST,
        path,
        uid,
      )
    )
  }

  fun observeBusySlots(businessId: String): Flow<List<BusySlot>> = flow {
    val uid = requireUserId()
    require(businessId.isNotBlank())
    val path = "businesses/$businessId/busy_slots"
    emitAll(
      wrapStreamError(
        db.collection("businesses").document(businessId).collection("busy_slots")
          .whereEqualTo("active", true)
          .snapshots()
          .map { snap ->
            snap.toObjects(BusySlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          },
        OperationType.LIST,
        path,
        uid,
      )
    )
  }

  fun observeCustomerBookings(customerId: String): Flow<List<Booking>> = flow {
    val uid = requireUserId()
    check(uid == customerId) { "Signed-in user changed; refusing cross-user query." }
    val path = "bookings"
    emitAll(
      wrapStreamError(
        db.collection(path)
          .whereEqualTo("customerId", customerId)
          .snapshots()
          .map { snap ->
            snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              .sortedBy { "${it.date} ${it.time}" }
          },
        OperationType.LIST,
        path,
        uid,
      )
    )
  }

  fun observeOwnerBookings(ownerId: String): Flow<List<Booking>> = flow {
    val uid = requireUserId()
    check(uid == ownerId) { "Signed-in user changed; refusing cross-user query." }
    val path = "bookings"
    emitAll(
      wrapStreamError(
        db.collection(path)
          .whereEqualTo("businessOwnerId", ownerId)
          .snapshots()
          .map { snap ->
            snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              .sortedBy { "${it.date} ${it.time}" }
          },
        OperationType.LIST,
        path,
        uid,
      )
    )
  }

  fun observeOwnerPin(businessId: String, ownerId: String): Flow<String> = flow {
    val uid = requireUserId()
    check(uid == ownerId)
    val path = "businesses/$businessId/private/pin_config"
    emitAll(
      wrapStreamError(
        db.collection("businesses").document(businessId)
          .collection("private").document("pin_config")
          .snapshots()
          .map { snap ->
            if (!snap.exists()) ""
            else snap.toObject(BusinessPrivateConfig::class.java)?.pin ?: ""
          },
        OperationType.GET,
        path,
        uid,
      )
    )
  }

  suspend fun findBusinessByCode(code: String): Result<Business?> {
    val normalized = code.trim().uppercase()
    if (normalized.length < 4 || !normalized.matches(Regex("^[A-Z0-9_\\-]+$"))) {
      return Result.failure(IllegalArgumentException("Enter a valid booking code (letters/numbers, at least 4 characters)."))
    }
    val path = "businesses"
    return try {
      requireUserId()
      val snap = db.collection(path)
        .whereEqualTo("bookingCode", normalized)
        .whereEqualTo("published", true)
        .get()
        .await()
      val found = snap.toObjects(Business::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .firstOrNull()
      Result.success(found)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  suspend fun createBusiness(
    preset: BusinessPreset = BusinessPreset.SALON,
    customName: String = "",
    whatsappNumber: String = "57000000",
  ): Result<Business> {
    var path = "businesses"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("businesses").document()
      path = docRef.path
      val suffix = docRef.id.take(4).uppercase()
      val prefix = preset.key.uppercase().take(4)
      val code = "${prefix}$suffix"
      val bizName = customName.trim().ifBlank { preset.defaultBusinessName }.take(80)
      val cleanPhone = whatsappNumber.trim().take(24)

      val payload = mapOf(
        "ownerId" to uid,
        "bookingCode" to code,
        "name" to bizName,
        "businessType" to preset.key,
        "whatsappNumber" to cleanPhone,
        "openHour" to 9L,
        "closeHour" to 18L,
        "closedSun" to true,
        "published" to true,
        "depositNote" to "",
        "autoConfirmWhatsApp" to true,
        "autoReminderWhatsApp" to true,
        "reminderLeadHours" to 24L,
        "whatsappTemplateConfirm" to "",
        "whatsappTemplateReminder" to "",
        "whatsappLanguageCode" to "en_US",
        "services" to preset.defaultServices.map { serviceToMap(it) },
        "staff" to preset.defaultStaff.map { staffToMap(it) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(
        Business(
          id = docRef.id,
          ownerId = uid,
          bookingCode = code,
          name = bizName,
          businessType = preset.key,
          whatsappNumber = cleanPhone,
          openHour = 9L,
          closeHour = 18L,
          closedSun = true,
          published = true,
          depositNote = "",
          services = preset.defaultServices,
          staff = preset.defaultStaff,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateBusinessSettings(
    businessId: String,
    name: String,
    whatsappNumber: String,
    openHour: Int,
    closeHour: Int,
    closedSun: Boolean,
    depositNote: String,
    bookingCode: String,
    published: Boolean,
    autoConfirmWhatsApp: Boolean = true,
    autoReminderWhatsApp: Boolean = true,
    reminderLeadHours: Long = 24L,
    whatsappTemplateConfirm: String = "",
    whatsappTemplateReminder: String = "",
    whatsappLanguageCode: String = "en_US",
  ): Result<Unit> {
    val path = "businesses/$businessId"
    return try {
      requireUserId()
      val cleanName = name.trim().take(80)
      require(cleanName.isNotEmpty()) { "Business name is required." }
      require(openHour in 0..23 && closeHour in 1..24 && closeHour > openHour) {
        "Opening hour must be earlier than closing hour."
      }
      val cleanCode = bookingCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
      require(cleanCode.length in 4..24) { "Booking code must be 4-24 letters or numbers." }

      db.collection("businesses").document(businessId).update(
        mapOf(
          "name" to cleanName,
          "whatsappNumber" to whatsappNumber.trim().take(24),
          "openHour" to openHour.toLong(),
          "closeHour" to closeHour.toLong(),
          "closedSun" to closedSun,
          "depositNote" to depositNote.trim().take(160),
          "bookingCode" to cleanCode,
          "published" to published,
          "autoConfirmWhatsApp" to autoConfirmWhatsApp,
          "autoReminderWhatsApp" to autoReminderWhatsApp,
          "reminderLeadHours" to reminderLeadHours.coerceIn(1L, 72L),
          "whatsappTemplateConfirm" to whatsappTemplateConfirm.trim().take(64),
          "whatsappTemplateReminder" to whatsappTemplateReminder.trim().take(64),
          "whatsappLanguageCode" to whatsappLanguageCode.trim().ifBlank { "en_US" }.take(16),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveOwnerPin(businessId: String, pin: String): Result<Unit> {
    val path = "businesses/$businessId/private/pin_config"
    return try {
      val uid = requireUserId()
      val cleanPin = pin.trim().take(12)
      val docRef = db.collection("businesses").document(businessId)
        .collection("private").document("pin_config")
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "pin" to cleanPin,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "ownerId" to uid,
            "pin" to cleanPin,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateServices(businessId: String, services: List<ServiceItem>): Result<Unit> {
    val path = "businesses/$businessId"
    return try {
      requireUserId()
      require(services.size <= 50) { "Maximum of 50 services allowed." }
      db.collection("businesses").document(businessId).update(
        mapOf(
          "services" to services.map { serviceToMap(it) },
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateStaff(businessId: String, staff: List<StaffMember>): Result<Unit> {
    val path = "businesses/$businessId"
    return try {
      requireUserId()
      require(staff.isNotEmpty() && staff.size <= 30) { "Keep between 1 and 30 team members." }
      db.collection("businesses").document(businessId).update(
        mapOf(
          "staff" to staff.map { staffToMap(it) },
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun applyPreset(businessId: String, preset: BusinessPreset): Result<Unit> {
    val path = "businesses/$businessId"
    return try {
      requireUserId()
      db.collection("businesses").document(businessId).update(
        mapOf(
          "businessType" to preset.key,
          "services" to preset.defaultServices.map { serviceToMap(it) },
          "staff" to preset.defaultStaff.map { staffToMap(it) },
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun placeBooking(
    business: Business,
    service: ServiceItem,
    staff: StaffMember,
    date: String,
    time: String,
    customerName: String,
    customerPhone: String,
    notes: String,
  ): Result<Booking> {
    var path = "bookings"
    return try {
      val uid = requireUserId()
      val cleanName = customerName.trim().take(80)
      val cleanPhone = customerPhone.trim().take(24)
      require(cleanName.isNotEmpty()) { "Please enter your name." }
      require(cleanPhone.count { it.isDigit() } >= 6) { "Enter a valid WhatsApp number (at least 6 digits)." }

      val bookingRef = db.collection("bookings").document()
      val busySlotRef = db.collection("businesses").document(business.id)
        .collection("busy_slots").document(bookingRef.id)
      path = bookingRef.path

      val cleanNotes = notes.trim().take(240).ifBlank { null }
      val bookingPayload = mapOf(
        "businessId" to business.id,
        "businessName" to business.name.take(80),
        "businessOwnerId" to business.ownerId,
        "customerId" to uid,
        "serviceId" to service.id,
        "serviceName" to service.name.take(80),
        "servicePrice" to service.price,
        "staffId" to staff.id,
        "staffName" to staff.name.take(80),
        "date" to date,
        "time" to time,
        "durationMin" to service.durationMin,
        "customerName" to cleanName,
        "customerPhone" to cleanPhone,
        "status" to BookingStatus.BOOKED.wire,
        "notes" to cleanNotes,
        "confirmationStatus" to if (business.autoConfirmWhatsApp) MessageDeliveryStatus.PENDING.wire else MessageDeliveryStatus.NOT_CONFIGURED.wire,
        "reminderStatus" to if (business.autoReminderWhatsApp) MessageDeliveryStatus.PENDING.wire else MessageDeliveryStatus.CANCELLED.wire,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null } as Map<String, Any>

      val busySlotPayload = mapOf(
        "businessId" to business.id,
        "businessOwnerId" to business.ownerId,
        "customerId" to uid,
        "staffId" to staff.id,
        "date" to date,
        "time" to time,
        "durationMin" to service.durationMin,
        "status" to BookingStatus.BOOKED.wire,
        "active" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

      val batch = db.batch()
      batch.set(bookingRef, bookingPayload)
      batch.set(busySlotRef, busySlotPayload)
      batch.commit().await()

      Result.success(
        Booking(
          id = bookingRef.id,
          businessId = business.id,
          businessName = business.name,
          businessOwnerId = business.ownerId,
          customerId = uid,
          serviceId = service.id,
          serviceName = service.name,
          servicePrice = service.price,
          staffId = staff.id,
          staffName = staff.name,
          date = date,
          time = time,
          durationMin = service.durationMin,
          customerName = cleanName,
          customerPhone = cleanPhone,
          status = BookingStatus.BOOKED.wire,
          notes = cleanNotes ?: "",
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateBookingStatus(booking: Booking, newStatus: BookingStatus): Result<Unit> {
    val path = "bookings/${booking.id}"
    return try {
      requireUserId()
      require(booking.id.isNotBlank() && booking.businessId.isNotBlank())
      val bookingRef = db.collection("bookings").document(booking.id)
      val busySlotRef = db.collection("businesses").document(booking.businessId)
        .collection("busy_slots").document(booking.id)
      val isActive = newStatus != BookingStatus.CANCELLED
      val bookingUpdates = mutableMapOf<String, Any>(
        "status" to newStatus.wire,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (newStatus == BookingStatus.CANCELLED) {
        bookingUpdates["reminderStatus"] = MessageDeliveryStatus.CANCELLED.wire
      }

      val batch = db.batch()
      batch.update(bookingRef, bookingUpdates)
      batch.update(
        busySlotRef,
        mapOf(
          "status" to newStatus.wire,
          "active" to isActive,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateConfirmationDelivery(
    bookingId: String,
    status: MessageDeliveryStatus,
    errorMessage: String = "",
  ): Result<Unit> {
    val path = "bookings/$bookingId"
    return try {
      requireUserId()
      val updates = mutableMapOf<String, Any>(
        "confirmationStatus" to status.wire,
        "lastWhatsAppError" to errorMessage.take(240),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (status == MessageDeliveryStatus.SENT) {
        updates["confirmationSentAt"] = FieldValue.serverTimestamp()
      }
      db.collection("bookings").document(bookingId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateReminderDelivery(
    bookingId: String,
    status: MessageDeliveryStatus,
    scheduledForMillis: Long = 0L,
    errorMessage: String = "",
    includeError: Boolean = true,
  ): Result<Unit> {
    val path = "bookings/$bookingId"
    return try {
      requireUserId()
      val updates = mutableMapOf<String, Any>(
        "reminderStatus" to status.wire,
        "reminderScheduledFor" to scheduledForMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (includeError) {
        updates["lastWhatsAppError"] = errorMessage.take(240)
      }
      if (status == MessageDeliveryStatus.SENT) {
        updates["reminderSentAt"] = FieldValue.serverTimestamp()
      }
      db.collection("bookings").document(bookingId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  fun exportBackupJson(business: Business): String {
    val root = JSONObject()
    val bizObj = JSONObject().apply {
      put("name", business.name)
      put("whatsappNumber", business.whatsappNumber)
      put("openHour", business.openHour)
      put("closeHour", business.closeHour)
      put("closedSun", business.closedSun)
      put("businessType", business.businessType)
      put("depositNote", business.depositNote)
    }
    val servicesArr = JSONArray().apply {
      business.services.forEach { s ->
        put(JSONObject().apply {
          put("id", s.id)
          put("name", s.name)
          put("durationMin", s.durationMin)
          put("price", s.price)
        })
      }
    }
    val staffArr = JSONArray().apply {
      business.staff.forEach { st ->
        put(JSONObject().apply {
          put("id", st.id)
          put("name", st.name)
        })
      }
    }
    root.put("biz", bizObj)
    root.put("services", servicesArr)
    root.put("staff", staffArr)
    return root.toString()
  }

  suspend fun restoreBackupJson(business: Business, jsonText: String): Result<Unit> {
    val path = "businesses/${business.id}"
    return try {
      requireUserId()
      val root = JSONObject(jsonText.trim())
      val bizObj = root.getJSONObject("biz")
      val servicesArr = root.getJSONArray("services")
      val staffArr = root.getJSONArray("staff")

      val parsedServices = buildList {
        for (i in 0 until minOf(servicesArr.length(), 50)) {
          val o = servicesArr.getJSONObject(i)
          val id = o.optString("id").ifBlank { "s_${UUID.randomUUID().toString().take(6)}" }
          val name = o.optString("name").trim().take(80)
          val dur = o.optLong("durationMin", o.optLong("min", 30L)).coerceIn(5L, 720L)
          val price = o.optLong("price", 0L).coerceAtLeast(0L)
          if (name.isNotEmpty()) add(ServiceItem(id, name, dur, price))
        }
      }
      val parsedStaff = buildList {
        for (i in 0 until minOf(staffArr.length(), 30)) {
          val o = staffArr.getJSONObject(i)
          val id = o.optString("id").ifBlank { "p_${UUID.randomUUID().toString().take(6)}" }
          val name = o.optString("name").trim().take(80)
          if (name.isNotEmpty()) add(StaffMember(id, name))
        }
      }.ifEmpty { business.staff }

      val openH = bizObj.optLong("openHour", bizObj.optLong("open", business.openHour)).coerceIn(0L, 23L)
      val closeH = bizObj.optLong("closeHour", bizObj.optLong("close", business.closeHour)).coerceIn(openH + 1, 24L)
      val type = BusinessPreset.fromKey(bizObj.optString("businessType", bizObj.optString("type", business.businessType))).key

      db.collection("businesses").document(business.id).update(
        mapOf(
          "name" to bizObj.optString("name", business.name).trim().take(80).ifEmpty { business.name },
          "whatsappNumber" to bizObj.optString("whatsappNumber", bizObj.optString("phone", business.whatsappNumber)).trim().take(24),
          "openHour" to openH,
          "closeHour" to closeH,
          "closedSun" to bizObj.optBoolean("closedSun", business.closedSun),
          "businessType" to type,
          "depositNote" to bizObj.optString("depositNote", "").trim().take(160),
          "services" to parsedServices.map { serviceToMap(it) },
          "staff" to parsedStaff.map { staffToMap(it) },
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  private fun serviceToMap(item: ServiceItem): Map<String, Any> = mapOf(
    "id" to item.id,
    "name" to item.name,
    "durationMin" to item.durationMin,
    "price" to item.price,
  )

  private fun staffToMap(member: StaffMember): Map<String, Any> = mapOf(
    "id" to member.id,
    "name" to member.name,
  )
}
