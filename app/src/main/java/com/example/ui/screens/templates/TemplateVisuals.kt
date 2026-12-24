package com.example.ui.screens.templates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.util.SlotCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TemplateHeroIllustration(
  businessType: String,
  modifier: Modifier = Modifier,
) {
  when (businessType) {
    "clinic" -> DentalToothIllustration(modifier)
    "guest" -> IslandSunIllustration(modifier)
    "resto" -> DiningClocheIllustration(modifier)
    else -> SalonGemIllustration(modifier)
  }
}

@Composable
private fun DentalToothIllustration(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.44f), Color.Transparent),
        center = Offset(cx, cy),
        radius = minOf(w, h) * 0.49f,
      ),
      radius = minOf(w, h) * 0.49f,
      center = Offset(cx, cy),
    )

    drawOval(
      color = Color.White.copy(alpha = 0.58f),
      topLeft = Offset(cx - w * 0.42f, cy - h * 0.08f),
      size = Size(w * 0.84f, h * 0.24f),
      style = Stroke(width = 2.5f),
    )

    val tooth = Path().apply {
      moveTo(cx, h * 0.26f)
      cubicTo(cx - w * 0.14f, h * 0.14f, cx - w * 0.30f, h * 0.22f, cx - w * 0.26f, h * 0.44f)
      cubicTo(cx - w * 0.24f, h * 0.58f, cx - w * 0.19f, h * 0.80f, cx - w * 0.11f, h * 0.80f)
      cubicTo(cx - w * 0.05f, h * 0.80f, cx - w * 0.04f, h * 0.62f, cx, h * 0.62f)
      cubicTo(cx + w * 0.04f, h * 0.62f, cx + w * 0.05f, h * 0.80f, cx + w * 0.11f, h * 0.80f)
      cubicTo(cx + w * 0.19f, h * 0.80f, cx + w * 0.24f, h * 0.58f, cx + w * 0.26f, h * 0.44f)
      cubicTo(cx + w * 0.30f, h * 0.22f, cx + w * 0.14f, h * 0.14f, cx, h * 0.26f)
      close()
    }
    drawPath(
      path = tooth,
      brush = Brush.verticalGradient(
        colors = listOf(Color.White, Color.White.copy(alpha = 0.86f), Color.White.copy(alpha = 0.68f)),
        startY = h * 0.18f,
        endY = h * 0.82f,
      ),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.9f),
      topLeft = Offset(cx - w * 0.18f, h * 0.26f),
      size = Size(w * 0.12f, h * 0.15f),
    )
    drawSparkleDots(cx, cy, w, h)
  }
}

@Composable
private fun SalonGemIllustration(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
        center = Offset(cx, cy),
        radius = minOf(w, h) * 0.48f,
      ),
      radius = minOf(w, h) * 0.48f,
      center = Offset(cx, cy),
    )

    drawOval(
      color = Color.White.copy(alpha = 0.52f),
      topLeft = Offset(cx - w * 0.41f, cy - h * 0.04f),
      size = Size(w * 0.82f, h * 0.22f),
      style = Stroke(width = 2.4f),
    )

    // Luminous salon mirror oval + handle
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color.White, Color.White.copy(alpha = 0.78f)),
      ),
      topLeft = Offset(cx - w * 0.045f, cy + h * 0.15f),
      size = Size(w * 0.09f, h * 0.24f),
      cornerRadius = CornerRadius(12f, 12f),
    )
    drawOval(
      brush = Brush.verticalGradient(
        colors = listOf(Color.White, Color.White.copy(alpha = 0.82f), Color.White.copy(alpha = 0.65f)),
      ),
      topLeft = Offset(cx - w * 0.23f, h * 0.17f),
      size = Size(w * 0.46f, h * 0.52f),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.9f),
      topLeft = Offset(cx - w * 0.16f, h * 0.23f),
      size = Size(w * 0.32f, h * 0.40f),
      style = Stroke(width = 2.5f),
    )
    // Glossy 4-point sparkle
    val star = Path().apply {
      moveTo(cx, h * 0.29f)
      quadraticTo(cx + w * 0.02f, h * 0.39f, cx + w * 0.11f, h * 0.42f)
      quadraticTo(cx + w * 0.02f, h * 0.45f, cx, h * 0.55f)
      quadraticTo(cx - w * 0.02f, h * 0.45f, cx - w * 0.11f, h * 0.42f)
      quadraticTo(cx - w * 0.02f, h * 0.39f, cx, h * 0.29f)
      close()
    }
    drawPath(star, color = Color.White.copy(alpha = 0.95f))
    drawSparkleDots(cx, cy, w, h)
  }
}

