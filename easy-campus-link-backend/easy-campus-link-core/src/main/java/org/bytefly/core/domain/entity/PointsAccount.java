package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("points_account")
public class PointsAccount {
    @TableId(type = IdType.INPUT)
    private Long userId;
    private Integer balance;
    private Integer frozen;
    private Integer totalEarned;
    private Integer totalSpent;
    private LocalDateTime updatedAt;
}
