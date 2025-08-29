package com.galka.service;

import com.galka.dto.EventsStatsDto;
import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class ReportService {

    private static final Gson GSON = GsonProvider.getInstance();
    private final StatisticsService statisticsService;

    public String getReport(final LocalDateTime startDate, final LocalDateTime endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            final String errorMessage = String.format("Niepoprawny zakres daty. Data początkowa: '%s', Data końcowa: '%s'", startDate, endDate);
            log.warn(errorMessage);
            throw new RuntimeException(errorMessage);
        }
        Map<LocalDate, List<EventsStatsDto>> report = fetchReportData(startDate.toLocalDate(), endDate.toLocalDate());
        final String json = GSON.toJson(report);
        log.info(json);
        return json;
    }

    private Map<LocalDate, List<EventsStatsDto>> fetchReportData(final LocalDate startDate, final LocalDate endDate) {
        final List<LocalDate> dates = startDate.datesUntil(endDate).toList();
        Map<LocalDate, List<EventsStatsDto>> report = new HashMap<>();
        for (final LocalDate date : dates) {
            final List<EventsStatsDto> statistics = statisticsService.getStatistics(date);
            if (!statistics.isEmpty()) {
                report.put(date, statistics);
            }
        }
        return report;
    }
}
