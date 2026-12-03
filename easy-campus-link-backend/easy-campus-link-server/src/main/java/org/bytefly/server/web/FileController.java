package org.bytefly.server.web;

import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.common.util.Ids;
import org.bytefly.storage.ObjectStorage;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private static final Set<String> ALLOWED = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif");

    private final ObjectStorage storage;

    @PostMapping
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !ALLOWED.contains(file.getContentType())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "仅支持 JPG/PNG/WEBP/GIF 图片");
        }
        String extension = switch (file.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
        String objectName = Ids.uuid() + extension;
        try {
            String url = storage.upload(objectName, file.getInputStream(), file.getSize(),
                    file.getContentType());
            return ApiResponse.success(Map.of("url", url));
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.STORAGE_ERROR);
        }
    }
}
