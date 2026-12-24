package com.example.util

import com.example.data.model.Business
import com.example.data.model.BusySlot
import com.example.data.model.ServiceItem
import com.example.data.model.StaffMember
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SlotCalculator {

  private val ymdFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  private val dayHeaderFormat = SimpleDateFormat("EEE d MMM", Locale.ENGLISH)

  fun todayYmd(now: Date = Date()): String = ymdFormat.format(now)

  fun next14Days(now: Date = Date()): List<String> {
    val cal = Calendar.getInstance().apply { time = now }
    return buildList {
      repeat(14) {
        add(ymdFormat.format(cal.time))
        cal.add(Calendar.DAY_OF_YEAR, 1)
      }
    }
  }

  fun isSunday(ymd: String): Boolean {
    val date = ymdFormat.parse(ymd) ?: return false
    val cal = Calendar.getInstance().apply { time = date }
    return cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
  }

  fun formatDayShort(ymd: String, now: Date = Date()): String {
    if (ymd == todayYmd(now)) return "Today"
    val date = ymdFormat.parse(ymd) ?: return ymd
    return dayHeaderFormat.format(date)
  }

  fun formatDayFull(ymd: String, now: Date = Date()): String {
    if (ymd == todayYmd(now)) return "Today"
    val date = ymdFormat.parse(ymd) ?: return ymd
    return dayHeaderFormat.format(date)
  }

  fun toMinutes(hhmm: String): Int {
    val parts = hhmm.split(":")
    if (parts.size != 2) return 0
    val h = parts[0].toIntOrNull() ?: 0
    val m = parts[1].toIntOrNull() ?: 0
    return h * 60 + m
  }

  fun formatMinutes(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
  }

  fun isStaffFree(
    staffId: String,
    date: String,
    startMin: Int,
    durationMin: Int,
    busySlots: List<BusySlot>,
  ): Boolean {
    return busySlots.none { slot ->
      slot.active &&
        slot.status != "cancelled" &&
        slot.staffId == staffId &&
        slot.date == date &&
        startMin < toMinutes(slot.time) + slot.durationMin.toInt() &&
        toMinutes(slot.time) < startMin + durationMin
    }
  }

  fun findFreeStaff(
    business: Business,
    preferredStaffId: String,
    date: String,
    startMin: Int,
    durationMin: Int,
    busySlots: List<BusySlot>,
  ): StaffMember? {
    val pool = if (preferredStaffId == "any") {
      business.staff
    } else {
      business.staff.filter { it.id == preferredStaffId }
    }
    return pool.firstOrNull { member ->
      isStaffFree(member.id, date, startMin, durationMin, busySlots)
    }
  }

  fun availableTimeSlots(
    business: Business,
    service: ServiceItem?,
    preferredStaffId: String,
    date: String,
    busySlots: List<BusySlot>,
    now: Date = Date(),
  ): List<String> {
    if (service == null) return emptyList()
    if (business.closedSun && isSunday(date)) return emptyList()
    if (business.staff.isEmpty()) return emptyList()

    val duration = service.durationMin.toInt().coerceAtLeast(5)
    val openMin = business.openHour.toInt() * 60
    val closeMin = business.closeHour.toInt() * 60

    val cal = Calendar.getInstance().apply { time = now }
    val nowBufferMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE) + 30
    val isToday = date == todayYmd(now)

    val results = mutableListOf<String>()
    var m = openMin
    while (m + duration <= closeMin) {
      if (!isToday || m >= nowBufferMin) {
        if (findFreeStaff(business, preferredStaffId, date, m, duration, busySlots) != null) {
          results.add(formatMinutes(m))
        }
      }
      m += 30
    }
    return results
  }
}
