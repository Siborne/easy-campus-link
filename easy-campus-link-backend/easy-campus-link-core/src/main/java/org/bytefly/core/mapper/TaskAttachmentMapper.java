package org.bytefly.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.bytefly.core.domain.entity.TaskAttachment;

@Mapper
public interface TaskAttachmentMapper extends BaseMapper<TaskAttachment> {
}
