package com.otopatronu.engine

import com.otopatronu.data.SoldCarRecord
import com.otopatronu.data.VehicleSegment

data class SegmentProfitStat(
    val segment: VehicleSegment,
    val count: Int,
    val totalProfit: Long,
    val averageProfit: Long
)

data class SalesArchiveSummary(
    val totalCount: Int,
    val totalNetProfit: Long,
    val bestDeal: SoldCarRecord?,
    val worstDeal: SoldCarRecord?,
    val bySegment: List<SegmentProfitStat>
)

object SalesLedger {
    fun summarize(records: List<SoldCarRecord>): SalesArchiveSummary {
        if (records.isEmpty()) {
            return SalesArchiveSummary(0, 0L, null, null, emptyList())
        }
        val totalProfit = records.sumOf { it.netProfit }
        val best = records.maxByOrNull { it.netProfit }
        val worst = records.minByOrNull { it.netProfit }
        val bySegment = records
            .groupBy { it.segment }
            .map { (segment, list) ->
                val sum = list.sumOf { it.netProfit }
                SegmentProfitStat(
                    segment = segment,
                    count = list.size,
                    totalProfit = sum,
                    averageProfit = sum / list.size
                )
            }
            .sortedByDescending { it.totalProfit }

        return SalesArchiveSummary(
            totalCount = records.size,
            totalNetProfit = totalProfit,
            bestDeal = best,
            worstDeal = worst,
            bySegment = bySegment
        )
    }
}
