package top.jxma.springbootweek04;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 核心注解：自动扫描当前包及子包
@SpringBootApplication
public class SpringbootWeek04Application {
    public static void main(String[] args) {
        SpringApplication.run(SpringbootWeek04Application.class, args);
    }
}