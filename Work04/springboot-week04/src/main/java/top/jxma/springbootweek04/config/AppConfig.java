package top.jxma.springbootweek04.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.jxma.springbootweek04.service.ChineseMessageService;
import top.jxma.springbootweek04.service.EnglishMessageService;
import top.jxma.springbootweek04.service.MessageService;

@Configuration
public class AppConfig {
    @Bean
    public MessageService chineseMessageService() {
        return new ChineseMessageService();
    }
    
    @Bean(name = "englishMessage")
    public MessageService englishMessageService() {
        return new EnglishMessageService();
    }
    
    @Bean
    public String appName() {
        return "SpringBoot Bean Demo";
    }
}