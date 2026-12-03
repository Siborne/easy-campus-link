package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.enums.CertificationStatus;
import org.bytefly.core.domain.enums.UserStatus;
import org.bytefly.core.mapper.AppUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserMapper userMapper;
    private final PasswordService passwordService;
    private final PointsService pointsService;

    @Transactional
    public AppUser register(String account, String nickname, String password, Long schoolId) {
        String normalizedAccount = account.trim();
        if (userMapper.selectCount(new LambdaQueryWrapper<AppUser>().eq(AppUser::getAccount, normalizedAccount)) > 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_EXISTS);
        }
        AppUser user = new AppUser();
        user.setAccount(normalizedAccount);
        user.setNickname(nickname.trim());
        user.setPasswordHash(passwordService.hash(password));
        user.setSchoolId(schoolId);
        user.setGender("UNKNOWN");
        user.setCertificationStatus(CertificationStatus.NONE.name());
        user.setStatus(UserStatus.ACTIVE.name());
        user.setRatingAvg(new java.math.BigDecimal("5.00"));
        user.setRatingCount(0);
        user.setCompletedCount(0);
        user.setDeleted(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        pointsService.createInitialAccount(user.getId());
        return user;
    }

    public AppUser login(String account, String password) {
        AppUser user = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, account.trim())
                .eq(AppUser::getDeleted, false));
        if (user == null || !passwordService.matches(password, user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (!UserStatus.ACTIVE.name().equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        return user;
    }

    @Transactional
    public AppUser wechatLogin(String openid, String nickname, Long schoolId) {
        AppUser user = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getWechatOpenid, openid)
                .eq(AppUser::getDeleted, false));
        if (user != null) {
            return user;
        }
        user = new AppUser();
        user.setWechatOpenid(openid);
        user.setAccount("wx_" + openid);
        user.setNickname(nickname == null || nickname.isBlank() ? "微信用户" : nickname.trim());
        user.setSchoolId(schoolId);
        user.setGender("UNKNOWN");
        user.setCertificationStatus(CertificationStatus.NONE.name());
        user.setStatus(UserStatus.ACTIVE.name());
        user.setRatingAvg(new java.math.BigDecimal("5.00"));
        user.setRatingCount(0);
        user.setCompletedCount(0);
        user.setDeleted(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        pointsService.createInitialAccount(user.getId());
        return user;
    }

    public AppUser requireUser(Long id) {
        AppUser user = userMapper.selectById(id);
        if (user == null || Boolean.TRUE.equals(user.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }
}
