package org.bytefly.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "验证码传输对象")
public class CheckCodeVO {

    @Schema(name = "验证码key")
    String checkCodeKey;

    @Schema(name = "验证码base64图像编码")
    String checkCodeBase64;

}
