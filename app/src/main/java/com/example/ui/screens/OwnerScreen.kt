package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusinessPreset
import com.example.data.model.MessageDeliveryStatus
import com.example.data.model.ServiceItem
import com.example.ui.OwnerPanelState
import com.example.ui.OwnerSubTab
import com.example.ui.UiState
import com.example.ui.components.AdminWorkspaceCard
import com.example.ui.components.AutomatedWhatsAppSettingsSection
import com.example.ui.components.CreateBusinessSheet
import com.example.ui.components.DashedEmptyCard
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.OwnerBusinessSelectorRow
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatScheduledTime
import com.example.util.SlotCalculator
import com.example.util.WhatsappHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerScreen(
  currentUserId: String,
  currentUserDisplayName: String,
  currentUserEmail: String,
  ownerBusiness: Business?,
  myBusinessesState: UiState<List<Business>>,
  ownerBookingsState: UiState<List<Booking>>,
  ownerPin: String,
  panelState: OwnerPanelState,
  isWhatsAppCloudConfigured: Boolean,
  onSwitchAccount: () -> Unit,
  onSelectOwnerBusiness: (String) -> Unit,
  onSetShowCreateBusiness: (Boolean) -> Unit,
  onCreateBusiness: (BusinessPreset, String, String) -> Unit,
  onSwitchSubTab: (OwnerSubTab) -> Unit,
  onUnlockPin: (String) -> Unit,
  onUpdateBookingStatus: (Booking, BookingStatus) -> Unit,
  onSendConfirmationNow: (Business, Booking) -> Unit,
  onSendReminderNow: (Business, Booking) -> Unit,
  onSyncUpcomingReminders: (Business, List<Booking>) -> Unit,
  onAddService: (String, Long, Long) -> Unit,
  onUpdateService: (String, String, Long, Long) -> Unit,
  onRemoveService: (String) -> Unit,
  onAddStaff: (String) -> Unit,
  onRemoveStaff: (String) -> Unit,
  onSaveSettings: (String, String, Int, Int, Boolean, String, String, Boolean, String, Boolean, Boolean, Long, String, String, String) -> Unit,
  onApplyPreset: (BusinessPreset) -> Unit,
  onGenerateBackup: () -> Unit,
  onBackupTextChange: (String) -> Unit,
  onRestoreBackup: (String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val scrollState = rememberScrollState()
  val myBusinesses = (myBusinessesState as? UiState.Success)?.data.orEmpty()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .navigationBarsPadding()
      .padding(horizontal = 16.dp)
      .padding(bottom = 32.dp),
  ) {
    Spacer(modifier = Modifier.height(6.dp))
    AdminWorkspaceCard(
      userId = currentUserId,
      displayName = currentUserDisplayName,
      email = currentUserEmail,
      businessCount = myBusinesses.size,
      onSwitchAccount = onSwitchAccount,
    )
    Spacer(modifier = Modifier.height(12.dp))

    if (myBusinessesState is UiState.Loading && ownerBusiness == null) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@Column
    }

    if (ownerBusiness == null) {
      OwnerSetupCard(
        isBusy = panelState.isBusy,
        onCreateBusiness = onCreateBusiness,
      )
      return@Column
    }

    OwnerBusinessSelectorRow(
      businesses = myBusinesses,
      selectedBusinessId = ownerBusiness.id,
      onSelectBusiness = onSelectOwnerBusiness,
      onAddBusinessClick = { onSetShowCreateBusiness(true) },
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (ownerPin.isNotBlank() && !panelState.pinUnlocked) {
      PinLockCard(
        pinError = panelState.pinError,
        onUnlock = onUnlockPin,
      )
      if (panelState.showCreateBusiness) {
        CreateBusinessSheet(
          isBusy = panelState.isBusy,
          onCreateBusiness = onCreateBusiness,
          onDismiss = { onSetShowCreateBusiness(false) },
        )
      }
      return@Column
    }

    // Header & shareable booking code
    Text(
      text = "Your day",
      style = MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.onBackground,
      modifier = Modifier.padding(top = 6.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = ownerBusiness.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Booking code: ${ownerBusiness.bookingCode}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(ownerBusiness.bookingCode))
                onShowMessage("Copied booking code ${ownerBusiness.bookingCode}")
              },
              shape = MaterialTheme.shapes.small,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("copy_code_button"),
            ) {
              Icon(
                painter = painterResource(R.drawable.ic_content_copy),
                contentDescription = "Copy booking code",
                modifier = Modifier.size(16.dp),
              )
            }
            Button(
              onClick = { WhatsappHelper.shareBookingLink(context, ownerBusiness) },
              shape = MaterialTheme.shapes.small,
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("share_link_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = stringResource(R.string.share_booking_link),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Share link")
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OwnerSubTab.entries.forEach { subTab ->
        val selected = panelState.subTab == subTab
        Box(
          modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surface
            )
            .border(
              width = 1.5.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              shape = MaterialTheme.shapes.small,
            )
            .clickable { onSwitchSubTab(subTab) }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("owner_tab_${subTab.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = subTab.label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (panelState.subTab) {
      OwnerSubTab.BOOKINGS -> OwnerBookingsTab(
        business = ownerBusiness,
        ownerBookingsState = ownerBookingsState,
        isWhatsAppCloudConfigured = isWhatsAppCloudConfigured,
        onUpdateStatus = onUpdateBookingStatus,
        onSendConfirmationNow = { bk -> onSendConfirmationNow(ownerBusiness, bk) },
        onSendReminderNow = { bk -> onSendReminderNow(ownerBusiness, bk) },
        onSyncUpcomingReminders = { list -> onSyncUpcomingReminders(ownerBusiness, list) },
        onShowMessage = onShowMessage,
      )
      OwnerSubTab.SERVICES -> OwnerServicesTab(
        business = ownerBusiness,
        onAddService = onAddService,
        onUpdateService = onUpdateService,
        onRemoveService = onRemoveService,
      )
      OwnerSubTab.TEAM -> OwnerTeamTab(
        business = ownerBusiness,
        onAddStaff = onAddStaff,
        onRemoveStaff = onRemoveStaff,
      )
      OwnerSubTab.SETTINGS -> OwnerSettingsTab(
        business = ownerBusiness,
        ownerPin = ownerPin,
        panelState = panelState,
        isWhatsAppCloudConfigured = isWhatsAppCloudConfigured,
        onSaveSettings = onSaveSettings,
        onApplyPreset = onApplyPreset,
        onGenerateBackup = onGenerateBackup,
        onBackupTextChange = onBackupTextChange,
        onRestoreBackup = onRestoreBackup,
        onShowMessage = onShowMessage,
      )
    }
  }

  if (panelState.showCreateBusiness) {
    CreateBusinessSheet(
      isBusy = panelState.isBusy,
      onCreateBusiness = onCreateBusiness,
      onDismiss = { onSetShowCreateBusiness(false) },
    )
  }
}

@Composable
private fun OwnerSetupCard(
  isBusy: Boolean,
  onCreateBusiness: (BusinessPreset, String, String) -> Unit,
) {
  var selectedPreset by remember { mutableStateOf(BusinessPreset.SALON) }
  var name by remember(selectedPreset) { mutableStateOf(selectedPreset.defaultBusinessName) }
  var phone by remember { mutableStateOf("57000000") }

  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "Set up your booking page",
    style = MaterialTheme.typography.headlineLarge,
    color = MaterialTheme.colorScheme.onBackground,
  )
  Spacer(modifier = Modifier.height(6.dp))
  Text(
    text = "Launch a live booking link you can drop straight into your WhatsApp bio and status.",
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )

  SectionLabel("Business type")
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    BusinessPreset.entries.forEach { preset ->
      val selected = selectedPreset == preset
      val presetPalette = com.example.ui.screens.templates.rememberTemplatePalette(preset.key)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
          .background(if (selected) presetPalette.surfaceTint else presetPalette.surface)
          .border(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) presetPalette.primary else presetPalette.line,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
          )
          .clickable { selectedPreset = preset }
          .minimumInteractiveComponentSize()
          .padding(14.dp)
          .testTag("preset_${preset.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(15.dp))
            .background(presetPalette.surfaceTint),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(com.example.ui.screens.templates.presetIconRes(preset)),
            contentDescription = null,
            tint = presetPalette.primaryDeep,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = preset.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = presetPalette.ink,
          )
          Text(
            text = "${preset.defaultServices.size} starter services · ${preset.defaultStaff.size} ${preset.staffLabel.lowercase()}s",
            style = MaterialTheme.typography.bodySmall,
            color = presetPalette.mute,
          )
        }
      }
    }
  }

  val activeSetupPalette = com.example.ui.screens.templates.rememberTemplatePalette(selectedPreset.key)
  Spacer(modifier = Modifier.height(14.dp))
  OutlinedTextField(
    value = name,
    onValueChange = { name = it },
    label = { Text("Business name") },
    singleLine = true,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("setup_business_name"),
    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
  )
  Spacer(modifier = Modifier.height(8.dp))
  OutlinedTextField(
    value = phone,
    onValueChange = { phone = it },
    label = { Text("Business WhatsApp number") },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("setup_business_phone"),
    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
  )
  Spacer(modifier = Modifier.height(16.dp))
  Button(
    onClick = { onCreateBusiness(selectedPreset, name, phone) },
    enabled = name.trim().isNotEmpty() && !isBusy,
    modifier = Modifier
      .fillMaxWidth()
      .height(54.dp)
      .testTag("create_business_button"),
    shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = activeSetupPalette.primary,
      contentColor = androidx.compose.ui.graphics.Color.White,
    ),
  ) {
    if (isBusy) {
      CircularProgressIndicator(modifier = Modifier.size(22.dp), color = androidx.compose.ui.graphics.Color.White)
    } else {
      Text("Create booking page", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun PinLockCard(
  pinError: Boolean,
  onUnlock: (String) -> Unit,
) {
  var pinInput by remember { mutableStateOf("") }
  Spacer(modifier = Modifier.height(12.dp))
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Lock,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(28.dp),
      )
      Text(
        text = "Owner area",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Enter your PIN to manage bookings and settings.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedTextField(
        value = pinInput,
        onValueChange = { pinInput = it },
        label = { Text("PIN") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("owner_pin_input"),
      )
      if (pinError) {
        Text(
          text = "Wrong PIN. Try again.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      Button(
        onClick = { onUnlock(pinInput) },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("unlock_pin_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
      ) {
        Text("Unlock")
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerBookingsTab(
  business: Business,
  ownerBookingsState: UiState<List<Booking>>,
  isWhatsAppCloudConfigured: Boolean,
  onUpdateStatus: (Booking, BookingStatus) -> Unit,
  onSendConfirmationNow: (Booking) -> Unit,
  onSendReminderNow: (Booking) -> Unit,
  onSyncUpcomingReminders: (List<Booking>) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var hasNotificationPermission by remember {
    mutableStateOf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    )
  }
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasNotificationPermission = granted
    if (granted) {
      onShowMessage("Reminder alerts enabled")
    }
  }

  when (ownerBookingsState) {
    is UiState.Loading -> {
      CircularProgressIndicator(modifier = Modifier.size(28.dp))
    }
    is UiState.Error -> {
      Text(
        text = ownerBookingsState.message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
      )
    }
    is UiState.Success -> {
      val all = ownerBookingsState.data.filter { it.businessId == business.id }
      val today = SlotCalculator.todayYmd()
      val upcoming = all.filter { it.date >= today }.sortedBy { "${it.date} ${it.time}" }
      val todayCount = upcoming.count { it.date == today && BookingStatus.fromWire(it.status) != BookingStatus.CANCELLED }
      val upcomingCount = upcoming.count { BookingStatus.fromWire(it.status) == BookingStatus.BOOKED }
      val noShowCount = all.count { BookingStatus.fromWire(it.status) == BookingStatus.NOSHOW }

      LaunchedEffect(business.id, business.autoReminderWhatsApp, business.reminderLeadHours, upcoming) {
        onSyncUpcomingReminders(upcoming)
      }

      if (business.autoReminderWhatsApp && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Allow notifications so reminders alert you on time.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            OutlinedButton(
              onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
              shape = MaterialTheme.shapes.small,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("enable_notifications_button"),
            ) {
              Text(stringResource(R.string.enable_reminder_alerts))
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatBox(count = todayCount, label = "Today", modifier = Modifier.weight(1f))
        StatBox(count = upcomingCount, label = "Upcoming", modifier = Modifier.weight(1f))
        StatBox(count = noShowCount, label = "No-shows", modifier = Modifier.weight(1f))
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (upcoming.isEmpty()) {
        DashedEmptyCard(
          painter = rememberVectorPainter(Icons.Rounded.DateRange),
          title = "No bookings yet",
          subtitle = "Switch to Book to place a test booking, or share your booking code with customers.",
        )
      } else {
        val grouped = upcoming.groupBy { it.date }
        grouped.forEach { (date, items) ->
          SectionLabel(SlotCalculator.formatDayFull(date))
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { booking ->
              val status = BookingStatus.fromWire(booking.status)
              val confirmStatus = MessageDeliveryStatus.fromWire(booking.confirmationStatus)
              val reminderStatus = MessageDeliveryStatus.fromWire(booking.reminderStatus)
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = booking.time,
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    StatusBadge(status = status)
                  }
                  Text(
                    text = "${booking.customerName} · ${booking.serviceName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "with ${booking.staffName} · ${booking.customerPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (confirmStatus != null || reminderStatus != null) {
                    FlowRow(
                      modifier = Modifier.padding(top = 4.dp),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      if (confirmStatus != null) {
                        DeliveryStatusPill(prefix = "Confirm", status = confirmStatus)
                      }
                      if (reminderStatus != null) {
                        DeliveryStatusPill(prefix = "Reminder", status = reminderStatus)
                      }
                    }
                  }
                  if (reminderStatus == MessageDeliveryStatus.SCHEDULED && booking.reminderScheduledFor > 0L) {
                    val whenText = formatScheduledTime(booking.reminderScheduledFor)
                    if (whenText.isNotBlank()) {
                      Text(
                        text = "Reminder queued for $whenText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  if (booking.lastWhatsAppError.isNotBlank()) {
                    Text(
                      text = "WhatsApp: ${booking.lastWhatsAppError}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.error,
                    )
                  }
                  if (booking.notes.isNotBlank()) {
                    Text(
                      text = "Note: ${booking.notes}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (status == BookingStatus.BOOKED) {
                      val reminderMsg = WhatsappHelper.buildOwnerReminderMessage(business, booking)
                      if (isWhatsAppCloudConfigured) {
                        OutlinedButton(
                          onClick = { onSendReminderNow(booking) },
                          shape = MaterialTheme.shapes.small,
                          modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("auto_reminder_${booking.id}"),
                        ) {
                          Text(stringResource(R.string.send_auto_reminder))
                        }
                        if (confirmStatus != MessageDeliveryStatus.SENT) {
                          OutlinedButton(
                            onClick = { onSendConfirmationNow(booking) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                              .minimumInteractiveComponentSize()
                              .testTag("auto_confirm_${booking.id}"),
                          ) {
                            Text(stringResource(R.string.send_auto_confirmation))
                          }
                        }
                      }
                      OutlinedButton(
                        onClick = {
                          if (!WhatsappHelper.openWhatsApp(context, booking.customerPhone, reminderMsg)) {
                            onShowMessage("Could not open WhatsApp on this device.")
                          }
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("wa_reminder_${booking.id}"),
                      ) {
                        Text(stringResource(R.string.send_reminder_wa))
                      }
                      OutlinedButton(
                        onClick = {
                          if (!WhatsappHelper.openSmsReminder(context, booking.customerPhone, reminderMsg)) {
                            onShowMessage("Could not open SMS app on this device.")
                          }
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("sms_reminder_${booking.id}"),
                      ) {
                        Text(stringResource(R.string.send_reminder_sms))
                      }
                      OutlinedButton(
                        onClick = { onUpdateStatus(booking, BookingStatus.DONE) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("mark_done_${booking.id}"),
                      ) {
                        Text(stringResource(R.string.mark_done))
                      }
                      OutlinedButton(
                        onClick = { onUpdateStatus(booking, BookingStatus.NOSHOW) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("mark_noshow_${booking.id}"),
                      ) {
                        Text(stringResource(R.string.mark_noshow))
                      }
                      OutlinedButton(
                        onClick = { onUpdateStatus(booking, BookingStatus.CANCELLED) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("owner_cancel_${booking.id}"),
                      ) {
                        Text(
                          text = stringResource(R.string.cancel_booking),
                          color = MaterialTheme.colorScheme.error,
                        )
                      }
                    } else {
                      OutlinedButton(
                        onClick = { onUpdateStatus(booking, BookingStatus.BOOKED) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .testTag("reopen_${booking.id}"),
                      ) {
                        Text(stringResource(R.string.reopen_booking))
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatBox(
  count: Int,
  label: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun OwnerServicesTab(
  business: Business,
  onAddService: (String, Long, Long) -> Unit,
  onUpdateService: (String, String, Long, Long) -> Unit,
  onRemoveService: (String) -> Unit,
) {
  var newName by remember { mutableStateOf("") }
  var newMin by remember { mutableStateOf("30") }
  var newPrice by remember { mutableStateOf("") }
  var editingService by remember { mutableStateOf<ServiceItem?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    business.services.forEach { svc ->
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = svc.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            val pricePart = if (svc.price > 0L) " · Rs ${svc.price}" else ""
            Text(
              text = "${svc.durationMin} min$pricePart",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = { editingService = svc },
              shape = MaterialTheme.shapes.small,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("edit_svc_${svc.id}"),
            ) {
              Text("Edit")
            }
            OutlinedButton(
              onClick = { onRemoveService(svc.id) },
              shape = MaterialTheme.shapes.small,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("remove_svc_${svc.id}"),
            ) {
              Text("Remove")
            }
          }
        }
      }
    }
  }

  editingService?.let { svc ->
    var editName by remember(svc.id) { mutableStateOf(svc.name) }
    var editMin by remember(svc.id) { mutableStateOf(svc.durationMin.toString()) }
    var editPrice by remember(svc.id) { mutableStateOf(if (svc.price > 0L) svc.price.toString() else "") }
    val canSave = editName.trim().isNotEmpty() && (editMin.toLongOrNull() ?: 0L) >= 5L

    AlertDialog(
      onDismissRequest = { editingService = null },
      title = { Text("Edit service") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Service name") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_service_name_input"),
            shape = MaterialTheme.shapes.small,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = editMin,
              onValueChange = { editMin = it },
              label = { Text("Minutes") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .weight(1f)
                .testTag("edit_service_min_input"),
              shape = MaterialTheme.shapes.small,
            )
            OutlinedTextField(
              value = editPrice,
              onValueChange = { editPrice = it },
              label = { Text("Price (Rs)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .weight(1f)
                .testTag("edit_service_price_input"),
              shape = MaterialTheme.shapes.small,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val mins = editMin.toLongOrNull() ?: svc.durationMin
            val price = editPrice.toLongOrNull() ?: 0L
            onUpdateService(svc.id, editName, mins, price)
            editingService = null
          },
          enabled = canSave,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("save_service_edit_button"),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { editingService = null },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("Cancel")
        }
      },
    )
  }

  SectionLabel("Add a service")
  OutlinedTextField(
    value = newName,
    onValueChange = { newName = it },
    label = { Text("Service name") },
    singleLine = true,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("new_service_name"),
    shape = MaterialTheme.shapes.small,
  )
  Spacer(modifier = Modifier.height(8.dp))
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    OutlinedTextField(
      value = newMin,
      onValueChange = { newMin = it },
      label = { Text("Minutes") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      modifier = Modifier
        .weight(1f)
        .testTag("new_service_min"),
      shape = MaterialTheme.shapes.small,
    )
    OutlinedTextField(
      value = newPrice,
      onValueChange = { newPrice = it },
      label = { Text("Price (Rs)") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      modifier = Modifier
        .weight(1f)
        .testTag("new_service_price"),
      shape = MaterialTheme.shapes.small,
    )
  }
  Spacer(modifier = Modifier.height(12.dp))
  Button(
    onClick = {
      val mins = newMin.toLongOrNull() ?: 30L
      val price = newPrice.toLongOrNull() ?: 0L
      onAddService(newName, mins, price)
      if (newName.trim().isNotEmpty()) {
        newName = ""
        newPrice = ""
      }
    },
    modifier = Modifier
      .fillMaxWidth()
      .height(50.dp)
      .testTag("add_service_button"),
    shape = MaterialTheme.shapes.medium,
    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
  ) {
    Text("Add service", style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun OwnerTeamTab(
  business: Business,
  onAddStaff: (String) -> Unit,
  onRemoveStaff: (String) -> Unit,
) {
  var newMember by remember { mutableStateOf("") }
  val preset = BusinessPreset.fromKey(business.businessType)

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    business.staff.forEach { member ->
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = member.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          OutlinedButton(
            onClick = { onRemoveStaff(member.id) },
            enabled = business.staff.size > 1,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("remove_staff_${member.id}"),
          ) {
            Text("Remove")
          }
        }
      }
    }
  }

  SectionLabel("Add ${preset.staffLabel.lowercase()}")
  OutlinedTextField(
    value = newMember,
    onValueChange = { newMember = it },
    label = { Text("Name") },
    singleLine = true,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("new_staff_name"),
    shape = MaterialTheme.shapes.small,
  )
  Spacer(modifier = Modifier.height(12.dp))
  Button(
    onClick = {
      onAddStaff(newMember)
      if (newMember.trim().isNotEmpty()) newMember = ""
    },
    modifier = Modifier
      .fillMaxWidth()
      .height(50.dp)
      .testTag("add_staff_button"),
    shape = MaterialTheme.shapes.medium,
    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
  ) {
    Text("Add team member", style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun OwnerSettingsTab(
  business: Business,
  ownerPin: String,
  panelState: OwnerPanelState,
  isWhatsAppCloudConfigured: Boolean,
  onSaveSettings: (String, String, Int, Int, Boolean, String, String, Boolean, String, Boolean, Boolean, Long, String, String, String) -> Unit,
  onApplyPreset: (BusinessPreset) -> Unit,
  onGenerateBackup: () -> Unit,
  onBackupTextChange: (String) -> Unit,
  onRestoreBackup: (String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val saveBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      try {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(panelState.backupText.toByteArray(Charsets.UTF_8))
        }
        onShowMessage("Backup saved to phone")
      } catch (e: Exception) {
        onShowMessage(e.localizedMessage ?: "Could not save backup file.")
      }
    }
  }
  val loadBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      try {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
          it.readText()
        }.orEmpty()
        if (text.isNotBlank()) {
          onBackupTextChange(text)
          onShowMessage("Backup loaded. Tap Restore to apply.")
        } else {
          onShowMessage("Selected file is empty.")
        }
      } catch (e: Exception) {
        onShowMessage(e.localizedMessage ?: "Could not read backup file.")
      }
    }
  }
  var bizName by remember(business.id, business.name) { mutableStateOf(business.name) }
  var whatsapp by remember(business.id, business.whatsappNumber) { mutableStateOf(business.whatsappNumber) }
  var openHour by remember(business.id, business.openHour) { mutableStateOf(business.openHour.toString()) }
  var closeHour by remember(business.id, business.closeHour) { mutableStateOf(business.closeHour.toString()) }
  var closedSun by remember(business.id, business.closedSun) { mutableStateOf(business.closedSun) }
  var published by remember(business.id, business.published) { mutableStateOf(business.published) }
  var depositNote by remember(business.id, business.depositNote) { mutableStateOf(business.depositNote) }
  var bookingCode by remember(business.id, business.bookingCode) { mutableStateOf(business.bookingCode) }
  var pin by remember(business.id, ownerPin) { mutableStateOf(ownerPin) }
  var autoConfirm by remember(business.id, business.autoConfirmWhatsApp) { mutableStateOf(business.autoConfirmWhatsApp) }
  var autoReminder by remember(business.id, business.autoReminderWhatsApp) { mutableStateOf(business.autoReminderWhatsApp) }
  var leadHours by remember(business.id, business.reminderLeadHours) { mutableStateOf(business.reminderLeadHours) }
  var confirmTemplate by remember(business.id, business.whatsappTemplateConfirm) { mutableStateOf(business.whatsappTemplateConfirm) }
  var reminderTemplate by remember(business.id, business.whatsappTemplateReminder) { mutableStateOf(business.whatsappTemplateReminder) }
  var languageCode by remember(business.id, business.whatsappLanguageCode) { mutableStateOf(business.whatsappLanguageCode) }
  var selectedPreset by remember(business.id, business.businessType) {
    mutableStateOf(BusinessPreset.fromKey(business.businessType))
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = bizName,
      onValueChange = { bizName = it },
      label = { Text("Business name") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("settings_name"),
    )
    OutlinedTextField(
      value = whatsapp,
      onValueChange = { whatsapp = it },
      label = { Text("WhatsApp number") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      modifier = Modifier.fillMaxWidth().testTag("settings_phone"),
    )
    OutlinedTextField(
      value = bookingCode,
      onValueChange = { bookingCode = it.uppercase() },
      label = { Text("Booking code (4-24 letters/numbers)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("settings_code"),
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = openHour,
        onValueChange = { openHour = it },
        label = { Text("Opens (hour)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f).testTag("settings_open_hour"),
      )
      OutlinedTextField(
        value = closeHour,
        onValueChange = { closeHour = it },
        label = { Text("Closes (hour)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f).testTag("settings_close_hour"),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Closed on Sundays", style = MaterialTheme.typography.bodyLarge)
      Switch(
        checked = closedSun,
        onCheckedChange = { closedSun = it },
        modifier = Modifier.testTag("settings_closed_sun"),
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Public booking page active", style = MaterialTheme.typography.bodyLarge)
        Switch(
          checked = published,
          onCheckedChange = { published = it },
          modifier = Modifier.testTag("settings_published"),
        )
      }
      Text(
        text = "When off, this business is private and visible only under your admin login.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    OutlinedTextField(
      value = depositNote,
      onValueChange = { depositNote = it },
      label = { Text("Optional deposit / payment note (e.g. Juice or card)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("settings_deposit"),
    )

    OutlinedTextField(
      value = pin,
      onValueChange = { pin = it },
      label = { Text("Owner PIN (leave blank for none)") },
      singleLine = true,
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
      modifier = Modifier.fillMaxWidth().testTag("settings_pin"),
    )

    SectionLabel(stringResource(R.string.automated_whatsapp))
    AutomatedWhatsAppSettingsSection(
      isCloudConfigured = isWhatsAppCloudConfigured,
      autoConfirm = autoConfirm,
      onAutoConfirmChange = { autoConfirm = it },
      autoReminder = autoReminder,
      onAutoReminderChange = { autoReminder = it },
      leadHours = leadHours,
      onLeadHoursChange = { leadHours = it },
      confirmTemplate = confirmTemplate,
      onConfirmTemplateChange = { confirmTemplate = it },
      reminderTemplate = reminderTemplate,
      onReminderTemplateChange = { reminderTemplate = it },
      languageCode = languageCode,
      onLanguageCodeChange = { languageCode = it },
    )

    Button(
      onClick = {
        onSaveSettings(
          bizName,
          whatsapp,
          openHour.toIntOrNull() ?: business.openHour.toInt(),
          closeHour.toIntOrNull() ?: business.closeHour.toInt(),
          closedSun,
          depositNote,
          bookingCode,
          published,
          pin,
          autoConfirm,
          autoReminder,
          leadHours,
          confirmTemplate,
          reminderTemplate,
          languageCode,
        )
      },
      enabled = !panelState.isBusy,
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .testTag("save_settings_button"),
      shape = MaterialTheme.shapes.medium,
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
    ) {
      Text("Save settings", style = MaterialTheme.typography.labelLarge)
    }

    SectionLabel("Business type template")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      BusinessPreset.entries.forEach { preset ->
        val isSelected = selectedPreset == preset
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              shape = MaterialTheme.shapes.small,
            )
            .clickable { selectedPreset = preset }
            .minimumInteractiveComponentSize()
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(preset.displayName, style = MaterialTheme.typography.bodyMedium)
          if (isSelected) {
            Text(
              text = "Selected",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
    OutlinedButton(
      onClick = { onApplyPreset(selectedPreset) },
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("apply_preset_button"),
      shape = MaterialTheme.shapes.medium,
    ) {
      Text("Replace services and team with this template")
    }

    SectionLabel("Backup and restore")
    OutlinedTextField(
      value = panelState.backupText,
      onValueChange = onBackupTextChange,
      label = { Text("Backup JSON") },
      placeholder = { Text("Tap Create backup or paste JSON here to restore.") },
      minLines = 3,
      maxLines = 5,
      modifier = Modifier.fillMaxWidth().testTag("backup_text_input"),
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          onGenerateBackup()
          if (panelState.backupText.isNotBlank()) {
            clipboardManager.setText(AnnotatedString(panelState.backupText))
            onShowMessage("Backup copied to clipboard")
          }
        },
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("create_backup_button"),
        shape = MaterialTheme.shapes.small,
      ) {
        Text("Create backup")
      }
      OutlinedButton(
        onClick = { onRestoreBackup(panelState.backupText) },
        enabled = panelState.backupText.isNotBlank(),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("restore_backup_button"),
        shape = MaterialTheme.shapes.small,
      ) {
        Text("Restore")
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          val safeCode = business.bookingCode.ifBlank { "backup" }.lowercase()
          saveBackupLauncher.launch("rendezvous_$safeCode.json")
        },
        enabled = panelState.backupText.isNotBlank(),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("save_backup_file_button"),
        shape = MaterialTheme.shapes.small,
      ) {
        Text("Save to phone")
      }
      OutlinedButton(
        onClick = { loadBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("load_backup_file_button"),
        shape = MaterialTheme.shapes.small,
      ) {
        Text("Load from phone")
      }
    }
  }
}
