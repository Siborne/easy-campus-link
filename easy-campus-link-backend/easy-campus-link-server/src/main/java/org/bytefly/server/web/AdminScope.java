package org.bytefly.server.web;

import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.security.CurrentUser;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminScope {

    private final CurrentUser currentUser;
    private final AppUserMapper userMapper;

    public boolean isPlatformAdmin() {
        return currentUser.hasRole("PLATFORM_ADMIN");
    }

    public Long schoolId() {
        AppUser user = userMapper.selectById(currentUser.id());
        if (user == null || user.getSchoolId() == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "管理员未绑定学校");
        }
        return user.getSchoolId();
    }

    public Long effectiveSchoolId(Long requested) {
        if (isPlatformAdmin()) {
            return requested;
        }
        Long own = schoolId();
        if (requested != null && !requested.equals(own)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "不能操作其他学校的数据");
        }
        return own;
    }

    public void assertSchool(Long targetSchoolId) {
        if (!isPlatformAdmin()) {
            if (targetSchoolId == null || !schoolId().equals(targetSchoolId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "不能操作其他学校的数据");
            }
        }
    }
}
