package com.example.ui.screens.templates

import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.BusinessPreset
import com.example.ui.theme.DentalBgBottom
import com.example.ui.theme.DentalBgTop
import com.example.ui.theme.DentalDarkBgBottom
import com.example.ui.theme.DentalDarkBgTop
import com.example.ui.theme.DentalDarkInk
import com.example.ui.theme.DentalDarkLavender
import com.example.ui.theme.DentalDarkLine
import com.example.ui.theme.DentalDarkMute
import com.example.ui.theme.DentalDarkPeach
import com.example.ui.theme.DentalDarkSky
import com.example.ui.theme.DentalDarkSurface
import com.example.ui.theme.DentalInk
import com.example.ui.theme.DentalLavender
import com.example.ui.theme.DentalLavenderBg
import com.example.ui.theme.DentalLine
import com.example.ui.theme.DentalMute
import com.example.ui.theme.DentalPeach
import com.example.ui.theme.DentalPeachBg
import com.example.ui.theme.DentalSky
import com.example.ui.theme.DentalSkyBg
import com.example.ui.theme.DentalSurface
import com.example.ui.theme.DentalSurfaceTint
import com.example.ui.theme.DentalTeal
import com.example.ui.theme.DentalTealDeep
import com.example.ui.theme.DentalTealGlow
import com.example.ui.theme.GuestAccentCoral
import com.example.ui.theme.GuestAccentCoralBg
import com.example.ui.theme.GuestAccentLeaf
import com.example.ui.theme.GuestAccentLeafBg
import com.example.ui.theme.GuestAccentSun
import com.example.ui.theme.GuestAccentSunBg
import com.example.ui.theme.GuestBgBottom
import com.example.ui.theme.GuestBgTop
import com.example.ui.theme.GuestDarkBgBottom
import com.example.ui.theme.GuestDarkBgTop
import com.example.ui.theme.GuestDarkInk
import com.example.ui.theme.GuestDarkLine
import com.example.ui.theme.GuestDarkMute
import com.example.ui.theme.GuestDarkSurface
import com.example.ui.theme.GuestInk
import com.example.ui.theme.GuestLine
import com.example.ui.theme.GuestMute
import com.example.ui.theme.GuestPrimary
import com.example.ui.theme.GuestPrimaryDeep
import com.example.ui.theme.GuestPrimaryGlow
import com.example.ui.theme.GuestSurfaceTint
import com.example.ui.theme.RestoAccentAmber
import com.example.ui.theme.RestoAccentAmberBg
import com.example.ui.theme.RestoAccentBerry
import com.example.ui.theme.RestoAccentBerryBg
import com.example.ui.theme.RestoAccentOlive
import com.example.ui.theme.RestoAccentOliveBg
import com.example.ui.theme.RestoBgBottom
import com.example.ui.theme.RestoBgTop
import com.example.ui.theme.RestoDarkBgBottom
import com.example.ui.theme.RestoDarkBgTop
import com.example.ui.theme.RestoDarkInk
import com.example.ui.theme.RestoDarkLine
import com.example.ui.theme.RestoDarkMute
import com.example.ui.theme.RestoDarkSurface
import com.example.ui.theme.RestoInk
import com.example.ui.theme.RestoLine
import com.example.ui.theme.RestoMute
import com.example.ui.theme.RestoPrimary
import com.example.ui.theme.RestoPrimaryDeep
import com.example.ui.theme.RestoPrimaryGlow
import com.example.ui.theme.RestoSurfaceTint
import com.example.ui.theme.SalonAccentPlum
import com.example.ui.theme.SalonAccentPlumBg
import com.example.ui.theme.SalonAccentSage
import com.example.ui.theme.SalonAccentSageBg
import com.example.ui.theme.SalonAccentWarm
import com.example.ui.theme.SalonAccentWarmBg
import com.example.ui.theme.SalonBgBottom
import com.example.ui.theme.SalonBgTop
import com.example.ui.theme.SalonDarkBgBottom
import com.example.ui.theme.SalonDarkBgTop
import com.example.ui.theme.SalonDarkInk
import com.example.ui.theme.SalonDarkLine
import com.example.ui.theme.SalonDarkMute
import com.example.ui.theme.SalonDarkSurface
import com.example.ui.theme.SalonInk
import com.example.ui.theme.SalonLine
import com.example.ui.theme.SalonMute
import com.example.ui.theme.SalonPrimary
import com.example.ui.theme.SalonPrimaryDeep
import com.example.ui.theme.SalonPrimaryGlow
import com.example.ui.theme.SalonSurfaceTint

