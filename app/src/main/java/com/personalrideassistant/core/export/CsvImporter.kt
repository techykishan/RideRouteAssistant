package com.personalrideassistant.core.export

import com.personalrideassistant.data.local.entity.RideTripEntity
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object CsvImporter {
    fun parseCsv(csvContent: String): Result<List<RideTripEntity>> {
        return try {
            val lines = csvContent.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.size < 2) {
                return Result.failure(Exception("CSV file is empty or has only headers"))
            }

            val header = lines[0]
            if (!header.contains("Platform") || !header.contains("Status")) {
                return Result.failure(Exception("Invalid CSV format: missing required columns"))
            }

            val rides = mutableListOf<RideTripEntity>()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")

            for (i in 1 until lines.size) {
                try {
                    val parts = lines[i].split(",").map { it.trim() }
                    if (parts.size < 8) continue

                    val date = sdf.parse(parts[0])?.time ?: System.currentTimeMillis()
                    val platform = Platform.values().find { it.displayName == parts[1] } ?: Platform.MANUAL
                    val fare = parts[2].toLongOrNull()?.times(100)
                    val distance = parts[3].toDoubleOrNull()?.toLong()?.times(1000)
                    val tip = parts[4].toLongOrNull()?.times(100) ?: 0L
                    val expense = parts[5].toLongOrNull()?.times(100) ?: 0L
                    val status = RideStatus.valueOf(parts[6])
                    val notes = parts.getOrNull(7)?.ifEmpty { null }

                    rides.add(
                        RideTripEntity(
                            platform = platform,
                            status = status,
                            actualFarePaise = fare,
                            tipPaise = tip,
                            expensePaise = expense,
                            actualDistanceMeters = distance,
                            notes = notes,
                            createdAtUtc = date,
                        )
                    )
                } catch (e: Exception) {
                    // Skip invalid rows
                    continue
                }
            }

            if (rides.isEmpty()) {
                Result.failure(Exception("No valid rides found in CSV"))
            } else {
                Result.success(rides)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Failed to parse CSV: ${e.message}"))
        }
    }
}
