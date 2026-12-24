package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookingStatus
import com.example.data.model.Business
import com.example.data.model.BusinessPreset
import com.example.ui.theme.EmeraldOkLight
import com.example.ui.theme.SunAmberLight
import com.example.ui.theme.SunOnContainerLight

@Composable
fun SectionLabel(
  text: String,
  modifier: Modifier = Modifier,
) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier.padding(top = 18.dp, bottom = 8.dp),
  )
}

@Composable
fun DashedEmptyCard(
  painter: Painter,
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        painter = painter,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(28.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun StatusBadge(
  status: BookingStatus,
  modifier: Modifier = Modifier,
) {
  val (bgColor, fgColor) = when (status) {
    BookingStatus.BOOKED -> MaterialTheme.colorScheme.outlineVariant to MaterialTheme.colorScheme.onSurface
    BookingStatus.DONE -> EmeraldOkLight to Color.White
    BookingStatus.NOSHOW -> SunAmberLight to SunOnContainerLight
    BookingStatus.CANCELLED -> MaterialTheme.colorScheme.secondary to Color.White
  }
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(bgColor)
      .padding(horizontal = 10.dp, vertical = 4.dp),
  ) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelMedium,
      color = fgColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessSwitcherSheet(
  businesses: List<Business>,
  selectedBusinessId: String?,
  onSelectBusiness: (Business) -> Unit,
  onSearchByCode: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var codeInput by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Find a business",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Enter a booking code from a salon's WhatsApp bio, or choose a listed business below.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = codeInput,
          onValueChange = { codeInput = it.uppercase() },
          label = { Text("Booking code") },
          placeholder = { Text("e.g. SALO4A1B") },
          singleLine = true,
          leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_qr_code), contentDescription = null)
          },
          modifier = Modifier
            .weight(1f)
            .testTag("booking_code_input"),
        )
        Button(
          onClick = {
            if (codeInput.trim().length >= 4) {
              onSearchByCode(codeInput.trim())
              onDismiss()
            }
          },
          enabled = codeInput.trim().length >= 4,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .height(54.dp)
            .testTag("find_code_button"),
        ) {
          Text("Open")
        }
      }

      if (businesses.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Available businesses",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(businesses, key = { it.id }) { biz ->
            val isSelected = biz.id == selectedBusinessId
            val preset = BusinessPreset.fromKey(biz.businessType)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(
                  if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.background
                )
                .border(
                  width = 1.5.dp,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                  shape = MaterialTheme.shapes.medium,
                )
                .clickable {
                  onSelectBusiness(biz)
                  onDismiss()
                }
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_storefront),
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                  Text(
                    text = biz.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${preset.displayName} · ${biz.services.size} services",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Text(
                text = biz.bookingCode,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}