@Composable
private fun IslandSunIllustration(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.46f), Color.Transparent),
        center = Offset(cx, cy * 0.85f),
        radius = minOf(w, h) * 0.48f,
      ),
      radius = minOf(w, h) * 0.48f,
      center = Offset(cx, cy * 0.85f),
    )

    // Sun disc
    drawCircle(
      brush = Brush.verticalGradient(
        colors = listOf(Color.White, Color.White.copy(alpha = 0.72f)),
      ),
      radius = minOf(w, h) * 0.24f,
      center = Offset(cx, h * 0.40f),
    )

    // Orbital horizon ring
    drawOval(
      color = Color.White.copy(alpha = 0.5f),
      topLeft = Offset(cx - w * 0.40f, h * 0.36f),
      size = Size(w * 0.80f, h * 0.16f),
      style = Stroke(width = 2.2f),
    )

    // Two soft lagoon wave ribbons
    val wave1 = Path().apply {
      moveTo(w * 0.12f, h * 0.62f)
      cubicTo(w * 0.32f, h * 0.50f, w * 0.60f, h * 0.72f, w * 0.88f, h * 0.58f)
      lineTo(w * 0.88f, h * 0.70f)
      cubicTo(w * 0.62f, h * 0.84f, w * 0.32f, h * 0.62f, w * 0.12f, h * 0.74f)
      close()
    }
    drawPath(wave1, color = Color.White.copy(alpha = 0.86f))

    val wave2 = Path().apply {
      moveTo(w * 0.18f, h * 0.75f)
      cubicTo(w * 0.40f, h * 0.66f, w * 0.66f, h * 0.84f, w * 0.84f, h * 0.74f)
      lineTo(w * 0.84f, h * 0.81f)
      cubicTo(w * 0.64f, h * 0.90f, w * 0.38f, h * 0.74f, w * 0.18f, h * 0.82f)
      close()
    }
    drawPath(wave2, color = Color.White.copy(alpha = 0.62f))
    drawSparkleDots(cx, cy, w, h)
  }
}

@Composable
private fun DiningClocheIllustration(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
        center = Offset(cx, cy),
        radius = minOf(w, h) * 0.48f,
      ),
      radius = minOf(w, h) * 0.48f,
      center = Offset(cx, cy),
    )

    // Top steam curls
    val steam = Stroke(width = 3f, cap = StrokeCap.Round)
    val s1 = Path().apply {
      moveTo(cx - w * 0.11f, h * 0.30f)
      cubicTo(cx - w * 0.17f, h * 0.24f, cx - w * 0.05f, h * 0.19f, cx - w * 0.10f, h * 0.13f)
    }
    val s2 = Path().apply {
      moveTo(cx + w * 0.11f, h * 0.30f)
      cubicTo(cx + w * 0.05f, h * 0.24f, cx + w * 0.17f, h * 0.19f, cx + w * 0.12f, h * 0.13f)
    }
    drawPath(s1, Color.White.copy(alpha = 0.75f), style = steam)
    drawPath(s2, Color.White.copy(alpha = 0.75f), style = steam)

    // Cloche handle knob
    drawCircle(
      color = Color.White,
      radius = minOf(w, h) * 0.065f,
      center = Offset(cx, h * 0.34f),
    )

    // Serving dome
    drawArc(
      brush = Brush.verticalGradient(
        colors = listOf(Color.White, Color.White.copy(alpha = 0.78f)),
        startY = h * 0.35f,
        endY = h * 0.70f,
      ),
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = true,
      topLeft = Offset(cx - w * 0.30f, h * 0.38f),
      size = Size(w * 0.60f, h * 0.56f),
    )

    // Platter tray base
    drawRoundRect(
      color = Color.White.copy(alpha = 0.94f),
      topLeft = Offset(cx - w * 0.38f, h * 0.66f),
      size = Size(w * 0.76f, h * 0.075f),
      cornerRadius = CornerRadius(20f, 20f),
    )
    drawSparkleDots(cx, cy, w, h)
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkleDots(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
) {
  drawCircle(Color.White.copy(alpha = 0.9f), radius = 4f, center = Offset(cx + w * 0.32f, h * 0.24f))
  drawCircle(Color.White.copy(alpha = 0.72f), radius = 3f, center = Offset(cx - w * 0.34f, h * 0.32f))
  drawCircle(Color.White.copy(alpha = 0.8f), radius = 3.5f, center = Offset(cx + w * 0.30f, cy + h * 0.22f))
}