data class TemplatePalette(
  val bgTop: Color,
  val bgBottom: Color,
  val surface: Color,
  val surfaceTint: Color,
  val line: Color,
  val primary: Color,
  val primaryDeep: Color,
  val primaryGlow: Color,
  val ink: Color,
  val mute: Color,
  val accent1: Color,
  val accent1Bg: Color,
  val accent2: Color,
  val accent2Bg: Color,
  val accent3: Color,
  val accent3Bg: Color,
) {
  fun tintFor(key: String): Pair<Color, Color> = when (key) {
    "accent1" -> accent1 to accent1Bg
    "accent2" -> accent2 to accent2Bg
    "accent3" -> accent3 to accent3Bg
    else -> primary to surfaceTint
  }
}

data class TemplateThemeSpec(
  val businessType: String,
  val palette: TemplatePalette,
  @DrawableRes val brandIconRes: Int,
  val heroBadgeText: String,
  val heroFallbackTitle: String,
  val heroFallbackSubtitle: String,
  val heroCtaLabel: String,
  val catalogTitle: String,
  val searchHint: String,
  val bookTitle: String,
  val confirmButtonLabel: String,
  val staffSectionTitle: String,
  val scoreTitle: String,
  val scoreGreatLabel: String,
  val scoreTipLabel: String,
  val categories: List<String>,
  val quickBookLabel: String,
  val quickStaffLabel: String,
  val quickCatalogLabel: String,
  val quickContactLabel: String,
  @DrawableRes val quickContactIconRes: Int,
  val stat1Label: String,
  val stat2Label: String,
  val stat3Label: String,
  val contactWhatsAppMessage: String,
)

data class ServiceCardMeta(
  val category: String,
  val subtitle: String,
  @DrawableRes val iconRes: Int,
  val tintKey: String,
)

@DrawableRes
fun presetIconRes(preset: BusinessPreset): Int = when (preset) {
  BusinessPreset.CLINIC -> R.drawable.ic_tooth
  BusinessPreset.SALON -> R.drawable.ic_sparkle
  BusinessPreset.GUEST -> R.drawable.ic_island
  BusinessPreset.RESTO -> R.drawable.ic_dining
}

