package com.example.ui.screens.templates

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.MessageDeliveryStatus
import com.example.ui.BookingFormState
import com.example.ui.UiState
import com.example.ui.components.DashedEmptyCard
import com.example.ui.components.DeliveryStatusPill
import com.example.ui.components.formatScheduledTime
import com.example.ui.theme.EmeraldOkLight
import com.example.ui.theme.WhatsAppGreen
import com.example.util.SlotCalculator
import com.example.util.WhatsappHelper

@Composable
internal fun TemplateHomeTab(
  business: Business,
  spec: TemplateThemeSpec,
  nextBooking: Booking?,
  upcomingCount: Int,
  completedCount: Int,
  onNavigateTab: (BookingSubTab) -> Unit,
  onOpenSwitcher: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val p = spec.palette
  val greetingName = remember(business.name) {
    business.name.split(" ").firstOrNull().orEmpty().ifBlank { "Welcome" }
  }
  val scorePercent = remember(upcomingCount, completedCount) {
    val raw = 76 + (upcomingCount * 5) + (completedCount * 4)
    raw.coerceIn(72, 98)
  }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Greeting Header matching mockup Screen 2
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Welcome to",
          style = MaterialTheme.typography.bodyMedium,
          color = p.mute,
        )
        Text(
          text = business.name,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = p.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onNavigateTab(BookingSubTab.PROFILE) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = "Appointments & reminders",
            tint = p.ink,
            modifier = Modifier.size(22.dp),
          )
        }
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(p.primary, p.primaryDeep))
            )
            .clickable { onOpenSwitcher() }
            .testTag("switch_business_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = greetingName.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
        }
      }
    }

    // Pill search shortcut bar + booking code badge
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(p.surface)
        .border(1.dp, p.line, RoundedCornerShape(18.dp))
        .clickable { onNavigateTab(BookingSubTab.CATALOG) }
        .minimumInteractiveComponentSize()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = p.mute,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = spec.searchHint,
          style = MaterialTheme.typography.bodyMedium,
          color = p.mute,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = p.surfaceTint,
      ) {
        Text(
          text = business.bookingCode,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = p.primaryDeep,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
      }
    }

    // Vibrant gradient Hero Card with custom Canvas illustration
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(p.primaryGlow, p.primary, p.primaryDeep),
          )
        )
        .clickable { onNavigateTab(BookingSubTab.BOOK) }
        .padding(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = if (nextBooking != null) "Your Next Appointment" else spec.heroBadgeText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f),
            fontWeight = FontWeight.Medium,
          )
          Text(
            text = nextBooking?.staffName ?: spec.heroFallbackTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (nextBooking != null) {
              "${nextBooking.serviceName}\n${SlotCalculator.formatDayShort(nextBooking.date)} · ${nextBooking.time}"
            } else {
              spec.heroFallbackSubtitle
            },
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color.White,
              modifier = Modifier
                .clickable { onNavigateTab(BookingSubTab.BOOK) }
                .testTag("hero_book_cta"),
            ) {
              Text(
                text = if (nextBooking != null) "Reschedule" else spec.heroCtaLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = p.primaryDeep,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              )
            }
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.24f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
        Spacer(modifier = Modifier.size(8.dp))
        TemplateHeroIllustration(
          businessType = spec.businessType,
          modifier = Modifier.size(116.dp),
        )
      }
    }

    // Quick Actions Section (4 rounded pastel tiles)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Quick Actions",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = p.ink,
      )
      Text(
        text = "See All",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = p.primaryDeep,
        modifier = Modifier
          .clickable { onNavigateTab(BookingSubTab.CATALOG) }
          .padding(horizontal = 6.dp, vertical = 4.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      QuickActionTile(
        label = spec.quickBookLabel,
        bgColor = p.surfaceTint,
        tint = p.primaryDeep,
        iconVector = Icons.Rounded.DateRange,
        iconRes = null,
        onClick = { onNavigateTab(BookingSubTab.BOOK) },
        modifier = Modifier.weight(1f),
      )
      QuickActionTile(
        label = spec.quickStaffLabel,
        bgColor = p.accent3Bg,
        tint = p.accent3,
        iconVector = Icons.Rounded.Person,
        iconRes = null,
        onClick = { onNavigateTab(BookingSubTab.BOOK) },
        modifier = Modifier.weight(1f),
      )
      QuickActionTile(
        label = spec.quickCatalogLabel,
        bgColor = p.accent2Bg,
        tint = p.accent2,
        iconVector = null,
        iconRes = spec.brandIconRes,
        onClick = { onNavigateTab(BookingSubTab.CATALOG) },
        modifier = Modifier.weight(1f),
      )
      QuickActionTile(
        label = spec.quickContactLabel,
        bgColor = p.accent1Bg,
        tint = p.accent1,
        iconVector = null,
        iconRes = spec.quickContactIconRes,
        onClick = {
          val launched = WhatsappHelper.openWhatsApp(
            context = context,
            rawPhone = business.whatsappNumber,
            message = spec.contactWhatsAppMessage,
          )
          if (!launched) {
            onShowMessage("WhatsApp is unavailable on this device.")
          }
        },
        modifier = Modifier.weight(1f),
      )
    }

    // Score Ring Card matching mockup Screen 2
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = p.surface),
      border = BorderStroke(1.dp, p.line),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = spec.scoreTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = p.ink,
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = p.surfaceTint,
          ) {
            Text(
              text = if (business.closedSun) "Sun closed" else "Open daily",
              style = MaterialTheme.typography.labelSmall,
              color = p.primaryDeep,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          TemplateScoreRing(percent = scorePercent, palette = p)
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = spec.scoreGreatLabel,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = p.ink,
            )
            Text(
              text = spec.scoreTipLabel,
              style = MaterialTheme.typography.bodySmall,
              color = p.mute,
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MiniStatPill(
            value = upcomingCount.toString(),
            label = spec.stat1Label,
            palette = p,
            modifier = Modifier.weight(1f),
          )
          MiniStatPill(
            value = completedCount.toString(),
            label = spec.stat2Label,
            palette = p,
            modifier = Modifier.weight(1f),
          )
          MiniStatPill(
            value = business.staff.size.toString(),
            label = spec.stat3Label,
            palette = p,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    if (business.depositNote.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = p.accent2Bg,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = business.depositNote,
          style = MaterialTheme.typography.bodySmall,
          color = p.ink,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  bgColor: Color,
  tint: Color,
  iconVector: ImageVector?,
  iconRes: Int?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(bgColor)
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(vertical = 12.dp, horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (iconVector != null) {
      Icon(
        imageVector = iconVector,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
    } else if (iconRes != null) {
      Icon(
        painter = painterResource(iconRes),
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      maxLines = 2,
      lineHeight = MaterialTheme.typography.labelSmall.lineHeight,
    )
  }
}

@Composable
private fun MiniStatPill(
  value: String,
  label: String,
  palette: TemplatePalette,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(palette.surfaceTint.copy(alpha = 0.6f))
      .padding(vertical = 8.dp, horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = palette.ink,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = palette.mute,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
internal fun TemplateCatalogTab(
  business: Business,
  spec: TemplateThemeSpec,
  searchQuery: String,
  selectedCategory: String,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onBack: () -> Unit,
  onChooseService: (String) -> Unit,
) {
  val p = spec.palette
  val filtered = remember(business.services, searchQuery, selectedCategory, spec.businessType) {
    business.services.filter { svc ->
      val meta = serviceMetaFor(spec.businessType, svc.name)
      val matchesCat = selectedCategory == "All" || meta.category == selectedCategory
      val matchesQuery = searchQuery.isBlank() ||
        svc.name.contains(searchQuery, ignoreCase = true) ||
        meta.subtitle.contains(searchQuery, ignoreCase = true)
      matchesCat && matchesQuery
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = p.ink,
        )
      }
      Text(
        text = spec.catalogTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = p.ink,
      )
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchChange,
      placeholder = { Text(spec.searchHint, color = p.mute) },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.mute) },
      singleLine = true,
      shape = RoundedCornerShape(18.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = p.surface,
        unfocusedContainerColor = p.surface,
        focusedBorderColor = p.primary,
        unfocusedBorderColor = p.line,
        focusedTextColor = p.ink,
        unfocusedTextColor = p.ink,
      ),
      modifier = Modifier.fillMaxWidth(),
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      spec.categories.forEach { cat ->
        val selected = cat == selectedCategory
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.primary else p.surface)
            .border(1.dp, if (selected) p.primary else p.line, RoundedCornerShape(999.dp))
            .clickable { onSelectCategory(cat) }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = cat,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else p.ink,
          )
        }
      }
    }

    if (filtered.isEmpty()) {
      DashedEmptyCard(
        painter = painterResource(spec.brandIconRes),
        title = "No matching options",
        subtitle = "Try clearing your search or choosing All.",
      )
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        filtered.forEach { svc ->
          val meta = serviceMetaFor(spec.businessType, svc.name)
          val (iconTint, iconBg) = p.tintFor(meta.tintKey)
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onChooseService(svc.id) }
              .testTag("service_row_${svc.id}"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = p.surface),
            border = BorderStroke(1.dp, p.line),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(62.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .background(iconBg),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  painter = painterResource(meta.iconRes),
                  contentDescription = null,
                  tint = iconTint,
                  modifier = Modifier.size(30.dp),
                )
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = svc.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = p.ink,
                )
                Text(
                  text = meta.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = p.mute,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val priceLabel = if (svc.price > 0L) "Rs ${svc.price}" else "Free reservation"
                Text(
                  text = "$priceLabel · ${svc.durationMin} min",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.ExtraBold,
                  color = p.primaryDeep,
                )
              }
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(p.primary),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = "Book ${svc.name}",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun TemplateBookTab(
  business: Business,
  spec: TemplateThemeSpec,
  busySlots: List<com.example.data.model.BusySlot>,
  form: BookingFormState,
  onBack: () -> Unit,
  onChangeServiceClick: () -> Unit,
  onSelectStaff: (String) -> Unit,
  onSelectDate: (String) -> Unit,
  onSelectTime: (String) -> Unit,
  onNameChange: (String) -> Unit,
  onPhoneChange: (String) -> Unit,
  onNotesChange: (String) -> Unit,
  onSubmitBooking: () -> Unit,
) {
  val p = spec.palette
  val days = remember { SlotCalculator.next14Days() }
  val allowedDates = remember(days) { days.toSet() }
  val selectedService = business.services.firstOrNull { it.id == form.selectedServiceId }
    ?: business.services.firstOrNull()
  val isClosedSunday = business.closedSun && SlotCalculator.isSunday(form.selectedDate)
  val availableSlots = remember(business, selectedService, form.selectedStaffId, form.selectedDate, busySlots) {
    SlotCalculator.availableTimeSlots(
      business = business,
      service = selectedService,
      preferredStaffId = form.selectedStaffId,
      date = form.selectedDate,
      busySlots = busySlots,
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = p.ink,
        )
      }
      Text(
        text = spec.bookTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = p.ink,
      )
    }

    // Selected service summary pill card
    if (selectedService != null) {
      val meta = serviceMetaFor(spec.businessType, selectedService.name)
      val (tint, bg) = p.tintFor(meta.tintKey)
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onChangeServiceClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = p.surface),
        border = BorderStroke(1.dp, p.line),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(bg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(meta.iconRes),
              contentDescription = null,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = selectedService.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = p.ink,
            )
            val pricePart = if (selectedService.price > 0L) " · Rs ${selectedService.price}" else ""
            Text(
              text = "${selectedService.durationMin} min$pricePart",
              style = MaterialTheme.typography.bodySmall,
              color = p.mute,
            )
          }
          Text(
            text = "Change",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = p.primaryDeep,
          )
        }
      }
    }

    // 7-column Monthly Calendar Card matching Mockup Screen 4
    TemplateCalendarCard(
      selectedDate = form.selectedDate,
      allowedDates = allowedDates,
      closedSundays = business.closedSun,
      palette = p,
      onSelectDate = onSelectDate,
    )

    // 3-column Available Time Pill Grid
    Text(
      text = "Available Time",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )
    when {
      selectedService == null -> DashedEmptyCard(
        painter = rememberVectorPainter(Icons.Rounded.DateRange),
        title = "Choose a service first",
      )
      isClosedSunday -> DashedEmptyCard(
        painter = painterResource(R.drawable.ic_event_busy),
        title = "Closed on Sundays",
        subtitle = "Pick another open day on the calendar.",
      )
      availableSlots.isEmpty() -> DashedEmptyCard(
        painter = painterResource(R.drawable.ic_event_busy),
        title = "Fully booked that day",
        subtitle = "Try another day or choose Anyone below.",
      )
      else -> TemplateTimeGrid(
        slots = availableSlots,
        selectedTime = form.selectedTime,
        palette = p,
        onSelectTime = onSelectTime,
      )
    }

    // Staff / Dentist / Host / Table selector card + horizontal pills
    Text(
      text = spec.staffSectionTitle,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )
    val selectedStaffName = if (form.selectedStaffId == "any") {
      "Anyone available"
    } else {
      business.staff.firstOrNull { it.id == form.selectedStaffId }?.name ?: "Anyone available"
    }
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = p.surface),
      border = BorderStroke(1.dp, p.line),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(p.surfaceTint),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = selectedStaffName.take(1).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = p.primaryDeep,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = selectedStaffName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = p.ink,
            )
            Text(
              text = "${business.name} · Live schedule",
              style = MaterialTheme.typography.bodySmall,
              color = p.mute,
            )
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StaffPillChip(
            label = "Anyone",
            selected = form.selectedStaffId == "any",
            palette = p,
            onClick = { onSelectStaff("any") },
            testTag = "staff_chip_any",
          )
          business.staff.forEach { member ->
            StaffPillChip(
              label = member.name,
              selected = form.selectedStaffId == member.id,
              palette = p,
              onClick = { onSelectStaff(member.id) },
              testTag = "staff_chip_${member.id}",
            )
          }
        }
      }
    }

    // Customer details
    Text(
      text = "Your Details",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )
    OutlinedTextField(
      value = form.customerName,
      onValueChange = onNameChange,
      label = { Text("Name") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = p.surface,
        unfocusedContainerColor = p.surface,
        focusedBorderColor = p.primary,
        unfocusedBorderColor = p.line,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("customer_name_input"),
    )
    OutlinedTextField(
      value = form.customerPhone,
      onValueChange = onPhoneChange,
      label = { Text("WhatsApp number") },
      placeholder = { Text("5xxx xxxx") },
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
        .testTag("customer_phone_input"),
    )
    OutlinedTextField(
      value = form.customerNotes,
      onValueChange = onNotesChange,
      label = { Text("Optional note (party size, preference)") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = p.surface,
        unfocusedContainerColor = p.surface,
        focusedBorderColor = p.primary,
        unfocusedBorderColor = p.line,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("customer_notes_input"),
    )

    val canBook = selectedService != null &&
      form.selectedTime != null &&
      form.customerName.trim().isNotEmpty() &&
      form.customerPhone.count { it.isDigit() } >= 6 &&
      !form.isSubmitting

    // Pill Gradient Confirm Button with white circular arrow badge
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(
          if (canBook) Brush.horizontalGradient(listOf(p.primaryGlow, p.primary, p.primaryDeep))
          else Brush.horizontalGradient(listOf(p.line, p.line))
        )
        .clickable(enabled = canBook) { onSubmitBooking() }
        .testTag("confirm_booking_button"),
      contentAlignment = Alignment.Center,
    ) {
      if (form.isSubmitting) {
        CircularProgressIndicator(
          modifier = Modifier.size(22.dp),
          color = Color.White,
          strokeWidth = 2.5.dp,
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Spacer(modifier = Modifier.size(34.dp))
          Text(
            text = spec.confirmButtonLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (canBook) Color.White else p.mute,
          )
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(if (canBook) Color.White else p.surface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = if (canBook) p.primaryDeep else p.mute,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StaffPillChip(
  label: String,
  selected: Boolean,
  palette: TemplatePalette,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(999.dp))
      .background(if (selected) palette.primary else palette.surfaceTint.copy(alpha = 0.55f))
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 14.dp, vertical = 8.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      color = if (selected) Color.White else palette.ink,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TemplateConfirmationView(
  business: Business,
  spec: TemplateThemeSpec,
  doneBooking: Booking,
  onBookAnother: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val p = spec.palette
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(EmeraldOkLight),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Check,
        contentDescription = "Booking confirmed",
        tint = Color.White,
        modifier = Modifier.size(34.dp),
      )
    }
    Text(
      text = "You're booked!",
      style = MaterialTheme.typography.headlineLarge,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = p.surface),
      border = BorderStroke(1.dp, p.line),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "${SlotCalculator.formatDayFull(doneBooking.date)}, ${doneBooking.time}",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = p.ink,
        )
        Text(
          text = "${doneBooking.serviceName} with ${doneBooking.staffName}",
          style = MaterialTheme.typography.bodyLarge,
          color = p.ink,
        )
        val pricePart = if (doneBooking.servicePrice > 0L) " · Rs ${doneBooking.servicePrice}" else ""
        Text(
          text = "${doneBooking.businessName}$pricePart",
          style = MaterialTheme.typography.bodyMedium,
          color = p.mute,
        )
        val confirmStatus = MessageDeliveryStatus.fromWire(doneBooking.confirmationStatus)
        val reminderStatus = MessageDeliveryStatus.fromWire(doneBooking.reminderStatus)
        if (confirmStatus != null || reminderStatus != null) {
          FlowRow(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (confirmStatus != null) DeliveryStatusPill("WhatsApp", confirmStatus)
            if (reminderStatus != null) DeliveryStatusPill("Reminder", reminderStatus)
          }
        }
        if (confirmStatus == MessageDeliveryStatus.SENT) {
          Text(
            text = "A WhatsApp confirmation was sent automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldOkLight,
          )
        } else if (confirmStatus == MessageDeliveryStatus.NOT_CONFIGURED && business.autoConfirmWhatsApp) {
          Text(
            text = "Automated sending isn't connected yet. Tap below to send your confirmation on WhatsApp.",
            style = MaterialTheme.typography.bodySmall,
            color = p.mute,
          )
        } else if (confirmStatus == MessageDeliveryStatus.FAILED && doneBooking.lastWhatsAppError.isNotBlank()) {
          Text(
            text = "Auto-send failed (${doneBooking.lastWhatsAppError}). You can still send it below.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
        if (reminderStatus == MessageDeliveryStatus.SCHEDULED && doneBooking.reminderScheduledFor > 0L) {
          val schedText = formatScheduledTime(doneBooking.reminderScheduledFor)
          if (schedText.isNotBlank()) {
            Text(
              text = "Reminder scheduled for $schedText",
              style = MaterialTheme.typography.bodySmall,
              color = p.primaryDeep,
            )
          }
        }
      }
    }
    Button(
      onClick = {
        val msg = WhatsappHelper.buildCustomerConfirmationMessage(business, doneBooking)
        if (!WhatsappHelper.openWhatsApp(context, business.whatsappNumber, msg)) {
          onShowMessage("WhatsApp or a browser is unavailable on this device.")
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("whatsapp_confirm_button"),
      shape = RoundedCornerShape(999.dp),
      colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
    ) {
      Text(stringResource(R.string.send_whatsapp_confirmation), style = MaterialTheme.typography.labelLarge)
    }
    OutlinedButton(
      onClick = onBookAnother,
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .testTag("book_another_button"),
      shape = RoundedCornerShape(999.dp),
      border = BorderStroke(1.2.dp, p.line),
    ) {
      Text(stringResource(R.string.book_another_time), color = p.ink)
    }
  }
}

@Composable
internal fun TemplateProfileTab(
  business: Business,
  spec: TemplateThemeSpec,
  customerBookingsState: UiState<List<Booking>>,
  lookupPhone: String,
  onLookupPhoneChange: (String) -> Unit,
  onCancelMyBooking: (Booking) -> Unit,
  onOpenBusinessSwitcher: () -> Unit,
  onSwitchToOwnerSetup: () -> Unit,
) {
  val p = spec.palette
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Text(
      text = "Profile & Bookings",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )

    // Business Profile Card matching Mockup Screen 6
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = p.surface),
      border = BorderStroke(1.dp, p.line),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(p.primaryGlow, p.primaryDeep))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(spec.brandIconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(30.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = business.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = p.ink,
          )
          Text(
            text = "Code: ${business.bookingCode} · ${business.openHour}:00–${business.closeHour}:00",
            style = MaterialTheme.typography.bodySmall,
            color = p.mute,
          )
          if (business.whatsappNumber.isNotBlank()) {
            Text(
              text = "WhatsApp: ${business.whatsappNumber}",
              style = MaterialTheme.typography.bodySmall,
              color = p.primaryDeep,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    // Menu rows matching Mockup Screen 6
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = p.surface),
      border = BorderStroke(1.dp, p.line),
    ) {
      Column {
        ProfileMenuRow(
          title = "Switch business or enter code",
          subtitle = "Currently viewing ${business.bookingCode}",
          palette = p,
          iconRes = R.drawable.ic_swap_horiz,
          iconVector = null,
          onClick = onOpenBusinessSwitcher,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(p.line),
        )
        ProfileMenuRow(
          title = "Owner dashboard",
          subtitle = "Manage bookings, team & reminders",
          palette = p,
          iconRes = null,
          iconVector = Icons.Rounded.Settings,
          onClick = onSwitchToOwnerSetup,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(p.line),
        )
        ProfileMenuRow(
          title = if (business.autoReminderWhatsApp) "WhatsApp reminders enabled" else "Manual reminders",
          subtitle = if (business.autoReminderWhatsApp) "Sent ${business.reminderLeadHours}h before appointments" else "Confirmations sent via link",
          palette = p,
          iconRes = R.drawable.ic_chat,
          iconVector = null,
          onClick = {},
        )
      }
    }

    // Upcoming Bookings lookup
    Text(
      text = "Upcoming Appointments",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = p.ink,
    )
    OutlinedTextField(
      value = lookupPhone,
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
        val filterNorm = WhatsappHelper.normalizePhone(lookupPhone)
        val upcoming = customerBookingsState.data.filter { bk ->
          bk.date >= today &&
            BookingStatus.fromWire(bk.status) == BookingStatus.BOOKED &&
            (filterNorm.isBlank() || WhatsappHelper.normalizePhone(bk.customerPhone).contains(filterNorm))
        }
        if (upcoming.isEmpty()) {
          DashedEmptyCard(
            painter = rememberVectorPainter(Icons.Rounded.DateRange),
            title = "No upcoming appointments",
            subtitle = "Your future bookings show up here automatically.",
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                  Text(
                    text = "with ${bk.staffName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.mute,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  OutlinedButton(
                    onClick = { onCancelMyBooking(bk) },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, p.line),
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("cancel_my_booking_${bk.id}"),
                  ) {
                    Text(
                      text = stringResource(R.string.cancel_this_booking),
                      color = MaterialTheme.colorScheme.error,
                    )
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
private fun ProfileMenuRow(
  title: String,
  subtitle: String,
  palette: TemplatePalette,
  iconRes: Int?,
  iconVector: ImageVector?,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(palette.surfaceTint),
      contentAlignment = Alignment.Center,
    ) {
      if (iconRes != null) {
        Icon(painter = painterResource(iconRes), contentDescription = null, tint = palette.primaryDeep, modifier = Modifier.size(18.dp))
      } else if (iconVector != null) {
        Icon(imageVector = iconVector, contentDescription = null, tint = palette.primaryDeep, modifier = Modifier.size(18.dp))
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.ink)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.mute)
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = palette.mute,
      modifier = Modifier.size(20.dp),
    )
  }
}
