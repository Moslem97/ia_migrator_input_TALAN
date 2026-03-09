package com.bank.inputBack.dashboard.service;

import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;
import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import com.bank.inputBack.dashboard.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService implements IDashboardService {

    private static final List<FolderStatus> EXCLUDED = List.of(FolderStatus.DRAFT, FolderStatus.CANCELLED);
    private static final List<FolderStatus> PENDING   = List.of(FolderStatus.SUBMITTED, FolderStatus.IN_PROGRESS);
    private static final List<FolderStatus> APPROVED  = List.of(FolderStatus.APPROVED);
    private static final List<FolderStatus> REJECTED  = List.of(FolderStatus.REJECTED);
    private static final int RECENT_LIMIT    = 10;
    private static final int MONTHLY_MONTHS  = 6;

    private final CreditFolderRepository creditFolderRepository;
    private final ClientRepository       clientRepository;

    @Override
    public DashboardStatsResponse getStats() {
        List<CreditFolder> active = creditFolderRepository.findByFolderStatusNotIn(EXCLUDED);

        YearMonth current  = YearMonth.now();
        YearMonth previous = current.minusMonths(1);

        long total    = active.size();
        long enAttente = count(active, PENDING);
        long valides   = count(active, APPROVED);
        long refuses   = count(active, REJECTED);

        return DashboardStatsResponse.builder()
                .totalDossiers(total)
                .totalVsLastMonth(createdIn(active, current) - createdIn(active, previous))
                .enAttente(enAttente)
                .enAttenteVsLastMonth(createdIn(active, current, PENDING) - createdIn(active, previous, PENDING))
                .valides(valides)
                .validesVsLastMonth(createdIn(active, current, APPROVED) - createdIn(active, previous, APPROVED))
                .refuses(refuses)
                .refusesVsLastMonth(createdIn(active, current, REJECTED) - createdIn(active, previous, REJECTED))
                .monthlyStats(buildMonthlyStats(active, current))
                .typeDistribution(buildTypeDistribution(active))
                .recentFolders(buildRecentFolders(active))
                .build();
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    private long count(List<CreditFolder> folders, List<FolderStatus> statuses) {
        return folders.stream().filter(f -> statuses.contains(f.getFolderStatus())).count();
    }

    private long createdIn(List<CreditFolder> folders, YearMonth month) {
        return folders.stream()
                .filter(f -> f.getCreationDate() != null
                        && YearMonth.from(f.getCreationDate()).equals(month))
                .count();
    }

    private long createdIn(List<CreditFolder> folders, YearMonth month, List<FolderStatus> statuses) {
        return folders.stream()
                .filter(f -> statuses.contains(f.getFolderStatus())
                        && f.getCreationDate() != null
                        && YearMonth.from(f.getCreationDate()).equals(month))
                .count();
    }

    private List<MonthlyStatDto> buildMonthlyStats(List<CreditFolder> active, YearMonth current) {
        List<MonthlyStatDto> stats = new ArrayList<>(MONTHLY_MONTHS);
        for (int i = MONTHLY_MONTHS - 1; i >= 0; i--) {
            YearMonth m = current.minusMonths(i);
            String label = m.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH)
                    + " " + m.getYear();
            stats.add(MonthlyStatDto.builder()
                    .label(label)
                    .submitted(createdIn(active, m))
                    .validated(createdIn(active, m, APPROVED))
                    .build());
        }
        return stats;
    }

    private List<TypeDistributionDto> buildTypeDistribution(List<CreditFolder> active) {
        return active.stream()
                .filter(f -> f.getTypeCredit() != null)
                .collect(Collectors.groupingBy(f -> f.getTypeCredit().name(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> TypeDistributionDto.builder().type(e.getKey()).count(e.getValue()).build())
                .sorted(Comparator.comparingLong(TypeDistributionDto::getCount).reversed())
                .toList();
    }

    private List<RecentFolderDto> buildRecentFolders(List<CreditFolder> active) {
        List<CreditFolder> recent = active.stream()
                .filter(f -> f.getCreationDate() != null)
                .sorted(Comparator.comparing(CreditFolder::getCreationDate).reversed())
                .limit(RECENT_LIMIT)
                .toList();

        // batch-load clients to avoid N+1
        Set<Long> clientIds = recent.stream()
                .map(CreditFolder::getClientId)
                .collect(Collectors.toSet());
        Map<Long, Client> clientMap = clientRepository.findAllById(clientIds).stream()
                .collect(Collectors.toMap(Client::getId, c -> c));

        return recent.stream()
                .map(f -> {
                    Client client = clientMap.get(f.getClientId());
                    String name = client != null
                            ? client.getPrenom() + " " + client.getNom()
                            : "Client inconnu";
                    return RecentFolderDto.builder()
                            .id(f.getId())
                            .clientFullName(name)
                            .creditType(f.getTypeCredit())
                            .requestedAmount(f.getRequestedAmount())
                            .folderStatus(f.getFolderStatus())
                            .creationDate(f.getCreationDate())
                            .build();
                })
                .toList();
    }
}
