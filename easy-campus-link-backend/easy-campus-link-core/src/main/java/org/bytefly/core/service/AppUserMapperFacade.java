package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.mapper.AppUserMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserMapperFacade {

    private final AppUserMapper mapper;

    public AppUser require(Long id) {
        AppUser user = mapper.selectById(id);
        if (user == null || Boolean.TRUE.equals(user.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    public void update(AppUser user) {
        mapper.updateById(user);
    }
}
