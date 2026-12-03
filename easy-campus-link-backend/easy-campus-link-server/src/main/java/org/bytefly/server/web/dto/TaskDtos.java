package org.bytefly.server.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.bytefly.core.domain.enums.TaskType;

import java.time.LocalDateTime;
import java.util.List;

public final class TaskDtos {

    private TaskDtos() {
    }

    public record CreateTaskRequest(
            @NotNull Long schoolId,
            @NotNull Long categoryId,
            @NotNull TaskType taskType,
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 5000) String content,
            @Min(0) @Max(50) int rewardPoints,
            @NotBlank String durationType,
            @NotNull LocalDateTime expiresAt,
            List<String> imageUrls
    ) {
    }

    public record ApplyRequest(@Size(max = 1000) String message) {
    }

    public record CancelRequest(@Size(max = 500) String reason) {
    }

    public record CommentRequest(@NotBlank @Size(max = 1000) String content) {
    }

    public record UpdateTaskRequest(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 5000) String content,
            @Min(0) @Max(50) int rewardPoints,
            @NotBlank String durationType,
            @NotNull LocalDateTime expiresAt,
            List<String> imageUrls
    ) {
    }

    public record TaskView(Long id, String taskType, String title, String content,
                           Integer rewardPoints, String status, String durationType,
                           LocalDateTime expiresAt, Long publisherId, String publisherNickname,
                           String certificationStatus, Long categoryId, Integer viewCount,
                           LocalDateTime createdAt, List<String> images) {
    }

    public record ApplicationView(Long id, Long taskId, Long applicantId, String applicantNickname,
                                  String certificationStatus, String message, String status,
                                  LocalDateTime createdAt) {
    }
}