@Composable
fun rememberTemplatePalette(
  businessType: String,
  darkTheme: Boolean = isSystemInDarkTheme(),
): TemplatePalette {
  return when (businessType) {
    "clinic" -> if (darkTheme) {
      TemplatePalette(
        bgTop = DentalDarkBgTop,
        bgBottom = DentalDarkBgBottom,
        surface = DentalDarkSurface,
        surfaceTint = DentalTealDeep.copy(alpha = 0.28f),
        line = DentalDarkLine,
        primary = DentalTealGlow,
        primaryDeep = DentalTeal,
        primaryGlow = DentalTealGlow,
        ink = DentalDarkInk,
        mute = DentalDarkMute,
        accent1 = DentalDarkPeach,
        accent1Bg = DentalPeach.copy(alpha = 0.22f),
        accent2 = DentalDarkLavender,
        accent2Bg = DentalLavender.copy(alpha = 0.22f),
        accent3 = DentalDarkSky,
        accent3Bg = DentalSky.copy(alpha = 0.22f),
      )
    } else {
      TemplatePalette(
        bgTop = DentalBgTop,
        bgBottom = DentalBgBottom,
        surface = DentalSurface,
        surfaceTint = DentalSurfaceTint,
        line = DentalLine,
        primary = DentalTeal,
        primaryDeep = DentalTealDeep,
        primaryGlow = DentalTealGlow,
        ink = DentalInk,
        mute = DentalMute,
        accent1 = DentalPeach,
        accent1Bg = DentalPeachBg,
        accent2 = DentalLavender,
        accent2Bg = DentalLavenderBg,
        accent3 = DentalSky,
        accent3Bg = DentalSkyBg,
      )
    }
    "guest" -> if (darkTheme) {
      TemplatePalette(
        bgTop = GuestDarkBgTop,
        bgBottom = GuestDarkBgBottom,
        surface = GuestDarkSurface,
        surfaceTint = GuestPrimaryDeep.copy(alpha = 0.28f),
        line = GuestDarkLine,
        primary = GuestPrimaryGlow,
        primaryDeep = GuestPrimary,
        primaryGlow = GuestPrimaryGlow,
        ink = GuestDarkInk,
        mute = GuestDarkMute,
        accent1 = GuestAccentCoral,
        accent1Bg = GuestAccentCoral.copy(alpha = 0.22f),
        accent2 = GuestAccentSun,
        accent2Bg = GuestAccentSun.copy(alpha = 0.22f),
        accent3 = GuestAccentLeaf,
        accent3Bg = GuestAccentLeaf.copy(alpha = 0.22f),
      )
    } else {
      TemplatePalette(
        bgTop = GuestBgTop,
        bgBottom = GuestBgBottom,
        surface = DentalSurface,
        surfaceTint = GuestSurfaceTint,
        line = GuestLine,
        primary = GuestPrimary,
        primaryDeep = GuestPrimaryDeep,
        primaryGlow = GuestPrimaryGlow,
        ink = GuestInk,
        mute = GuestMute,
        accent1 = GuestAccentCoral,
        accent1Bg = GuestAccentCoralBg,
        accent2 = GuestAccentSun,
        accent2Bg = GuestAccentSunBg,
        accent3 = GuestAccentLeaf,
        accent3Bg = GuestAccentLeafBg,
      )
    }
    "resto" -> if (darkTheme) {
      TemplatePalette(
        bgTop = RestoDarkBgTop,
        bgBottom = RestoDarkBgBottom,
        surface = RestoDarkSurface,
        surfaceTint = RestoPrimaryDeep.copy(alpha = 0.28f),
        line = RestoDarkLine,
        primary = RestoPrimaryGlow,
        primaryDeep = RestoPrimary,
        primaryGlow = RestoPrimaryGlow,
        ink = RestoDarkInk,
        mute = RestoDarkMute,
        accent1 = RestoAccentBerry,
        accent1Bg = RestoAccentBerry.copy(alpha = 0.22f),
        accent2 = RestoAccentAmber,
        accent2Bg = RestoAccentAmber.copy(alpha = 0.22f),
        accent3 = RestoAccentOlive,
        accent3Bg = RestoAccentOlive.copy(alpha = 0.22f),
      )
    } else {
      TemplatePalette(
        bgTop = RestoBgTop,
        bgBottom = RestoBgBottom,
        surface = DentalSurface,
        surfaceTint = RestoSurfaceTint,
        line = RestoLine,
        primary = RestoPrimary,
        primaryDeep = RestoPrimaryDeep,
        primaryGlow = RestoPrimaryGlow,
        ink = RestoInk,
        mute = RestoMute,
        accent1 = RestoAccentBerry,
        accent1Bg = RestoAccentBerryBg,
        accent2 = RestoAccentAmber,
        accent2Bg = RestoAccentAmberBg,
        accent3 = RestoAccentOlive,
        accent3Bg = RestoAccentOliveBg,
      )
    }
    else -> if (darkTheme) {
      TemplatePalette(
        bgTop = SalonDarkBgTop,
        bgBottom = SalonDarkBgBottom,
        surface = SalonDarkSurface,
        surfaceTint = SalonPrimaryDeep.copy(alpha = 0.28f),
        line = SalonDarkLine,
        primary = SalonPrimaryGlow,
        primaryDeep = SalonPrimary,
        primaryGlow = SalonPrimaryGlow,
        ink = SalonDarkInk,
        mute = SalonDarkMute,
        accent1 = SalonAccentWarm,
        accent1Bg = SalonAccentWarm.copy(alpha = 0.22f),
        accent2 = SalonAccentPlum,
        accent2Bg = SalonAccentPlum.copy(alpha = 0.22f),
        accent3 = SalonAccentSage,
        accent3Bg = SalonAccentSage.copy(alpha = 0.22f),
      )
    } else {
      TemplatePalette(
        bgTop = SalonBgTop,
        bgBottom = SalonBgBottom,
        surface = DentalSurface,
        surfaceTint = SalonSurfaceTint,
        line = SalonLine,
        primary = SalonPrimary,
        primaryDeep = SalonPrimaryDeep,
        primaryGlow = SalonPrimaryGlow,
        ink = SalonInk,
        mute = SalonMute,
        accent1 = SalonAccentWarm,
        accent1Bg = SalonAccentWarmBg,
        accent2 = SalonAccentPlum,
        accent2Bg = SalonAccentPlumBg,
        accent3 = SalonAccentSage,
        accent3Bg = SalonAccentSageBg,
      )
    }
  }
}

