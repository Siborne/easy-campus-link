package org.bytefly.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    List<Map<String, Object>> dailyTaskTrend(@Param("schoolId") Long schoolId,
                                             @Param("from") LocalDateTime from);

    List<Map<String, Object>> taskStatusDistribution(@Param("schoolId") Long schoolId);

    List<Map<String, Object>> taskTypeDistribution(@Param("schoolId") Long schoolId);
}
