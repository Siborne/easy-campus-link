package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.core.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int TREND_DAYS = 7;

    private final DashboardMapper dashboardMapper;

    public Map<String, Object> metrics(Long schoolId) {
        LocalDate start = LocalDate.now().minusDays(TREND_DAYS - 1);
        Map<String, Long> countsByDay = new LinkedHashMap<>();
        for (int index = 0; index < TREND_DAYS; index++) {
            countsByDay.put(start.plusDays(index).toString(), 0L);
        }
        for (Map<String, Object> row : dashboardMapper.dailyTaskTrend(schoolId, start.atStartOfDay())) {
            countsByDay.put(String.valueOf(row.get("task_day")), number(row.get("task_total")));
        }

        List<Map<String, Object>> trend = new ArrayList<>();
        countsByDay.forEach((day, total) -> trend.add(Map.of("day", day, "total", total)));

        List<Map<String, Object>> status = dashboardMapper.taskStatusDistribution(schoolId).stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("status", String.valueOf(row.get("status")));
                    item.put("total", number(row.get("total")));
                    return item;
                })
                .toList();
        List<Map<String, Object>> type = dashboardMapper.taskTypeDistribution(schoolId).stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("taskType", String.valueOf(row.get("taskType")));
                    item.put("total", number(row.get("total")));
                    return item;
                })
                .toList();

        long total = status.stream().mapToLong(row -> (long) row.get("total")).sum();
        long completed = status.stream()
                .filter(row -> "COMPLETED".equals(row.get("status")))
                .mapToLong(row -> (long) row.get("total"))
                .findFirst().orElse(0L);
        long completionRate = total == 0 ? 0 : Math.round(completed * 1000.0 / total) / 10;

        return Map.of(
                "trend", trend,
                "statusDistribution", status,
                "typeDistribution", type,
                "completionRate", completionRate
        );
    }

    private long number(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}
