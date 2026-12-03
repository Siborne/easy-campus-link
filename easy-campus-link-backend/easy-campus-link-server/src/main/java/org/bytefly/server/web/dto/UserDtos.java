package org.bytefly.server.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class UserDtos {

    private UserDtos() {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 20) String nickname,
            String avatarUrl,
            String gender,
            String phone,
            @Email String email,
            Integer maxTaskDays
    ) {
    }

    public record CertificationRequest(
            @NotNull Long schoolId,
            @NotBlank String studentNo,
            @NotBlank String realName,
            String className,
            String evidenceUrl
    ) {
    }

    public record ReviewCertificationRequest(boolean approved, String note) {
    }

    public record MessageRequest(@NotNull Long receiverId, String content,
                                 java.util.List<String> imageUrls) {
    }

    public record ReviewRequest(int score, String content) {
    }

    public record ReportRequest(@NotBlank String targetType, @NotNull Long targetId,
                                @NotBlank String reason, String evidenceUrls) {
    }

    public record AnnouncementRequest(@NotBlank String title, @NotBlank String content,
                                      Long schoolId) {
    }
}
