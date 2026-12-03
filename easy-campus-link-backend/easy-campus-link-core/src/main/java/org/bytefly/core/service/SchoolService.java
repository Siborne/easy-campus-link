package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.mapper.SchoolMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolService {

    private final SchoolMapper schoolMapper;

    public List<School> listEnabled() {
        return schoolMapper.selectList(new LambdaQueryWrapper<School>()
                .eq(School::getStatus, "ENABLED")
                .eq(School::getDeleted, false)
                .orderByAsc(School::getName));
    }

    public School requireSchool(Long id) {
        School school = schoolMapper.selectById(id);
        if (school == null || Boolean.TRUE.equals(school.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "学校不存在");
        }
        return school;
    }
}
