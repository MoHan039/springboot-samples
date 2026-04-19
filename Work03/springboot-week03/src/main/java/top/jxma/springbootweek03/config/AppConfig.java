package top.jxma.springbootweek03.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private String name;
    private String version;
    private String description;
    private List<String> envs;
    private Author author;
    private Integer tokens;
    private Boolean enabled = true;

    @Data
    public static class Author {
        private String name;
        private String website;
        private String email;
    }
}