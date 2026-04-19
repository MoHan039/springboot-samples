package top.jxma.springbootweek04.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootweek04.service.MessageService;

@RestController
public class BeanDemoController {
    
    @Autowired
    private MessageService chineseMessageService;
    
    @Autowired
    @Qualifier("englishMessage")
    private MessageService englishMessageService;
    
    @Autowired
    private String appName;
    
    @GetMapping("/chinese")
    public String getChineseMessage() {
        return chineseMessageService.getMessage();
    }
    
    @GetMapping("/english")
    public String getEnglishMessage() {
        return englishMessageService.getMessage();
    }
    
    @GetMapping("/app-name")
    public String getAppName() {
        return "应用名称: " + appName;
    }
}