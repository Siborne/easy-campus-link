package org.bytefly.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 封装分页查询结果
 * @author Siborne
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "分页查询结果类")
public class PageResult<T> implements Serializable {
    // 序列化版本号
    @Serial
    private static final long serialVersionUID = 1L;
    //总记录数
    @Schema(description = "总记录数")
    private long total;

    //当前页数据集合
    @Schema(description = "当前页数据集合")
    private List<T> records;

    // 总页数
    @Schema(description = "总页数")
    private long pages;

    // 当前页码
    @Schema(description = "当前页码")
    private long pageNum;

    // 每页大小
    @Schema(description = "每页大小")
    private long pageSize;

}