@Composable
fun rememberTemplateSpec(businessType: String): TemplateThemeSpec {
  val palette = rememberTemplatePalette(businessType)
  return when (businessType) {
    "clinic" -> TemplateThemeSpec(
      businessType = "clinic",
      palette = palette,
      brandIconRes = R.drawable.ic_tooth,
      heroBadgeText = "Healthy Smile",
      heroFallbackTitle = "Book Your Checkup",
      heroFallbackSubtitle = "Gentle care, open slots today.",
      heroCtaLabel = "Book Now",
      catalogTitle = "Treatments",
      searchHint = "Search treatment, dentist...",
      bookTitle = "Book Appointment",
      confirmButtonLabel = "Confirm Appointment",
      staffSectionTitle = "Dentist",
      scoreTitle = "Dental Health Score",
      scoreGreatLabel = "Great!",
      scoreTipLabel = "Stay on track with regular cleanings and reminders.",
      categories = listOf("All", "General", "Cosmetic", "Orthodontics"),
      quickBookLabel = "Book\nVisit",
      quickStaffLabel = "Find\nDentist",
      quickCatalogLabel = "Treatments",
      quickContactLabel = "Emergency",
      quickContactIconRes = R.drawable.ic_dental_emergency,
      stat1Label = "Upcoming",
      stat2Label = "Completed",
      stat3Label = "Dentists",
      contactWhatsAppMessage = "Hello! I need an urgent dental consultation. Could you advise the earliest open slot?",
    )
    "guest" -> TemplateThemeSpec(
      businessType = "guest",
      palette = palette,
      brandIconRes = R.drawable.ic_island,
      heroBadgeText = "Island Escape",
      heroFallbackTitle = "Plan Your Stay & Tours",
      heroFallbackSubtitle = "Direct booking with local hosts.",
      heroCtaLabel = "Reserve",
      catalogTitle = "Experiences",
      searchHint = "Search tour, stay, pickup...",
      bookTitle = "Book Stay or Tour",
      confirmButtonLabel = "Confirm Reservation",
      staffSectionTitle = "Host / Driver",
      scoreTitle = "Trip Readiness",
      scoreGreatLabel = "All set!",
      scoreTipLabel = "Instant WhatsApp confirmations keep your island plans effortless.",
      categories = listOf("All", "Tours", "Stays", "Transfer"),
      quickBookLabel = "Book\nStay",
      quickStaffLabel = "Local\nHosts",
      quickCatalogLabel = "Tours",
      quickContactLabel = "Concierge",
      quickContactIconRes = R.drawable.ic_chat,
      stat1Label = "Upcoming",
      stat2Label = "Completed",
      stat3Label = "Hosts",
      contactWhatsAppMessage = "Hello! I have a question about a stay or tour booking.",
    )
    "resto" -> TemplateThemeSpec(
      businessType = "resto",
      palette = palette,
      brandIconRes = R.drawable.ic_dining,
      heroBadgeText = "Warm Table",
      heroFallbackTitle = "Reserve Your Table",
      heroFallbackSubtitle = "Skip the wait, book in seconds.",
      heroCtaLabel = "Book Table",
      catalogTitle = "Dining Options",
      searchHint = "Search table size, dining...",
      bookTitle = "Reserve a Table",
      confirmButtonLabel = "Confirm Table",
      staffSectionTitle = "Table Preference",
      scoreTitle = "Dining Streak",
      scoreGreatLabel = "Ready!",
      scoreTipLabel = "Tables are held with instant WhatsApp reminders.",
      categories = listOf("All", "Small", "Family", "Group"),
      quickBookLabel = "Book\nTable",
      quickStaffLabel = "Tables",
      quickCatalogLabel = "Options",
      quickContactLabel = "Host Desk",
      quickContactIconRes = R.drawable.ic_chat,
      stat1Label = "Upcoming",
      stat2Label = "Completed",
      stat3Label = "Tables",
      contactWhatsAppMessage = "Hello! I'd like to ask about table availability or a group reservation.",
    )
    else -> TemplateThemeSpec(
      businessType = "salon",
      palette = palette,
      brandIconRes = R.drawable.ic_sparkle,
      heroBadgeText = "Fresh Look",
      heroFallbackTitle = "Glow Starts Here",
      heroFallbackSubtitle = "Pick your stylist, zero wait.",
      heroCtaLabel = "Book Visit",
      catalogTitle = "Services",
      searchHint = "Search service, stylist...",
      bookTitle = "Book Appointment",
      confirmButtonLabel = "Confirm Appointment",
      staffSectionTitle = "Stylist",
      scoreTitle = "Style Care Score",
      scoreGreatLabel = "Glowing!",
      scoreTipLabel = "Book ahead to lock in your favorite stylist slot.",
      categories = listOf("All", "Hair", "Color", "Nails"),
      quickBookLabel = "Book\nVisit",
      quickStaffLabel = "Stylists",
      quickCatalogLabel = "Services",
      quickContactLabel = "WhatsApp",
      quickContactIconRes = R.drawable.ic_chat,
      stat1Label = "Upcoming",
      stat2Label = "Completed",
      stat3Label = "Stylists",
      contactWhatsAppMessage = "Hello! I'd like to ask about an appointment or styling recommendation.",
    )
  }
}

