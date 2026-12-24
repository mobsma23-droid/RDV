package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusySlot
import com.example.ui.BookingFormState
import com.example.ui.UiState
import com.example.ui.components.DashedEmptyCard
import com.example.ui.screens.templates.StyledBookingExperience
import com.example.ui.screens.templates.rememberTemplatePalette
import com.example.util.SlotCalculator
import com.example.util.WhatsappHelper

@Composable
fun BookScreen(
  business: Business?,
  businessesState: UiState<List<Business>>,
  busySlots: List<BusySlot>,
  customerBookingsState: UiState<List<Booking>>,
  form: BookingFormState,
  onOpenBusinessSwitcher: () -> Unit,
  onSwitchToOwnerSetup: () -> Unit,
  onSelectService: (String) -> Unit,
  onSelectStaff: (String) -> Unit,
  onSelectDate: (String) -> Unit,
  onSelectTime: (String) -> Unit,
  onNameChange: (String) -> Unit,
  onPhoneChange: (String) -> Unit,
  onNotesChange: (String) -> Unit,
  onLookupPhoneChange: (String) -> Unit,
  onSubmitBooking: () -> Unit,
  onBookAnother: () -> Unit,
  onCancelMyBooking: (Booking) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  if (business != null) {
    StyledBookingExperience(
      business = business,
      busySlots = busySlots,
      customerBookingsState = customerBookingsState,
      form = form,
      onOpenBusinessSwitcher = onOpenBusinessSwitcher,
      onSwitchToOwnerSetup = onSwitchToOwnerSetup,
      onSelectService = onSelectService,
      onSelectStaff = onSelectStaff,
      onSelectDate = onSelectDate,
      onSelectTime = onSelectTime,
      onNameChange = onNameChange,
      onPhoneChange = onPhoneChange,
      onNotesChange = onNotesChange,
      onLookupPhoneChange = onLookupPhoneChange,
      onSubmitBooking = onSubmitBooking,
      onBookAnother = onBookAnother,
      onCancelMyBooking = onCancelMyBooking,
      onShowMessage = onShowMessage,
    )
    return
  }

  val p = rememberTemplatePalette("clinic")
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom))),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (businessesState is UiState.Loading) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = p.primary)
        }
        return@Column
      }

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = p.surface),
        border = BorderStroke(1.dp, p.line),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          DashedEmptyCard(
            painter = painterResource(R.drawable.ic_storefront),
            title = "No booking page selected yet",
            subtitle = "Open a salon, clinic, guesthouse, or restaurant using its booking code, or create your own in the Owner tab.",
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onOpenBusinessSwitcher,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("enter_code_empty_button"),
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.2.dp, p.line),
            ) {
              Text("Enter code", color = p.ink)
            }
            Button(
              onClick = onSwitchToOwnerSetup,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("launch_business_empty_button"),
              shape = RoundedCornerShape(999.dp),
              colors = ButtonDefaults.buttonColors(containerColor = p.primary, contentColor = Color.White),
            ) {
              Text("Create page")
            }
          }
        }
      }

      Text(
        text = "Already booked?",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = p.ink,
      )
      OutlinedTextField(
        value = form.lookupPhone,
        onValueChange = onLookupPhoneChange,
        label = { Text("Filter by WhatsApp number (optional)") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.mute) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = p.surface,
          unfocusedContainerColor = p.surface,
          focusedBorderColor = p.primary,
          unfocusedBorderColor = p.line,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("lookup_phone_input"),
      )

      when (customerBookingsState) {
        is UiState.Loading -> CircularProgressIndicator(color = p.primary, modifier = Modifier.size(24.dp))
        is UiState.Error -> Text(customerBookingsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        is UiState.Success -> {
          val today = SlotCalculator.todayYmd()
          val filterNorm = WhatsappHelper.normalizePhone(form.lookupPhone)
          val upcoming = customerBookingsState.data.filter { bk ->
            bk.date >= today &&
              BookingStatus.fromWire(bk.status) == BookingStatus.BOOKED &&
              (filterNorm.isBlank() || WhatsappHelper.normalizePhone(bk.customerPhone).contains(filterNorm))
          }
          if (upcoming.isEmpty()) {
            DashedEmptyCard(
              painter = rememberVectorPainter(Icons.Rounded.DateRange),
              title = "No upcoming bookings",
              subtitle = "Your future appointments appear here automatically.",
            )
          } else {
            upcoming.forEach { bk ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = p.surface),
                border = BorderStroke(1.dp, p.line),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "${SlotCalculator.formatDayFull(bk.date)}, ${bk.time}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = p.ink,
                  )
                  Text(
                    text = "${bk.serviceName} · ${bk.businessName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.ink,
                  )
                  Text("with ${bk.staffName}", style = MaterialTheme.typography.bodySmall, color = p.mute)
                  Spacer(modifier = Modifier.height(6.dp))
                  OutlinedButton(
                    onClick = { onCancelMyBooking(bk) },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, p.line),
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("cancel_my_booking_${bk.id}"),
                  ) {
                    Text(stringResource(R.string.cancel_this_booking), color = MaterialTheme.colorScheme.error)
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
