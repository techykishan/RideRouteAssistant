package com.personalrideassistant.feature.dashboard

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DashboardViewModelTest {

    @Test
    fun testEarningsSummaryCalculation() {
        val summary = EarningsSummary(
            period = "Today",
            totalEarningsPaise = 100000,
            totalExpensesPaise = 20000,
            totalTipsPaise = 10000,
            tripCount = 5,
            averageFarePerKmPaise = 2000,
        )

        assertEquals("Today", summary.period)
        assertEquals(100000, summary.totalEarningsPaise)
        assertEquals(90000, (summary.totalEarningsPaise + summary.totalTipsPaise) - summary.totalExpensesPaise)
        assertEquals(5, summary.tripCount)
        assertNotNull(summary.averageFarePerKmPaise)
    }

    @Test
    fun testZeroTripsHandling() {
        val summary = EarningsSummary(
            period = "Today",
            totalEarningsPaise = 0,
            totalExpensesPaise = 0,
            totalTipsPaise = 0,
            tripCount = 0,
            averageFarePerKmPaise = null,
        )

        assertEquals(0, summary.tripCount)
        assertEquals(0, summary.totalEarningsPaise)
        assertEquals(null, summary.averageFarePerKmPaise)
    }

    @Test
    fun testMoneyConversions() {
        val paise = 25000L
        val rupees = paise / 100.0
        assertEquals(250.0, rupees)
    }
}
