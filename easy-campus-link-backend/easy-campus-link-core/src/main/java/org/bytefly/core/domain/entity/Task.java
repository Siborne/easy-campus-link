package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long schoolId;
    private Long publisherId;
    private String taskType;
    private Long categoryId;
    private String title;
    private String content;
    private Integer rewardPoints;
    private String status;
    private String durationType;
    private LocalDateTime expiresAt;
    private Integer autoConfirmHours;
    private Long acceptedApplicationId;
    private Long acceptedUserId;
    private Long payerUserId;
    private Boolean pointsFrozen;
    private LocalDateTime submittedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
}
