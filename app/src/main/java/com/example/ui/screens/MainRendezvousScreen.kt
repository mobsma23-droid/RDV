package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.RendezvousRepository
import com.example.ui.MainTab
import com.example.ui.RendezvousViewModel
import com.example.ui.UiState
import com.example.ui.auth.signOut
import com.example.ui.components.BusinessSwitcherSheet
import com.example.ui.screens.templates.rememberTemplatePalette
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun MainRendezvousScreen(
  currentUserId: String,
  currentUserDisplayName: String,
  currentUserEmail: String,
  initialBookingCode: String?,
  onBookingCodeConsumed: () -> Unit,
  onSignedOut: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val viewModel: RendezvousViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        RendezvousViewModel(
          repository = RendezvousRepository(db),
          currentUserId = currentUserId,
          currentUserDisplayName = currentUserDisplayName,
          appContext = app.applicationContext,
        )
      }
    },
  )

  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val publishedBusinessesState by viewModel.publishedBusinesses.collectAsStateWithLifecycle()
  val myBusinessesState by viewModel.myBusinesses.collectAsStateWithLifecycle()
  val activeBookBusiness by viewModel.activeBookBusiness.collectAsStateWithLifecycle()
  val activeOwnerBusiness by viewModel.activeOwnerBusiness.collectAsStateWithLifecycle()
  val busySlots by viewModel.busySlots.collectAsStateWithLifecycle()
  val customerBookingsState by viewModel.customerBookings.collectAsStateWithLifecycle()
  val ownerBookingsState by viewModel.ownerBookings.collectAsStateWithLifecycle()
  val ownerPin by viewModel.ownerPin.collectAsStateWithLifecycle()
  val bookingForm by viewModel.bookingForm.collectAsStateWithLifecycle()
  val ownerPanel by viewModel.ownerPanel.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  var showBusinessSwitcher by remember { mutableStateOf(false) }
  var showAccountMenu by remember { mutableStateOf(false) }
  var hasPromptedNotificationPermission by remember { mutableStateOf(false) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      viewModel.showMessage("Reminder notifications enabled")
    }
  }

  LaunchedEffect(Unit) {
    if (!hasPromptedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        hasPromptedNotificationPermission = true
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  val shellPalette = rememberTemplatePalette(
    businessType = if (activeTab == MainTab.BOOK) {
      activeBookBusiness?.businessType ?: "clinic"
    } else {
      activeOwnerBusiness?.businessType ?: "clinic"
    }
  )

  LaunchedEffect(initialBookingCode) {
    val code = initialBookingCode?.trim()
    if (!code.isNullOrBlank()) {
      viewModel.openBusinessByCode(code, switchToBook = true)
      onBookingCodeConsumed()
    }
  }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(shellPalette.bgTop, shellPalette.bgBottom))
        )
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
      ) {
        // Airy rounded top header matching the pastel mockup aesthetic
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(listOf(shellPalette.primaryGlow, shellPalette.primaryDeep))
                ),
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = shellPalette.ink,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = shellPalette.surface,
              border = BorderStroke(1.dp, shellPalette.line),
              shadowElevation = 2.dp,
            ) {
              Row(modifier = Modifier.padding(3.dp)) {
                SegmentedTabButton(
                  label = stringResource(R.string.book_tab),
                  selected = activeTab == MainTab.BOOK,
                  activeColor = shellPalette.primary,
                  inactiveColor = shellPalette.mute,
                  onClick = { viewModel.switchMainTab(MainTab.BOOK) },
                  testTag = "tab_book",
                )
                SegmentedTabButton(
                  label = stringResource(R.string.owner_tab),
                  selected = activeTab == MainTab.OWNER,
                  activeColor = shellPalette.primary,
                  inactiveColor = shellPalette.mute,
                  onClick = { viewModel.switchMainTab(MainTab.OWNER) },
                  testTag = "tab_owner",
                )
              }
            }

            Box {
              IconButton(
                onClick = { showAccountMenu = true },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("account_menu_button"),
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_logout),
                  contentDescription = "Account and sign out",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              DropdownMenu(
                expanded = showAccountMenu,
                onDismissRequest = { showAccountMenu = false },
              ) {
                if (currentUserEmail.isNotBlank()) {
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = currentUserEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    },
                    onClick = { showAccountMenu = false },
                  )
                }
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.switch_account)) },
                  onClick = {
                    showAccountMenu = false
                    signOut(
                      credentialManager = credentialManager,
                      scope = scope,
                      onSignOutComplete = onSignedOut,
                    )
                  },
                )
              }
            }
          }
        }

        when (activeTab) {
          MainTab.BOOK -> BookScreen(
            business = activeBookBusiness,
            businessesState = publishedBusinessesState,
            busySlots = busySlots,
            customerBookingsState = customerBookingsState,
            form = bookingForm,
            onOpenBusinessSwitcher = { showBusinessSwitcher = true },
            onSwitchToOwnerSetup = { viewModel.switchMainTab(MainTab.OWNER) },
            onSelectService = viewModel::selectService,
            onSelectStaff = viewModel::selectStaff,
            onSelectDate = viewModel::selectDate,
            onSelectTime = viewModel::selectTime,
            onNameChange = viewModel::updateCustomerName,
            onPhoneChange = viewModel::updateCustomerPhone,
            onNotesChange = viewModel::updateCustomerNotes,
            onLookupPhoneChange = viewModel::updateLookupPhone,
            onSubmitBooking = viewModel::submitBooking,
            onBookAnother = viewModel::resetForAnotherBooking,
            onCancelMyBooking = { bk ->
              viewModel.updateBookingStatus(bk, com.example.data.model.BookingStatus.CANCELLED)
            },
            onShowMessage = viewModel::showMessage,
          )
          MainTab.OWNER -> OwnerScreen(
            currentUserId = currentUserId,
            currentUserDisplayName = currentUserDisplayName,
            currentUserEmail = currentUserEmail,
            ownerBusiness = activeOwnerBusiness,
            myBusinessesState = myBusinessesState,
            ownerBookingsState = ownerBookingsState,
            ownerPin = ownerPin,
            panelState = ownerPanel,
            isWhatsAppCloudConfigured = viewModel.isWhatsAppCloudConfigured,
            onSwitchAccount = {
              signOut(
                credentialManager = credentialManager,
                scope = scope,
                onSignOutComplete = onSignedOut,
              )
            },
            onSelectOwnerBusiness = viewModel::selectOwnerBusiness,
            onSetShowCreateBusiness = viewModel::setShowCreateBusiness,
            onCreateBusiness = viewModel::createBusiness,
            onSwitchSubTab = viewModel::switchOwnerSubTab,
            onUnlockPin = viewModel::unlockWithPin,
            onUpdateBookingStatus = viewModel::updateBookingStatus,
            onSendConfirmationNow = viewModel::sendConfirmationNow,
            onSendReminderNow = viewModel::sendReminderNow,
            onSyncUpcomingReminders = viewModel::syncUpcomingReminders,
            onAddService = viewModel::addService,
            onUpdateService = viewModel::updateService,
            onRemoveService = viewModel::removeService,
            onAddStaff = viewModel::addStaffMember,
            onRemoveStaff = viewModel::removeStaffMember,
            onSaveSettings = viewModel::saveSettings,
            onApplyPreset = viewModel::applyBusinessPreset,
            onGenerateBackup = viewModel::generateBackup,
            onBackupTextChange = viewModel::updateBackupText,
            onRestoreBackup = viewModel::restoreBackup,
            onShowMessage = viewModel::showMessage,
          )
        }
      }
    }
  }

  if (showBusinessSwitcher) {
    val list = (publishedBusinessesState as? UiState.Success)?.data.orEmpty()
    BusinessSwitcherSheet(
      businesses = list,
      selectedBusinessId = activeBookBusiness?.id,
      onSelectBusiness = viewModel::selectBookBusiness,
      onSearchByCode = { code -> viewModel.openBusinessByCode(code, switchToBook = true) },
      onDismiss = { showBusinessSwitcher = false },
    )
  }
}

@Composable
private fun SegmentedTabButton(
  label: String,
  selected: Boolean,
  activeColor: Color,
  inactiveColor: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(999.dp))
      .background(if (selected) activeColor else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
      color = if (selected) Color.White else inactiveColor,
    )
  }
}
