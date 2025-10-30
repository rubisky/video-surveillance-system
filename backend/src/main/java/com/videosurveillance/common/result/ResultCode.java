package com.videosurveillance.common.result;

/**
 * 结果码枚举
 * 定义系统中使用的各种结果码
 */
public enum ResultCode {
    
    // 成功状态码
    SUCCESS(200, "操作成功"),
    
    // 错误状态码
    ERROR(500, "操作失败"),
    
    // 参数错误
    PARAM_ERROR(400, "参数错误"),
    
    // 未授权
    UNAUTHORIZED(401, "未授权访问"),
    
    // 访问被拒绝
    FORBIDDEN(403, "权限不足"),
    
    // 资源不存在
    NOT_FOUND(404, "资源不存在"),
    
    // 请求方法不支持
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    
    // 请求超时
    REQUEST_TIMEOUT(408, "请求超时"),
    
    // 系统错误
    SYSTEM_ERROR(500, "系统内部错误"),
    
    // 业务错误
    BUSINESS_ERROR(501, "业务处理失败"),
    
    // 数据库错误
    DATABASE_ERROR(502, "数据库操作失败"),
    
    // 第三方服务错误
    THIRD_PARTY_ERROR(503, "第三方服务调用失败"),
    
    // 文件上传错误
    FILE_UPLOAD_ERROR(504, "文件上传失败"),
    
    // 文件下载错误
    FILE_DOWNLOAD_ERROR(505, "文件下载失败"),
    
    // 网络错误
    NETWORK_ERROR(506, "网络连接失败"),
    
    // 服务不可用
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),
    
    // 重复操作
    DUPLICATE_OPERATION(507, "重复操作"),
    
    // 数据已存在
    DATA_EXISTS(508, "数据已存在"),
    
    // 数据不存在
    DATA_NOT_EXISTS(509, "数据不存在"),
    
    // 验证失败
    VALIDATE_FAILED(510, "数据验证失败"),
    
    // 登录失败
    LOGIN_FAILED(511, "登录失败"),
    
    // 用户不存在
    USER_NOT_EXISTS(512, "用户不存在"),
    
    // 密码错误
    PASSWORD_ERROR(513, "密码错误"),
    
    // 用户已禁用
    USER_DISABLED(514, "用户已被禁用"),
    
    // 验证码错误
    CAPTCHA_ERROR(515, "验证码错误"),
    
    // 会话超时
    SESSION_TIMEOUT(516, "会话已超时"),
    
    // 并发操作
    CONCURRENT_OPERATION(517, "并发操作冲突");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}