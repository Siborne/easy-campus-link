package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.Category;
import org.bytefly.core.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> list(Long schoolId, String taskType) {
        LambdaQueryWrapper<Category> query = new LambdaQueryWrapper<Category>()
                .eq(Category::getEnabled, true)
                .eq(Category::getDeleted, false)
                .and(w -> w.isNull(Category::getSchoolId).or().eq(Category::getSchoolId, schoolId))
                .and(w -> w.eq(Category::getTaskType, "BOTH").or().eq(Category::getTaskType, taskType))
                .orderByAsc(Category::getSortNo)
                .orderByAsc(Category::getId);
        return categoryMapper.selectList(query);
    }

    public Category requireCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null || Boolean.TRUE.equals(category.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        return category;
    }
}
