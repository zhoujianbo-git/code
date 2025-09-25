package com.itzhou.express_delivery.common;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 统一响应结果类
 * @param <T> 响应数据类型
 */
@Data
public class Result<T> {
    /**
     * 响应状态码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 响应时间戳
     */
    private LocalDateTime timestamp;
    
    public Result() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        return result;
    }
    
    /**
     * 成功响应（有数据）
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = success();
        result.setData(data);
        return result;
    }
    
    /**
     * 成功响应（自定义消息和数据）
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = success(data);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 创建成功响应（201状态码）
     */
    public static <T> Result<T> created(T data) {
        Result<T> result = new Result<>();
        result.setCode(201);
        result.setMessage("创建成功");
        result.setData(data);
        return result;
    }
    
    /**
     * 创建成功响应（自定义消息）
     */
    public static <T> Result<T> created(String message, T data) {
        Result<T> result = created(data);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 错误响应（自定义状态码和消息）
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 错误响应（默认500状态码）
     */
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }
    
    /**
     * 参数错误响应（400状态码）
     */
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }
    
    /**
     * 未授权响应（401状态码）
     */
    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }
    
    /**
     * 禁止访问响应（403状态码）
     */
    public static <T> Result<T> forbidden(String message) {
        return error(403, message);
    }
    
    /**
     * 资源不存在响应（404状态码）
     */
    public static <T> Result<T> notFound(String message) {
        return error(404, message);
    }
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code != null && this.code == 200;
    }
}