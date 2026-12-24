package com.example.ui.screens.templates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusySlot
import com.example.ui.BookingFormState
import com.example.ui.UiState
import com.example.util.SlotCalculator

enum class BookingSubTab(val label: String) {
  HOME("Home"),
  CATALOG("Services"),
  BOOK("Book"),
  PROFILE("Profile"),
}

@Composable
fun StyledBookingExperience(
  business: Business,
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
  val spec = rememberTemplateSpec(business.businessType)
  val p = spec.palette

  var activeSubTab by remember(business.id) { mutableStateOf(BookingSubTab.HOME) }
  var searchQuery by remember(business.id) { mutableStateOf("") }
  var selectedCategory by remember(business.id) { mutableStateOf("All") }
  val scrollState = rememberScrollState()

  LaunchedEffect(activeSubTab) {
    scrollState.scrollTo(0)
  }

  val allBookings = (customerBookingsState as? UiState.Success)?.data.orEmpty()
  val today = remember { SlotCalculator.todayYmd() }
  val bizBookings = remember(allBookings, business.id) {
    allBookings.filter { it.businessId == business.id }
  }
  val upcomingBookings = remember(bizBookings, today) {
    bizBookings
      .filter { it.date >= today && BookingStatus.fromWire(it.status) == BookingStatus.BOOKED }
      .sortedBy { "${it.date} ${it.time}" }
  }
  val completedCount = remember(bizBookings) {
    bizBookings.count { BookingStatus.fromWire(it.status) == BookingStatus.DONE }
  }
  val nextBooking = upcomingBookings.firstOrNull()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(colors = listOf(p.bgTop, p.bgBottom))
      ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp)
        .padding(top = 8.dp, bottom = 96.dp),
    ) {
      val doneBooking = form.completedBooking
      if (doneBooking != null) {
        TemplateConfirmationView(
          business = business,
          spec = spec,
          doneBooking = doneBooking,
          onBookAnother = {
            onBookAnother()
            activeSubTab = BookingSubTab.BOOK
          },
          onShowMessage = onShowMessage,
        )
      } else {
        when (activeSubTab) {
          BookingSubTab.HOME -> TemplateHomeTab(
            business = business,
            spec = spec,
            nextBooking = nextBooking,
            upcomingCount = upcomingBookings.size,
            completedCount = completedCount,
            onNavigateTab = { activeSubTab = it },
            onOpenSwitcher = onOpenBusinessSwitcher,
            onShowMessage = onShowMessage,
          )
          BookingSubTab.CATALOG -> TemplateCatalogTab(
            business = business,
            spec = spec,
            searchQuery = searchQuery,
            selectedCategory = selectedCategory,
            onSearchChange = { searchQuery = it },
            onSelectCategory = { selectedCategory = it },
            onBack = { activeSubTab = BookingSubTab.HOME },
            onChooseService = { svcId ->
              onSelectService(svcId)
              activeSubTab = BookingSubTab.BOOK
            },
          )
          BookingSubTab.BOOK -> TemplateBookTab(
            business = business,
            spec = spec,
            busySlots = busySlots,
            form = form,
            onBack = { activeSubTab = BookingSubTab.HOME },
            onChangeServiceClick = { activeSubTab = BookingSubTab.CATALOG },
            onSelectStaff = onSelectStaff,
            onSelectDate = onSelectDate,
            onSelectTime = onSelectTime,
            onNameChange = onNameChange,
            onPhoneChange = onPhoneChange,
            onNotesChange = onNotesChange,
            onSubmitBooking = onSubmitBooking,
          )
          BookingSubTab.PROFILE -> TemplateProfileTab(
            business = business,
            spec = spec,
            customerBookingsState = customerBookingsState,
            lookupPhone = form.lookupPhone,
            onLookupPhoneChange = onLookupPhoneChange,
            onCancelMyBooking = onCancelMyBooking,
            onOpenBusinessSwitcher = onOpenBusinessSwitcher,
            onSwitchToOwnerSetup = onSwitchToOwnerSetup,
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }

    // Floating rounded white Bottom Navigation Bar matching the mockup
    Surface(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      shape = RoundedCornerShape(26.dp),
      color = p.surface,
      shadowElevation = 6.dp,
      border = BorderStroke(1.dp, p.line),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val tabs = listOf(
          BookingSubTab.HOME to "Home",
          BookingSubTab.CATALOG to spec.catalogTitle,
          BookingSubTab.BOOK to "Book",
          BookingSubTab.PROFILE to "Profile",
        )
        tabs.forEach { (tab, label) ->
          val isSelected = activeSubTab == tab && form.completedBooking == null
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(18.dp))
              .background(if (isSelected) p.surfaceTint else Color.Transparent)
              .clickable {
                if (form.completedBooking != null) onBookAnother()
                activeSubTab = tab
              }
              .minimumInteractiveComponentSize()
              .padding(vertical = 8.dp, horizontal = 4.dp)
              .testTag("subtab_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            when (tab) {
              BookingSubTab.HOME -> Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = label,
                tint = if (isSelected) p.primaryDeep else p.mute,
                modifier = Modifier.size(21.dp),
              )
              BookingSubTab.CATALOG -> Icon(
                painter = painterResource(spec.brandIconRes),
                contentDescription = label,
                tint = if (isSelected) p.primaryDeep else p.mute,
                modifier = Modifier.size(20.dp),
              )
              BookingSubTab.BOOK -> Icon(
                imageVector = Icons.Rounded.DateRange,
                contentDescription = label,
                tint = if (isSelected) p.primaryDeep else p.mute,
                modifier = Modifier.size(20.dp),
              )
              BookingSubTab.PROFILE -> Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = label,
                tint = if (isSelected) p.primaryDeep else p.mute,
                modifier = Modifier.size(21.dp),
              )
            }
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) p.primaryDeep else p.mute,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}
