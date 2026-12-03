package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("points_ledger")
public class PointsLedger {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long taskId;
    private String entryType;
    private Integer amount;
    private Integer balanceAfter;
    private Integer frozenAfter;
    private String note;
    private LocalDateTime createdAt;
}