@Composable
fun TemplateScoreRing(
  percent: Int,
  palette: TemplatePalette,
  size: Dp = 74.dp,
  modifier: Modifier = Modifier,
) {
  val clamped = percent.coerceIn(0, 100)
  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = 8.dp.toPx()
      val inset = strokePx / 2f
      val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
      drawArc(
        color = palette.surfaceTint,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      drawArc(
        brush = Brush.sweepGradient(
          colors = listOf(palette.primary, palette.primaryGlow, palette.primaryDeep, palette.primary),
        ),
        startAngle = -90f,
        sweepAngle = 360f * (clamped / 100f),
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
    Text(
      text = "$clamped%",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = palette.ink,
    )
  }
}

@Composable
fun TemplateCalendarCard(
  selectedDate: String,
  allowedDates: Set<String>,
  closedSundays: Boolean,
  palette: TemplatePalette,
  onSelectDate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var monthOffset by remember { mutableIntStateOf(0) }
  val ymdFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
  val monthTitleFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH) }

  val monthCal = remember(monthOffset) {
    Calendar.getInstance().apply {
      set(Calendar.DAY_OF_MONTH, 1)
      add(Calendar.MONTH, monthOffset)
    }
  }
  val monthLabel = remember(monthOffset) { monthTitleFormat.format(monthCal.time) }
  val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
  val firstOffset = (monthCal.get(Calendar.DAY_OF_WEEK) + 5) % 7

  val cells = remember(monthOffset, firstOffset, daysInMonth) {
    buildList<String?> {
      repeat(firstOffset) { add(null) }
      val iter = monthCal.clone() as Calendar
      for (day in 1..daysInMonth) {
        iter.set(Calendar.DAY_OF_MONTH, day)
        add(ymdFormat.format(iter.time))
      }
      while (size % 7 != 0) add(null)
    }
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = palette.surface),
    border = BorderStroke(1.dp, palette.line),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { if (monthOffset > 0) monthOffset-- },
          enabled = monthOffset > 0,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Previous month",
            tint = if (monthOffset > 0) palette.ink else palette.mute.copy(alpha = 0.35f),
          )
        }
        Text(
          text = monthLabel,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = palette.ink,
        )
        IconButton(
          onClick = { if (monthOffset < 1) monthOffset++ },
          enabled = monthOffset < 1,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Next month",
            tint = if (monthOffset < 1) palette.ink else palette.mute.copy(alpha = 0.35f),
          )
        }
      }

      val headers = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
      Row(modifier = Modifier.fillMaxWidth()) {
        headers.forEach { day ->
          Text(
            text = day,
            style = MaterialTheme.typography.labelSmall,
            color = palette.mute,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
          )
        }
      }

      cells.chunked(7).forEach { week ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          week.forEach { ymd ->
            if (ymd == null) {
              Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
            } else {
              val isBookable = ymd in allowedDates && !(closedSundays && SlotCalculator.isSunday(ymd))
              val isSelected = ymd == selectedDate
              val dayNum = ymd.takeLast(2).toIntOrNull()?.toString() ?: ""
              Box(
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
                  .padding(2.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) palette.primary else Color.Transparent)
                  .clickable(enabled = isBookable) { onSelectDate(ymd) }
                  .testTag("day_chip_$ymd"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = dayNum,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isSelected || isBookable) FontWeight.SemiBold else FontWeight.Normal,
                  color = when {
                    isSelected -> Color.White
                    isBookable -> palette.ink
                    else -> palette.mute.copy(alpha = 0.35f)
                  },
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
fun TemplateTimeGrid(
  slots: List<String>,
  selectedTime: String?,
  palette: TemplatePalette,
  onSelectTime: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    slots.chunked(3).forEach { rowSlots ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowSlots.forEach { time ->
          val isSelected = selectedTime == time
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .background(if (isSelected) palette.primary else palette.surface)
              .border(
                width = 1.dp,
                color = if (isSelected) palette.primary else palette.line,
                shape = RoundedCornerShape(14.dp),
              )
              .clickable { onSelectTime(time) }
              .minimumInteractiveComponentSize()
              .padding(vertical = 10.dp)
              .testTag("time_slot_$time"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = time,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
              color = if (isSelected) Color.White else palette.ink,
            )
          }
        }
        repeat(3 - rowSlots.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}
