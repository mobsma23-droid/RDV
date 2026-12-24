package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MessageDeliveryStatus
import com.example.ui.theme.EmeraldOkLight
import com.example.ui.theme.SunAmberLight
import com.example.ui.theme.SunOnContainerLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeliveryStatusPill(
  prefix: String,
  status: MessageDeliveryStatus,
  modifier: Modifier = Modifier,
) {
  val (bg, fg) = when (status) {
    MessageDeliveryStatus.SENT -> EmeraldOkLight.copy(alpha = 0.16f) to EmeraldOkLight
    MessageDeliveryStatus.SCHEDULED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    MessageDeliveryStatus.PENDING -> MaterialTheme.colorScheme.outlineVariant to MaterialTheme.colorScheme.onSurfaceVariant
    MessageDeliveryStatus.NOT_CONFIGURED -> SunAmberLight.copy(alpha = 0.25f) to SunOnContainerLight
    MessageDeliveryStatus.FAILED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    MessageDeliveryStatus.CANCELLED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = bg,
  ) {
    Text(
      text = "$prefix: ${status.label}",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun AutomatedWhatsAppStatusBanner(
  isCloudConfigured: Boolean,
  modifier: Modifier = Modifier,
) {
  val bg = if (isCloudConfigured) {
    EmeraldOkLight.copy(alpha = 0.14f)
  } else {
    SunAmberLight.copy(alpha = 0.22f)
  }
  val fg = if (isCloudConfigured) EmeraldOkLight else SunOnContainerLight
  val icon = if (isCloudConfigured) Icons.Rounded.Check else Icons.Rounded.Info
  val title = if (isCloudConfigured) {
    "WhatsApp Cloud API connected"
  } else {
    "WhatsApp Cloud API awaiting credentials"
  }
  val subtitle = if (isCloudConfigured) {
    "Confirmations send immediately when booked and reminders trigger automatically before each appointment."
  } else {
    "Add WHATSAPP_CLOUD_API_TOKEN and WHATSAPP_PHONE_NUMBER_ID in AI Studio Secrets for silent auto-sending. Until then, scheduled reminders alert you with a 1-tap WhatsApp action."
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = bg),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier
          .size(20.dp)
          .padding(top = 2.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun AutomatedWhatsAppSettingsSection(
  isCloudConfigured: Boolean,
  autoConfirm: Boolean,
  onAutoConfirmChange: (Boolean) -> Unit,
  autoReminder: Boolean,
  onAutoReminderChange: (Boolean) -> Unit,
  leadHours: Long,
  onLeadHoursChange: (Long) -> Unit,
  confirmTemplate: String,
  onConfirmTemplateChange: (String) -> Unit,
  reminderTemplate: String,
  onReminderTemplateChange: (String) -> Unit,
  languageCode: String,
  onLanguageCodeChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val leadOptions = listOf(1L, 2L, 6L, 12L, 24L, 48L)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    AutomatedWhatsAppStatusBanner(isCloudConfigured = isCloudConfigured)

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Auto-send confirmation", style = MaterialTheme.typography.bodyLarge)
        Text(
          text = "Send WhatsApp confirmation immediately after booking.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = autoConfirm,
        onCheckedChange = onAutoConfirmChange,
        modifier = Modifier.testTag("settings_auto_confirm"),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Auto-schedule reminders", style = MaterialTheme.typography.bodyLarge)
        Text(
          text = "Trigger a WhatsApp reminder before each appointment.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = autoReminder,
        onCheckedChange = onAutoReminderChange,
        modifier = Modifier.testTag("settings_auto_reminder"),
      )
    }

    if (autoReminder) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Send reminder before appointment",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          leadOptions.forEach { hours ->
            val selected = leadHours == hours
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
                .clickable { onLeadHoursChange(hours) }
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("lead_hours_$hours"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${hours}h",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    OutlinedTextField(
      value = confirmTemplate,
      onValueChange = onConfirmTemplateChange,
      label = { Text("Confirmation template name (optional)") },
      placeholder = { Text("e.g. booking_confirmation") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_template_confirm"),
    )
    OutlinedTextField(
      value = reminderTemplate,
      onValueChange = onReminderTemplateChange,
      label = { Text("Reminder template name (optional)") },
      placeholder = { Text("e.g. appointment_reminder") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_template_reminder"),
    )
    OutlinedTextField(
      value = languageCode,
      onValueChange = onLanguageCodeChange,
      label = { Text("Template language code") },
      placeholder = { Text("en_US") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_template_lang"),
    )
  }
}

fun formatScheduledTime(epochMillis: Long): String {
  if (epochMillis <= 0L) return ""
  return try {
    SimpleDateFormat("EEE d MMM, HH:mm", Locale.ENGLISH).format(Date(epochMillis))
  } catch (_: Exception) {
    ""
  }
}
