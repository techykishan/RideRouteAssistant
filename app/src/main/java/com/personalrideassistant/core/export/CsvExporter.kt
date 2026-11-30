package com.personalrideassistant.core.export

import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.domain.model.RideStatus

object CsvExporter {
    fun buildCsv(trips: List<RideTripEntity>): String {
        val header = "Date,Platform,Fare (₹),Distance (km),Tip (₹),Expense (₹),Status,Notes"
        val rows = trips.map { trip ->
            val date = formatDate(trip.createdAtUtc ?: 0)
            val platform = trip.platform.displayName
            val fare = trip.actualFarePaise?.let { it / 100.0 } ?: ""
            val distance = trip.actualDistanceMeters?.let { it / 1000.0 } ?: ""
            val tip = trip.tipPaise.let { it / 100.0 }
            val expense = trip.expensePaise.let { it / 100.0 }
            val status = trip.status.name
            val notes = trip.notes?.replace(",", ";") ?: ""

            listOf(date, platform, fare, distance, tip, expense, status, notes)
                .joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun formatDate(utcMillis: Long): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
        sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return sdf.format(java.util.Date(utcMillis))
    }
}
