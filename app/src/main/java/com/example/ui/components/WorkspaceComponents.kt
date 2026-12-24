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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Business
import com.example.data.model.BusinessPreset

@Composable
fun AdminWorkspaceCard(
  userId: String,
  displayName: String,
  email: String,
  businessCount: Int,
  onSwitchAccount: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shortId = remember(userId) { userId.take(8).uppercase() }
  val titleLabel = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Admin" } }
  val subtitleLabel = email.trim().ifBlank { "Signed-in admin account" }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = titleLabel.take(1).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = titleLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = subtitleLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        OutlinedButton(
          onClick = onSwitchAccount,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("switch_admin_account_button"),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_logout),
            contentDescription = stringResource(R.string.switch_account),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.switch_account))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = "${stringResource(R.string.private_workspace)} · $shortId",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        Text(
          text = if (businessCount == 1) "1 business" else "$businessCount businesses",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun OwnerBusinessSelectorRow(
  businesses: List<Business>,
  selectedBusinessId: String?,
  onSelectBusiness: (String) -> Unit,
  onAddBusinessClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    businesses.forEach { biz ->
      val selected = biz.id == selectedBusinessId
      Box(
        modifier = Modifier
          .clip(MaterialTheme.shapes.small)
          .background(
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
          )
          .border(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            shape = MaterialTheme.shapes.small,
          )
          .clickable { onSelectBusiness(biz.id) }
          .minimumInteractiveComponentSize()
          .padding(horizontal = 14.dp, vertical = 8.dp)
          .testTag("owner_business_chip_${biz.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = biz.name,
          style = MaterialTheme.typography.labelLarge,
          color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    OutlinedButton(
      onClick = onAddBusinessClick,
      shape = MaterialTheme.shapes.small,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("owner_add_business_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(R.string.add_business),
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.size(4.dp))
      Text(stringResource(R.string.add_business))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBusinessSheet(
  isBusy: Boolean,
  onCreateBusiness: (BusinessPreset, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedPreset by remember { mutableStateOf(BusinessPreset.SALON) }
  var name by remember(selectedPreset) { mutableStateOf(selectedPreset.defaultBusinessName) }
  var phone by remember { mutableStateOf("57000000") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Create another booking page",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "This business will be saved privately under your signed-in admin workspace with its own booking code.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      BusinessPreset.entries.forEach { preset ->
        val selected = selectedPreset == preset
        val presetPalette = com.example.ui.screens.templates.rememberTemplatePalette(preset.key)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) presetPalette.surfaceTint else MaterialTheme.colorScheme.surface)
            .border(
              width = if (selected) 2.dp else 1.dp,
              color = if (selected) presetPalette.primary else presetPalette.line,
              shape = RoundedCornerShape(18.dp),
            )
            .clickable { selectedPreset = preset }
            .minimumInteractiveComponentSize()
            .padding(12.dp)
            .testTag("sheet_preset_${preset.key}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(presetPalette.surfaceTint),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(com.example.ui.screens.templates.presetIconRes(preset)),
              contentDescription = null,
              tint = presetPalette.primaryDeep,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = preset.displayName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${preset.defaultServices.size} starter services · ${preset.defaultStaff.size} ${preset.staffLabel.lowercase()}s",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Business name") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("sheet_business_name"),
        shape = MaterialTheme.shapes.small,
      )
      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Business WhatsApp number") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("sheet_business_phone"),
        shape = MaterialTheme.shapes.small,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = { onCreateBusiness(selectedPreset, name, phone) },
        enabled = name.trim().isNotEmpty() && !isBusy,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("sheet_create_business_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
      ) {
        if (isBusy) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onSecondary,
            strokeWidth = 2.dp,
          )
        } else {
          Text("Create booking page", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
