package org.bytefly.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.bytefly.core.domain.entity.NotificationOutbox;

@Mapper
public interface NotificationOutboxMapper extends BaseMapper<NotificationOutbox> {
}
