package top.jxma.springbootweek03.controller;

import jakarta.annotation.Resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootweek03.common.Result;
import top.jxma.springbootweek03.config.AppConfig;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/config")
public class BaseConfigController {
    private String contextPath;

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${app.name}")
    private String Name;

    // 默认值
    @Value("${app.version:1.0.0}")
    private String version;

    @Value("${app.description}")
    private String description;

    @GetMapping()
    public Result<Map<String, Object>> getConfigInfoSimple() {
        Map<String, Object> map = Map.of(
                "contextPath", contextPath,
                "applicationName", applicationName,
                "appName", Name,
                "version", version,
                "description", description
        );
        return Result.success(map);
    }
}