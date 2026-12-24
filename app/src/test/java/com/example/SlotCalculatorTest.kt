package com.example

import com.example.data.model.Business
import com.example.data.model.BusySlot
import com.example.data.model.ServiceItem
import com.example.data.model.StaffMember
import com.example.util.SlotCalculator
import com.example.util.WhatsappHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SlotCalculatorTest {

  private val sampleBusiness = Business(
    id = "biz1",
    ownerId = "owner1",
    bookingCode = "LAGOON01",
    name = "Salon Lagoon",
    openHour = 9L,
    closeHour = 12L,
    closedSun = true,
    services = listOf(ServiceItem("s1", "Cut", 60L, 600L)),
    staff = listOf(StaffMember("p1", "Priya"), StaffMember("p2", "Kevin")),
  )

  @Test
  fun `blocks double booking when all staff occupied`() {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    val morningNow: Date = sdf.parse("2026-12-08 07:00")!! // Tuesday 07:00
    val date = "2026-12-08"

    val busy = listOf(
      BusySlot(id = "b1", staffId = "p1", date = date, time = "09:00", durationMin = 60L, active = true),
      BusySlot(id = "b2", staffId = "p2", date = date, time = "09:00", durationMin = 60L, active = true),
    )

    val slots = SlotCalculator.availableTimeSlots(
      business = sampleBusiness,
      service = sampleBusiness.services.first(),
      preferredStaffId = "any",
      date = date,
      busySlots = busy,
      now = morningNow,
    )

    assertFalse(slots.contains("09:00"))
    assertFalse(slots.contains("09:30"))
    assertTrue(slots.contains("10:00"))
    assertTrue(slots.contains("11:00"))
  }

  @Test
  fun `honours sunday closing`() {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    val sundayNow: Date = sdf.parse("2026-12-13 07:00")!! // Sunday
    val slots = SlotCalculator.availableTimeSlots(
      business = sampleBusiness,
      service = sampleBusiness.services.first(),
      preferredStaffId = "any",
      date = "2026-12-13",
      busySlots = emptyList(),
      now = sundayNow,
    )
    assertTrue(slots.isEmpty())
  }

  @Test
  fun `normalizes 8-digit mauritian whatsapp numbers`() {
    assertEquals("23057001234", WhatsappHelper.normalizePhone("5700 1234"))
    assertEquals("447911123456", WhatsappHelper.normalizePhone("+44 7911 123456"))
  }
}
