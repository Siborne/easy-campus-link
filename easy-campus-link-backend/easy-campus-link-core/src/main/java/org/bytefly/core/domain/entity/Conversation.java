package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("conversation")
public class Conversation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userLowId;
    private Long userHighId;
    private Long lastMessageId;
    private LocalDateTime lastMessageAt;
    private Integer lowUnread;
    private Integer highUnread;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
