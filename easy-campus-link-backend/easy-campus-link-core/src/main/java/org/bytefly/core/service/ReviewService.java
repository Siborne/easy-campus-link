package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.Review;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.domain.enums.ReviewDirection;
import org.bytefly.core.domain.enums.TaskStatus;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.ReviewMapper;
import org.bytefly.core.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final TaskMapper taskMapper;
    private final AppUserMapper userMapper;

    @Transactional
    public Review review(Long taskId, Long raterId, int score, String content) {
        if (score < 1 || score > 5) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评分必须在 1-5 之间");
        }
        Task task = taskMapper.selectById(taskId);
        if (task == null || !TaskStatus.COMPLETED.name().equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "只有已完成任务可以评价");
        }
        boolean isPublisher = task.getPublisherId().equals(raterId);
        boolean isApplicant = task.getAcceptedUserId() != null && task.getAcceptedUserId().equals(raterId);
        if (!isPublisher && !isApplicant) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getTaskId, taskId).eq(Review::getRaterId, raterId)) > 0) {
            throw new BusinessException(ErrorCode.REVIEW_EXISTS);
        }
        boolean needTask = "NEED".equals(task.getTaskType());
        Long ratedUserId = isPublisher ? task.getAcceptedUserId() : task.getPublisherId();
        ReviewDirection direction;
        if (needTask) {
            direction = isPublisher
                    ? ReviewDirection.PUBLISHER_TO_HELPER
                    : ReviewDirection.HELPER_TO_PUBLISHER;
        } else {
            direction = isPublisher
                    ? ReviewDirection.HELPER_TO_RECEIVER
                    : ReviewDirection.RECEIVER_TO_HELPER;
        }
        Review review = new Review();
        review.setTaskId(taskId);
        review.setRaterId(raterId);
        review.setRatedUserId(ratedUserId);
        review.setDirection(direction.name());
        review.setScore(score);
        review.setContent(content);
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);
        refreshRating(ratedUserId);
        return review;
    }

    public List<Review> received(Long userId) {
        return reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getRatedUserId, userId)
                .orderByDesc(Review::getCreatedAt));
    }

    private void refreshRating(Long userId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getRatedUserId, userId));
        AppUser user = userMapper.selectById(userId);
        if (reviews.isEmpty()) {
            user.setRatingAvg(new BigDecimal("5.00"));
            user.setRatingCount(0);
        } else {
            BigDecimal sum = reviews.stream()
                    .map(r -> BigDecimal.valueOf(r.getScore()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            user.setRatingAvg(sum.divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP));
            user.setRatingCount(reviews.size());
        }
        userMapper.updateById(user);
    }
}
