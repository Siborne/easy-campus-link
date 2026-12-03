package org.bytefly.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface RankingMapper {

    List<Map<String, Object>> pointsRanking(@Param("schoolId") Long schoolId,
                                             @Param("from") LocalDateTime from,
                                             @Param("limit") int limit);

    List<Map<String, Object>> completionRanking(@Param("schoolId") Long schoolId,
                                                @Param("from") LocalDateTime from,
                                                @Param("limit") int limit);

    List<Map<String, Object>> ratingRanking(@Param("schoolId") Long schoolId,
                                            @Param("from") LocalDateTime from,
                                            @Param("limit") int limit);
}
