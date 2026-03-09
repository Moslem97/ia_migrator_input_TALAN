package com.bank.inputBack.dashboard.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {

    private long totalDossiers;
    private long totalVsLastMonth;    

    private long enAttente;            
    private long enAttenteVsLastMonth;

    private long valides;            
    private long validesVsLastMonth;

    private long refuses;              // REJECTED
    private long refusesVsLastMonth;

    // ── Charts ─────────────────────────────────────────────────────────────────
    private List<MonthlyStatDto> monthlyStats;       // last 6 months, submitted vs validated
    private List<TypeDistributionDto> typeDistribution;  // donut chart

    // ── Recent submissions table ───────────────────────────────────────────────
    private List<RecentFolderDto> recentFolders;     // latest 10
}
