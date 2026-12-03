package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.core.mapper.RankingMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final RankingMapper rankingMapper;

    public List<Map<String, Object>> points(Long schoolId, String period, int limit) {
        return rankingMapper.pointsRanking(schoolId, from(period), limit);
    }

    public List<Map<String, Object>> completion(Long schoolId, String period, int limit) {
        return rankingMapper.completionRanking(schoolId, from(period), limit);
    }

    public List<Map<String, Object>> rating(Long schoolId, String period, int limit) {
        return rankingMapper.ratingRanking(schoolId, from(period), limit);
    }

    private LocalDateTime from(String period) {
        if (period == null) {
            return null;
        }
        return switch (period.toUpperCase()) {
            case "WEEK" -> LocalDate.now().minusDays(6).atStartOfDay();
            case "MONTH" -> LocalDate.now().withDayOfMonth(1).atStartOfDay();
            default -> null;
        };
    }
}
