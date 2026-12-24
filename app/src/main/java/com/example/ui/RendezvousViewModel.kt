package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RendezvousRepository
import com.example.data.WhatsAppCloudClient
import com.example.data.WhatsAppSendResult
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusinessPreset
import com.example.data.model.BusySlot
import com.example.data.model.MessageDeliveryStatus
import com.example.data.model.ServiceItem
import com.example.data.model.StaffMember
import com.example.util.AppointmentReminderScheduler
import com.example.util.SlotCalculator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab { BOOK, OWNER }

enum class OwnerSubTab(val label: String) {
  BOOKINGS("Bookings"),
  SERVICES("Services"),
  TEAM("Team"),
  SETTINGS("Settings"),
}

data class BookingFormState(
  val selectedServiceId: String? = null,
  val selectedStaffId: String = "any",
  val selectedDate: String = SlotCalculator.todayYmd(),
  val selectedTime: String? = null,
  val customerName: String = "",
  val customerPhone: String = "",
  val customerNotes: String = "",
  val lookupPhone: String = "",
  val isSubmitting: Boolean = false,
  val completedBooking: Booking? = null,
)

data class OwnerPanelState(
  val subTab: OwnerSubTab = OwnerSubTab.BOOKINGS,
  val pinUnlocked: Boolean = false,
  val pinError: Boolean = false,
  val backupText: String = "",
  val isBusy: Boolean = false,
  val showCreateBusiness: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class RendezvousViewModel(
  private val repository: RendezvousRepository,
  val currentUserId: String,
  currentUserDisplayName: String,
  private val appContext: Context? = null,
) : ViewModel() {

  val isWhatsAppCloudConfigured: Boolean = WhatsAppCloudClient.isConfigured()

  private val scheduledBookingKeys = mutableSetOf<String>()

  private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val publishedBusinesses: StateFlow<UiState<List<Business>>> =
    repository.observePublishedBusinesses().toUiState("businesses")

  val myBusinesses: StateFlow<UiState<List<Business>>> =
    repository.observeMyBusinesses(currentUserId).toUiState("my businesses")

  val customerBookings: StateFlow<UiState<List<Booking>>> =
    repository.observeCustomerBookings(currentUserId).toUiState("your bookings")

  val ownerBookings: StateFlow<UiState<List<Booking>>> =
    repository.observeOwnerBookings(currentUserId).toUiState("owner bookings")

  private val _activeTab = MutableStateFlow(MainTab.BOOK)
  val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

  private val _selectedBusinessId = MutableStateFlow<String?>(null)
  private val _selectedOwnerBusinessId = MutableStateFlow<String?>(null)

  val activeBookBusiness: StateFlow<Business?> = combine(
    publishedBusinesses,
    myBusinesses,
    _selectedBusinessId,
  ) { pubState, myState, selectedId ->
    val published = (pubState as? UiState.Success)?.data.orEmpty()
    val mine = (myState as? UiState.Success)?.data.orEmpty()
    val all = (mine + published).distinctBy { it.id }
    when {
      selectedId != null -> all.firstOrNull { it.id == selectedId } ?: all.firstOrNull()
      mine.isNotEmpty() -> mine.first()
      else -> published.firstOrNull()
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

  val activeOwnerBusiness: StateFlow<Business?> = combine(
    myBusinesses,
    _selectedOwnerBusinessId,
  ) { state, selectedOwnerId ->
    val mine = (state as? UiState.Success)?.data.orEmpty()
    when {
      selectedOwnerId != null -> mine.firstOrNull { it.id == selectedOwnerId } ?: mine.firstOrNull()
      else -> mine.firstOrNull()
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

  val busySlots: StateFlow<List<BusySlot>> = activeBookBusiness
    .flatMapLatest { biz ->
      if (biz == null) flowOf(emptyList())
      else repository.observeBusySlots(biz.id).catch { emit(emptyList()) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val ownerPin: StateFlow<String> = activeOwnerBusiness
    .flatMapLatest { biz ->
      if (biz == null || biz.ownerId != currentUserId) flowOf("")
      else repository.observeOwnerPin(biz.id, currentUserId).catch { emit("") }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), "")

  private val _bookingForm = MutableStateFlow(
    BookingFormState(customerName = currentUserDisplayName.trim())
  )
  val bookingForm: StateFlow<BookingFormState> = _bookingForm.asStateFlow()

  private val _ownerPanel = MutableStateFlow(OwnerPanelState())
  val ownerPanel: StateFlow<OwnerPanelState> = _ownerPanel.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  fun showMessage(msg: String) {
    _snackbarMessage.value = msg
  }

  fun switchMainTab(tab: MainTab) {
    _activeTab.value = tab
  }

  fun selectBookBusiness(business: Business) {
    _selectedBusinessId.value = business.id
    _bookingForm.update {
      it.copy(
        selectedServiceId = null,
        selectedStaffId = "any",
        selectedDate = SlotCalculator.todayYmd(),
        selectedTime = null,
        completedBooking = null,
      )
    }
  }

  fun openBusinessByCode(code: String, switchToBook: Boolean = true) {
    viewModelScope.launch {
      val result = repository.findBusinessByCode(code)
      result.onSuccess { biz ->
        if (biz == null) {
          _snackbarMessage.value = "No business found with code ${code.trim().uppercase()}"
        } else {
          selectBookBusiness(biz)
          if (switchToBook) _activeTab.value = MainTab.BOOK
          _snackbarMessage.value = "Opened ${biz.name}"
        }
      }.onFailure { err ->
        _snackbarMessage.value = err.localizedMessage ?: "Could not look up booking code"
      }
    }
  }

  fun selectService(serviceId: String) {
    _bookingForm.update { it.copy(selectedServiceId = serviceId, selectedTime = null) }
  }

  fun selectStaff(staffId: String) {
    _bookingForm.update { it.copy(selectedStaffId = staffId, selectedTime = null) }
  }

  fun selectDate(date: String) {
    _bookingForm.update { it.copy(selectedDate = date, selectedTime = null) }
  }

  fun selectTime(time: String) {
    _bookingForm.update { it.copy(selectedTime = time) }
  }

  fun updateCustomerName(value: String) {
    _bookingForm.update { it.copy(customerName = value) }
  }

  fun updateCustomerPhone(value: String) {
    _bookingForm.update { it.copy(customerPhone = value) }
  }

  fun updateCustomerNotes(value: String) {
    _bookingForm.update { it.copy(customerNotes = value) }
  }

  fun updateLookupPhone(value: String) {
    _bookingForm.update { it.copy(lookupPhone = value) }
  }

  fun resetForAnotherBooking() {
    _bookingForm.update {
      it.copy(
        selectedServiceId = null,
        selectedStaffId = "any",
        selectedDate = SlotCalculator.todayYmd(),
        selectedTime = null,
        customerNotes = "",
        completedBooking = null,
      )
    }
  }

  fun submitBooking() {
    val biz = activeBookBusiness.value ?: return
    val form = _bookingForm.value
    val service = biz.services.firstOrNull { it.id == form.selectedServiceId } ?: return
    val time = form.selectedTime ?: return

    val assignedStaff = SlotCalculator.findFreeStaff(
      business = biz,
      preferredStaffId = form.selectedStaffId,
      date = form.selectedDate,
      startMin = SlotCalculator.toMinutes(time),
      durationMin = service.durationMin.toInt(),
      busySlots = busySlots.value,
    )
    if (assignedStaff == null) {
      _bookingForm.update { it.copy(selectedTime = null) }
      _snackbarMessage.value = "That slot was just booked. Please pick another time."
      return
    }

    viewModelScope.launch {
      _bookingForm.update { it.copy(isSubmitting = true) }
      val result = repository.placeBooking(
        business = biz,
        service = service,
        staff = assignedStaff,
        date = form.selectedDate,
        time = time,
        customerName = form.customerName,
        customerPhone = form.customerPhone,
        notes = form.customerNotes,
      )
      result.onSuccess { booking ->
        var updatedBooking = booking
        if (biz.autoConfirmWhatsApp) {
          val sendRes = WhatsAppCloudClient.sendConfirmation(biz, booking)
          val (confirmStatus, errMsg) = when (sendRes) {
            is WhatsAppSendResult.Sent -> MessageDeliveryStatus.SENT to ""
            is WhatsAppSendResult.NotConfigured -> MessageDeliveryStatus.NOT_CONFIGURED to ""
            is WhatsAppSendResult.Failed -> MessageDeliveryStatus.FAILED to sendRes.errorMessage
          }
          repository.updateConfirmationDelivery(booking.id, confirmStatus, errMsg)
          updatedBooking = updatedBooking.copy(
            confirmationStatus = confirmStatus.wire,
            lastWhatsAppError = errMsg,
          )
          when (sendRes) {
            is WhatsAppSendResult.Sent -> _snackbarMessage.value = "Automated WhatsApp confirmation sent"
            is WhatsAppSendResult.Failed -> _snackbarMessage.value = "Booking saved. Auto-confirmation failed: ${sendRes.errorMessage}"
            is WhatsAppSendResult.NotConfigured -> Unit
          }
        }
        if (biz.autoReminderWhatsApp && appContext != null) {
          val triggerAt = AppointmentReminderScheduler.scheduleReminder(appContext, biz, updatedBooking)
          if (triggerAt != null) {
            repository.updateReminderDelivery(
              bookingId = updatedBooking.id,
              status = MessageDeliveryStatus.SCHEDULED,
              scheduledForMillis = triggerAt,
              includeError = false,
            )
            updatedBooking = updatedBooking.copy(
              reminderStatus = MessageDeliveryStatus.SCHEDULED.wire,
              reminderScheduledFor = triggerAt,
            )
          }
        }
        _bookingForm.update {
          it.copy(
            isSubmitting = false,
            completedBooking = updatedBooking,
            lookupPhone = updatedBooking.customerPhone,
          )
        }
      }.onFailure { err ->
        _bookingForm.update { it.copy(isSubmitting = false) }
        _snackbarMessage.value = err.localizedMessage ?: "Failed to save booking"
      }
    }
  }

  fun updateBookingStatus(booking: Booking, status: BookingStatus) {
    viewModelScope.launch {
      repository.updateBookingStatus(booking, status)
        .onSuccess {
          val ctx = appContext
          val biz = activeOwnerBusiness.value ?: activeBookBusiness.value
          if (ctx != null) {
            if (status == BookingStatus.BOOKED && biz != null && biz.id == booking.businessId && biz.autoReminderWhatsApp) {
              val triggerAt = AppointmentReminderScheduler.scheduleReminder(ctx, biz, booking)
              if (triggerAt != null) {
                repository.updateReminderDelivery(
                  bookingId = booking.id,
                  status = MessageDeliveryStatus.SCHEDULED,
                  scheduledForMillis = triggerAt,
                  includeError = false,
                )
              }
            } else if (status != BookingStatus.BOOKED) {
              AppointmentReminderScheduler.cancelReminder(ctx, booking.id)
              if (booking.businessOwnerId == currentUserId && status != BookingStatus.CANCELLED) {
                repository.updateReminderDelivery(
                  bookingId = booking.id,
                  status = MessageDeliveryStatus.CANCELLED,
                  scheduledForMillis = 0L,
                  includeError = false,
                )
              }
            }
          }
          val msg = if (status == BookingStatus.CANCELLED) "Booking cancelled" else "Marked as ${status.label}"
          _snackbarMessage.value = msg
        }
        .onFailure { err ->
          _snackbarMessage.value = err.localizedMessage ?: "Could not update booking"
        }
    }
  }

  fun sendConfirmationNow(business: Business, booking: Booking) {
    viewModelScope.launch {
      val sendRes = WhatsAppCloudClient.sendConfirmation(business, booking)
      when (sendRes) {
        is WhatsAppSendResult.Sent -> {
          repository.updateConfirmationDelivery(booking.id, MessageDeliveryStatus.SENT, "")
          _snackbarMessage.value = "WhatsApp confirmation sent to ${booking.customerName}"
        }
        is WhatsAppSendResult.NotConfigured -> {
          repository.updateConfirmationDelivery(booking.id, MessageDeliveryStatus.NOT_CONFIGURED, "")
          _snackbarMessage.value = "Add WhatsApp Cloud API secrets in AI Studio Secrets to auto-send."
        }
        is WhatsAppSendResult.Failed -> {
          repository.updateConfirmationDelivery(booking.id, MessageDeliveryStatus.FAILED, sendRes.errorMessage)
          _snackbarMessage.value = "Confirmation failed: ${sendRes.errorMessage}"
        }
      }
    }
  }

  fun sendReminderNow(business: Business, booking: Booking) {
    viewModelScope.launch {
      val sendRes = WhatsAppCloudClient.sendReminder(
        businessName = business.name,
        customerName = booking.customerName,
        customerPhone = booking.customerPhone,
        serviceName = booking.serviceName,
        date = booking.date,
        time = booking.time,
        templateName = business.whatsappTemplateReminder,
        languageCode = business.whatsappLanguageCode,
      )
      when (sendRes) {
        is WhatsAppSendResult.Sent -> {
          appContext?.let { AppointmentReminderScheduler.cancelReminder(it, booking.id) }
          repository.updateReminderDelivery(booking.id, MessageDeliveryStatus.SENT, 0L, "")
          _snackbarMessage.value = "WhatsApp reminder sent to ${booking.customerName}"
        }
        is WhatsAppSendResult.NotConfigured -> {
          repository.updateReminderDelivery(booking.id, MessageDeliveryStatus.NOT_CONFIGURED, 0L, "")
          _snackbarMessage.value = "Add WhatsApp Cloud API secrets in AI Studio Secrets to auto-send."
        }
        is WhatsAppSendResult.Failed -> {
          repository.updateReminderDelivery(booking.id, MessageDeliveryStatus.FAILED, 0L, sendRes.errorMessage)
          _snackbarMessage.value = "Reminder failed: ${sendRes.errorMessage}"
        }
      }
    }
  }

  fun syncUpcomingReminders(business: Business, bookings: List<Booking>) {
    val ctx = appContext ?: return
    val activeBooked = bookings.filter {
      it.businessId == business.id && BookingStatus.fromWire(it.status) == BookingStatus.BOOKED
    }
    if (!business.autoReminderWhatsApp) {
      activeBooked.forEach { AppointmentReminderScheduler.cancelReminder(ctx, it.id) }
      return
    }
    activeBooked.forEach { bk ->
      val currentRemStatus = MessageDeliveryStatus.fromWire(bk.reminderStatus)
      if (currentRemStatus == MessageDeliveryStatus.SENT) return@forEach
      val key = "${bk.id}:${bk.date}:${bk.time}:${business.reminderLeadHours}:${business.autoReminderWhatsApp}"
      if (scheduledBookingKeys.contains(key)) return@forEach
      val triggerAt = AppointmentReminderScheduler.scheduleReminder(ctx, business, bk)
      if (triggerAt != null) {
        scheduledBookingKeys.add(key)
        if (currentRemStatus != MessageDeliveryStatus.SCHEDULED || bk.reminderScheduledFor != triggerAt) {
          viewModelScope.launch {
            repository.updateReminderDelivery(
              bookingId = bk.id,
              status = MessageDeliveryStatus.SCHEDULED,
              scheduledForMillis = triggerAt,
              includeError = false,
            )
          }
        }
      }
    }
  }

  fun selectOwnerBusiness(businessId: String) {
    if (_selectedOwnerBusinessId.value != businessId) {
      _selectedOwnerBusinessId.value = businessId
      _ownerPanel.update { it.copy(pinUnlocked = false, pinError = false, backupText = "") }
    }
  }

  fun setShowCreateBusiness(show: Boolean) {
    _ownerPanel.update { it.copy(showCreateBusiness = show) }
  }

  fun createBusiness(preset: BusinessPreset, name: String, whatsapp: String) {
    viewModelScope.launch {
      _ownerPanel.update { it.copy(isBusy = true) }
      repository.createBusiness(preset, name, whatsapp)
        .onSuccess { biz ->
          _selectedBusinessId.value = biz.id
          _selectedOwnerBusinessId.value = biz.id
          _ownerPanel.update {
            it.copy(
              isBusy = false,
              pinUnlocked = true,
              pinError = false,
              showCreateBusiness = false,
            )
          }
          _snackbarMessage.value = "${biz.name} is live! Code: ${biz.bookingCode}"
        }
        .onFailure { err ->
          _ownerPanel.update { it.copy(isBusy = false) }
          _snackbarMessage.value = err.localizedMessage ?: "Failed to create business"
        }
    }
  }

  fun switchOwnerSubTab(tab: OwnerSubTab) {
    _ownerPanel.update { it.copy(subTab = tab) }
  }

  fun unlockWithPin(enteredPin: String) {
    val currentPin = ownerPin.value
    if (currentPin.isBlank() || enteredPin.trim() == currentPin) {
      _ownerPanel.update { it.copy(pinUnlocked = true, pinError = false) }
    } else {
      _ownerPanel.update { it.copy(pinError = true) }
    }
  }

  fun addService(name: String, durationMin: Long, price: Long) {
    val biz = activeOwnerBusiness.value ?: return
    val cleanName = name.trim().take(80)
    if (cleanName.isEmpty() || durationMin < 5L) {
      _snackbarMessage.value = "Enter a service name and duration (at least 5 min)."
      return
    }
    val updated = biz.services + ServiceItem(
      id = "s_${UUID.randomUUID().toString().take(6)}",
      name = cleanName,
      durationMin = durationMin.coerceIn(5L, 720L),
      price = price.coerceAtLeast(0L),
    )
    viewModelScope.launch {
      repository.updateServices(biz.id, updated)
        .onSuccess { _snackbarMessage.value = "Service added" }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to add service" }
    }
  }

  fun updateService(serviceId: String, name: String, durationMin: Long, price: Long) {
    val biz = activeOwnerBusiness.value ?: return
    val cleanName = name.trim().take(80)
    if (cleanName.isEmpty() || durationMin < 5L) {
      _snackbarMessage.value = "Enter a service name and duration (at least 5 min)."
      return
    }
    val updated = biz.services.map { svc ->
      if (svc.id == serviceId) {
        svc.copy(
          name = cleanName,
          durationMin = durationMin.coerceIn(5L, 720L),
          price = price.coerceAtLeast(0L),
        )
      } else {
        svc
      }
    }
    viewModelScope.launch {
      repository.updateServices(biz.id, updated)
        .onSuccess { _snackbarMessage.value = "Service updated" }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to update service" }
    }
  }

  fun removeService(serviceId: String) {
    val biz = activeOwnerBusiness.value ?: return
    val updated = biz.services.filterNot { it.id == serviceId }
    viewModelScope.launch {
      repository.updateServices(biz.id, updated)
        .onSuccess {
          if (_bookingForm.value.selectedServiceId == serviceId) {
            _bookingForm.update { it.copy(selectedServiceId = null, selectedTime = null) }
          }
          _snackbarMessage.value = "Service removed"
        }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to remove service" }
    }
  }

  fun addStaffMember(name: String) {
    val biz = activeOwnerBusiness.value ?: return
    val cleanName = name.trim().take(80)
    if (cleanName.isEmpty()) {
      _snackbarMessage.value = "Enter a team member name."
      return
    }
    val updated = biz.staff + StaffMember(
      id = "p_${UUID.randomUUID().toString().take(6)}",
      name = cleanName,
    )
    viewModelScope.launch {
      repository.updateStaff(biz.id, updated)
        .onSuccess { _snackbarMessage.value = "$cleanName added to team" }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to add team member" }
    }
  }

  fun removeStaffMember(staffId: String) {
    val biz = activeOwnerBusiness.value ?: return
    if (biz.staff.size <= 1) {
      _snackbarMessage.value = "At least one team member is required."
      return
    }
    val updated = biz.staff.filterNot { it.id == staffId }
    viewModelScope.launch {
      repository.updateStaff(biz.id, updated)
        .onSuccess {
          if (_bookingForm.value.selectedStaffId == staffId) {
            _bookingForm.update { it.copy(selectedStaffId = "any", selectedTime = null) }
          }
          _snackbarMessage.value = "Team member removed"
        }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to remove team member" }
    }
  }

  fun saveSettings(
    name: String,
    whatsapp: String,
    openHour: Int,
    closeHour: Int,
    closedSun: Boolean,
    depositNote: String,
    bookingCode: String,
    published: Boolean,
    newPin: String,
    autoConfirmWhatsApp: Boolean = true,
    autoReminderWhatsApp: Boolean = true,
    reminderLeadHours: Long = 24L,
    whatsappTemplateConfirm: String = "",
    whatsappTemplateReminder: String = "",
    whatsappLanguageCode: String = "en_US",
  ) {
    val biz = activeOwnerBusiness.value ?: return
    viewModelScope.launch {
      _ownerPanel.update { it.copy(isBusy = true) }
      val res = repository.updateBusinessSettings(
        businessId = biz.id,
        name = name,
        whatsappNumber = whatsapp,
        openHour = openHour,
        closeHour = closeHour,
        closedSun = closedSun,
        depositNote = depositNote,
        bookingCode = bookingCode,
        published = published,
        autoConfirmWhatsApp = autoConfirmWhatsApp,
        autoReminderWhatsApp = autoReminderWhatsApp,
        reminderLeadHours = reminderLeadHours,
        whatsappTemplateConfirm = whatsappTemplateConfirm,
        whatsappTemplateReminder = whatsappTemplateReminder,
        whatsappLanguageCode = whatsappLanguageCode,
      )
      if (res.isSuccess) {
        scheduledBookingKeys.clear()
        val pinRes = repository.saveOwnerPin(biz.id, newPin)
        _ownerPanel.update { it.copy(isBusy = false, pinUnlocked = true) }
        if (pinRes.isSuccess) {
          _snackbarMessage.value = "Settings saved"
        } else {
          _snackbarMessage.value = pinRes.exceptionOrNull()?.localizedMessage ?: "Settings saved, PIN failed"
        }
      } else {
        _ownerPanel.update { it.copy(isBusy = false) }
        _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not save settings"
      }
    }
  }

  fun applyBusinessPreset(preset: BusinessPreset) {
    val biz = activeOwnerBusiness.value ?: return
    viewModelScope.launch {
      repository.applyPreset(biz.id, preset)
        .onSuccess {
          _bookingForm.update { it.copy(selectedServiceId = null, selectedStaffId = "any", selectedTime = null) }
          _snackbarMessage.value = "Applied ${preset.displayName} template"
        }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not apply template" }
    }
  }

  fun generateBackup() {
    val biz = activeOwnerBusiness.value ?: return
    val json = repository.exportBackupJson(biz)
    _ownerPanel.update { it.copy(backupText = json) }
    _snackbarMessage.value = "Backup text generated"
  }

  fun updateBackupText(text: String) {
    _ownerPanel.update { it.copy(backupText = text) }
  }

  fun restoreBackup(jsonText: String) {
    val biz = activeOwnerBusiness.value ?: return
    viewModelScope.launch {
      repository.restoreBackupJson(biz, jsonText)
        .onSuccess {
          _ownerPanel.update { it.copy(backupText = "") }
          _snackbarMessage.value = "Business configuration restored"
        }
        .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Invalid backup JSON" }
    }
  }

  private companion object {
    const val TAG = "RendezvousVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
