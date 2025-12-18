package org.bytefly.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 统一响应结果
 * @author Siborne
 */
@Data
@Schema(description = "统一响应结果类")
public class Result<T> implements Serializable {
    // 序列化版本号
    @Serial
    private static final long serialVersionUID = 1L;

    // 默认正确信息
    private static final String DEF_SUCCESS_MESSAGE = "操作成功";
    // 默认错误信息
    private static final String DEF_ERROR_MESSAGE="操作失败";

    // Result结果类基本信息
    //编码：200成功，400和其它数字为失败
    @Schema(description = "响应码 200成功,400和其他数字为失败")
    private Integer code;
    //提示信息
    @Schema(description = "提示信息")
    private String msg;
    //数据
    @Schema(description = "数据")
    private T data;
    //扩展数据
    @Schema(description = "扩展数据")
    private Map<String,Object> extra;
    //响应时间
    @Schema(description = "响应时间")
    private long timestamp = System.currentTimeMillis();

    // 无参-构造私有化
    private Result(){}

    // 有参-构造私有化
    private Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 无参-成功结果返回
    public static <T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.code = 200;
        result.msg = DEF_SUCCESS_MESSAGE;
        return result;
    }

    // 有参-对象-成功结果返回
    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<T>();
        result.data = object;
        result.code = 200;
        result.msg = DEF_SUCCESS_MESSAGE;
        return result;
    }

    // 有参-信息-对象-成功结果返回
    public static <T> Result<T> success(String msg, T object) {
        Result<T> result = new Result<T>();
        result.data = object;
        result.msg = msg;
        result.code = 200;
        return result;
    }

    // 无参-失败结果返回
    public static <T> Result<T> error() {
        Result result = new Result();
        result.msg = DEF_ERROR_MESSAGE;
        result.code = 400;
        return result;
    }

    // 有参-信息-失败结果返回
    public static <T> Result<T> error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 400;
        return result;
    }

    // 有参-响应码和信息-失败结果返回
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<T>();
        result.code = code;
        result.msg = msg;
        return result;
    }


}