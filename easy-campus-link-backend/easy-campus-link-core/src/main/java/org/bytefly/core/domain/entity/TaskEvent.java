package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("task_event")
public class TaskEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long actorId;
    private String fromStatus;
    private String toStatus;
    private String eventType;
    private String note;
    private LocalDateTime createdAt;
}
