package org.bytefly.common.error;

public enum ErrorCode {
    BAD_REQUEST(40000, "请求参数错误"),
    UNAUTHORIZED(40100, "请先登录"),
    FORBIDDEN(40300, "没有操作权限"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "数据状态冲突"),
    ACCOUNT_EXISTS(40901, "账号已存在"),
    INVALID_CREDENTIALS(40101, "账号或密码错误"),
    INVALID_CAPTCHA(40001, "验证码错误或已过期"),
    USER_DISABLED(40301, "账号已被禁用"),
    INSUFFICIENT_POINTS(40002, "积分不足"),
    TASK_NOT_OPEN(40902, "任务当前不可申请"),
    APPLICATION_EXISTS(40903, "已经申请过该任务"),
    INVALID_TASK_STATE(40904, "任务状态不允许该操作"),
    REVIEW_EXISTS(40905, "已经评价过该任务"),
    CONVERSATION_INVALID(40003, "不能与自己建立会话"),
    STORAGE_ERROR(50001, "文件存储失败"),
    INTERNAL_ERROR(50000, "服务器内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }
}
