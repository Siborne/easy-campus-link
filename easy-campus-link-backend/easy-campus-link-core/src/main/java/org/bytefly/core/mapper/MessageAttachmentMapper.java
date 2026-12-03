package org.bytefly.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.bytefly.core.domain.entity.MessageAttachment;

@Mapper
public interface MessageAttachmentMapper extends BaseMapper<MessageAttachment> {
}
