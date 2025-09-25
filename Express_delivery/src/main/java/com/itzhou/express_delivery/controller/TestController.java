package com.itzhou.express_delivery.controller;

import com.itzhou.express_delivery.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 */
@Tag(name = "系统测试", description = "系统测试相关接口")
@RestController
@RequestMapping("/v1/test")
public class TestController {
    
    /**
     * 健康检查
     */
    @Operation(summary = "健康检查", description = "检查系统是否正常运行")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("系统运行正常");
    }
    
    /**
     * 版本信息
     */
    @Operation(summary = "版本信息", description = "获取系统版本信息")
    @GetMapping("/version")
    public Result<String> version() {
        return Result.success("v1.0.0");
    }
}