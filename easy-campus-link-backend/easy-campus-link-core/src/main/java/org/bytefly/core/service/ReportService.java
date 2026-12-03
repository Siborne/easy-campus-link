package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.core.domain.entity.Report;
import org.bytefly.core.mapper.ReportMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;

    public Report create(Long reporterId, String targetType, Long targetId,
                         String reason, String evidenceUrls) {
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReason(reason);
        report.setEvidenceUrls(evidenceUrls);
        report.setStatus("PENDING");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        reportMapper.insert(report);
        return report;
    }
}
