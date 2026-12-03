package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.TaskComment;
import org.bytefly.core.mapper.TaskCommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskCommentService {

    private final TaskCommentMapper commentMapper;
    private final TaskService taskService;

    public List<TaskComment> list(Long taskId) {
        taskService.requireTask(taskId);
        return commentMapper.selectList(new LambdaQueryWrapper<TaskComment>()
                .eq(TaskComment::getTaskId, taskId)
                .eq(TaskComment::getDeleted, false)
                .orderByAsc(TaskComment::getCreatedAt));
    }

    @Transactional
    public TaskComment create(Long taskId, Long userId, String content) {
        taskService.requireTask(taskId);
        if (content == null || content.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评论内容不能为空");
        }
        TaskComment comment = new TaskComment();
        comment.setTaskId(taskId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setDeleted(false);
        commentMapper.insert(comment);
        return comment;
    }

    @Transactional
    public void delete(Long id, Long userId, boolean admin) {
        TaskComment comment = commentMapper.selectById(id);
        if (comment == null || Boolean.TRUE.equals(comment.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        if (!admin && !comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        commentMapper.update(null, new LambdaUpdateWrapper<TaskComment>()
                .eq(TaskComment::getId, id)
                .set(TaskComment::getDeleted, true));
    }
}
