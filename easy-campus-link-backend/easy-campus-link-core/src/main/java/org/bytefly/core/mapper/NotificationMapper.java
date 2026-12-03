package org.bytefly.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.bytefly.core.domain.entity.Notification;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
