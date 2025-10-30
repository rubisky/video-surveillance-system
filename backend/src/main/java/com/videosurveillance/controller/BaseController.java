package com.videosurveillance.controller;

import com.videosurveillance.common.result.Result;
import com.videosurveillance.common.result.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 基础控制器
 * 提供通用的响应构建方法
 */
public class BaseController {
    
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 构建成功响应
     */
    protected <T> Result<T> success() {
        return Result.success();
    }

    /**
     * 构建成功响应并返回数据
     */
    protected <T> Result<T> success(T data) {
        return Result.success(data);
    }

    /**
     * 构建成功响应并返回数据和消息
     */
    protected <T> Result<T> success(T data, String message) {
        return Result.success(data, message);
    }

    /**
     * 构建失败响应
     */
    protected <T> Result<T> error() {
        return Result.error();
    }

    /**
     * 构建失败响应并返回错误消息
     */
    protected <T> Result<T> error(String message) {
        return Result.error(message);
    }

    /**
     * 构建失败响应并返回错误码和消息
     */
    protected <T> Result<T> error(ResultCode resultCode) {
        return Result.error(resultCode);
    }

    /**
     * 构建失败响应并返回错误码和自定义消息
     */
    protected <T> Result<T> error(ResultCode resultCode, String message) {
        return Result.error(resultCode, message);
    }

    /**
     * 构建失败响应并返回错误码、消息和数据
     */
    protected <T> Result<T> error(ResultCode resultCode, String message, T data) {
        return Result.error(resultCode, message, data);
    }
}