fun serviceMetaFor(businessType: String, name: String): ServiceCardMeta {
  val lower = name.lowercase()
  return when (businessType) {
    "clinic" -> when {
      lower.contains("whiten") || lower.contains("veneer") || lower.contains("polish") -> ServiceCardMeta(
        category = "Cosmetic",
        subtitle = "Brighten your smile with safe whitening care.",
        iconRes = R.drawable.ic_sparkle,
        tintKey = "accent3",
      )
      lower.contains("ortho") || lower.contains("brace") || lower.contains("align") -> ServiceCardMeta(
        category = "Orthodontics",
        subtitle = "Braces and aligners for confident alignment.",
        iconRes = R.drawable.ic_tooth,
        tintKey = "accent2",
      )
      lower.contains("implant") || lower.contains("crown") || lower.contains("bridge") -> ServiceCardMeta(
        category = "General",
        subtitle = "Long-lasting restoration for missing teeth.",
        iconRes = R.drawable.ic_dental_emergency,
        tintKey = "primary",
      )
      lower.contains("clean") || lower.contains("scale") -> ServiceCardMeta(
        category = "General",
        subtitle = "Gentle cleaning to remove plaque and tartar.",
        iconRes = R.drawable.ic_tooth,
        tintKey = "primary",
      )
      lower.contains("emergency") || lower.contains("pain") || lower.contains("extract") -> ServiceCardMeta(
        category = "General",
        subtitle = "Prompt relief and urgent dental assessment.",
        iconRes = R.drawable.ic_dental_emergency,
        tintKey = "accent1",
      )
      else -> ServiceCardMeta(
        category = "General",
        subtitle = "Complete exam and personalized dental plan.",
        iconRes = R.drawable.ic_tooth,
        tintKey = "primary",
      )
    }
    "guest" -> when {
      lower.contains("airport") || lower.contains("pickup") || lower.contains("transfer") || lower.contains("taxi") -> ServiceCardMeta(
        category = "Transfer",
        subtitle = "Door-to-door pickup with friendly local driver.",
        iconRes = R.drawable.ic_island,
        tintKey = "accent2",
      )
      lower.contains("room") || lower.contains("stay") || lower.contains("villa") || lower.contains("night") -> ServiceCardMeta(
        category = "Stays",
        subtitle = "Relaxed coastal stay with effortless check-in.",
        iconRes = R.drawable.ic_storefront,
        tintKey = "accent3",
      )
      else -> ServiceCardMeta(
        category = "Tours",
        subtitle = "Curated island outing with trusted local guide.",
        iconRes = R.drawable.ic_island,
        tintKey = "primary",
      )
    }
    "resto" -> when {
      lower.contains("2") || lower.contains("couple") || lower.contains("small") -> ServiceCardMeta(
        category = "Small",
        subtitle = "Cozy seating for intimate meals and catch-ups.",
        iconRes = R.drawable.ic_dining,
        tintKey = "primary",
      )
      lower.contains("6") || lower.contains("group") || lower.contains("party") -> ServiceCardMeta(
        category = "Group",
        subtitle = "Spacious table setup for celebrations together.",
        iconRes = R.drawable.ic_dining,
        tintKey = "accent1",
      )
      else -> ServiceCardMeta(
        category = "Family",
        subtitle = "Comfortable table reserved for your dining party.",
        iconRes = R.drawable.ic_dining,
        tintKey = "accent2",
      )
    }
    else -> when {
      lower.contains("colou") || lower.contains("color") || lower.contains("balayage") || lower.contains("highlight") -> ServiceCardMeta(
        category = "Color",
        subtitle = "Luminous tones blended to complement your look.",
        iconRes = R.drawable.ic_sparkle,
        tintKey = "accent2",
      )
      lower.contains("mani") || lower.contains("pedi") || lower.contains("nail") || lower.contains("gel") -> ServiceCardMeta(
        category = "Nails",
        subtitle = "Crisp shaping, gentle care, and glossy finish.",
        iconRes = R.drawable.ic_sparkle,
        tintKey = "accent3",
      )
      lower.contains("blow") || lower.contains("style") || lower.contains("fade") || lower.contains("beard") -> ServiceCardMeta(
        category = "Hair",
        subtitle = "Precision finish that holds effortlessly all day.",
        iconRes = R.drawable.ic_sparkle,
        tintKey = "accent1",
      )
      else -> ServiceCardMeta(
        category = "Hair",
        subtitle = "Tailored cut and styling crafted just for you.",
        iconRes = R.drawable.ic_sparkle,
        tintKey = "primary",
      )
    }
  }
}
