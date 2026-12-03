package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.SystemConfig;
import org.bytefly.core.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemConfigService {

    private final SystemConfigMapper configMapper;

    public List<SystemConfig> list() {
        return configMapper.selectList(new LambdaQueryWrapper<SystemConfig>()
                .orderByAsc(SystemConfig::getConfigKey));
    }

    public int intValue(String key, int fallback) {
        SystemConfig config = configMapper.selectById(key);
        if (config == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(config.getConfigValue());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    @Transactional
    public SystemConfig update(String key, String value, String description, Long actorId) {
        if (key == null || key.isBlank() || value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "配置键和值不能为空");
        }
        if (key.startsWith("task.") || key.equals("user.initial_points")) {
            try {
                if (Integer.parseInt(value.trim()) <= 0) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "该配置必须是正整数");
                }
            } catch (NumberFormatException exception) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "该配置必须是正整数");
            }
        }
        SystemConfig config = configMapper.selectById(key);
        boolean exists = config != null;
        if (!exists) {
            config = new SystemConfig();
            config.setConfigKey(key);
        }
        config.setConfigValue(value);
        config.setDescription(description);
        config.setUpdatedBy(actorId);
        config.setUpdatedAt(LocalDateTime.now());
        if (!exists) {
            configMapper.insert(config);
        } else {
            configMapper.updateById(config);
        }
        return config;
    }
}
