package org.bytefly.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.bytefly.core.domain.entity.PointsAccount;

import java.time.LocalDateTime;

@Mapper
public interface PointsAccountMapper extends BaseMapper<PointsAccount> {

    @Select("""
            SELECT user_id AS userId, balance, frozen,
                   total_earned AS totalEarned, total_spent AS totalSpent, updated_at AS updatedAt
            FROM points_account
            WHERE user_id = #{userId}
            FOR UPDATE
            """)
    PointsAccount selectForUpdate(@Param("userId") Long userId);

    @Select("""
            SELECT user_id AS userId, balance, frozen,
                   total_earned AS totalEarned, total_spent AS totalSpent, updated_at AS updatedAt
            FROM points_account
            WHERE user_id = #{userId}
            """)
    PointsAccount selectByUserId(@Param("userId") Long userId);

    @Update("""
            UPDATE points_account
            SET balance = #{balance}, frozen = #{frozen},
                total_earned = #{totalEarned}, total_spent = #{totalSpent},
                updated_at = #{updatedAt}
            WHERE user_id = #{userId}
            """)
    int updateAccount(@Param("userId") Long userId,
                      @Param("balance") int balance,
                      @Param("frozen") int frozen,
                      @Param("totalEarned") int totalEarned,
                      @Param("totalSpent") int totalSpent,
                      @Param("updatedAt") LocalDateTime updatedAt);
}
