package org.bytefly.server.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record SchoolRequest(
            @NotBlank @Size(max = 100) String name,
            String city,
            String address,
            String logoUrl,
            String status,
            Integer maxTaskDays,
            Boolean autoCertification
    ) {
    }

    public record CategoryRequest(
            @NotBlank @Size(max = 80) String name,
            Long schoolId,
            Long parentId,
            String taskType,
            String icon,
            Integer sortNo,
            Boolean enabled
    ) {
    }

    public record ConfigRequest(@NotBlank String value, String description) {
    }

    public record PointsAdjustRequest(int amount, String note) {
    }

    public record RoleRequest(@NotBlank String roleCode) {
    }
}
