package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.PageResponse;
import org.bytefly.core.domain.entity.AuditLog;
import org.bytefly.core.mapper.AuditLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;

    public void record(Long actorId, String action, String targetType, Long targetId,
                       String beforeJson, String afterJson, String ip) {
        AuditLog log = new AuditLog();
        log.setActorId(actorId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setBeforeJson(beforeJson);
        log.setAfterJson(afterJson);
        log.setIp(ip);
        log.setCreatedAt(LocalDateTime.now());
        auditLogMapper.insert(log);
    }

    public PageResponse<AuditLog> list(String action, long page, long size) {
        LambdaQueryWrapper<AuditLog> query = new LambdaQueryWrapper<AuditLog>()
                .orderByDesc(AuditLog::getCreatedAt);
        if (action != null && !action.isBlank()) {
            query.eq(AuditLog::getAction, action);
        }
        Page<AuditLog> result = auditLogMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }
}
