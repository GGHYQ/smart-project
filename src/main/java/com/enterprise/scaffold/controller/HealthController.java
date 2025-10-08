package com.enterprise.scaffold.controller;

import com.enterprise.scaffold.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "系统健康检查", description = "系统健康检查相关接口")
@RestController
public class HealthController extends ApiBaseController{

    @Operation(summary = "健康检查", description = "检查系统是否正常运行")
    @GetMapping("/health/check")
    public Result<Map<String, Object>> healthCheck() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", LocalDateTime.now());
        data.put("application", "smart-scaffold");
        data.put("version", "1.0.0");
        
        log.info("系统健康检查 - 状态正常");
        return Result.success("系统运行正常", data);
    }

    @Operation(summary = "就绪检查", description = "检查系统是否就绪")
    @GetMapping("/health/ready")
    public Result<Map<String, Object>> readyCheck() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "READY");
        data.put("timestamp", LocalDateTime.now());
        
        return Result.success("系统就绪", data);
    }

    @Operation(summary = "存活检查", description = "检查系统是否存活")
    @GetMapping("/health/live")
    public Result<Map<String, Object>> liveCheck() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "ALIVE");
        data.put("timestamp", LocalDateTime.now());
        
        return Result.success("系统存活", data);
    }
}