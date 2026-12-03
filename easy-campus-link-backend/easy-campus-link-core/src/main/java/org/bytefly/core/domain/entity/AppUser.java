package org.bytefly.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("app_user")
public class AppUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long schoolId;
    private String account;
    private String passwordHash;
    private String wechatOpenid;
    private String nickname;
    private String avatarUrl;
    private String gender;
    private String phone;
    private String email;
    private String certificationStatus;
    private String status;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer completedCount;
    private Integer maxTaskDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
}
