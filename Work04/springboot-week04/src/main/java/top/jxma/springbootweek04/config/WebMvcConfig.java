package top.jxma.springbootweek04.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 扩展消息转换器
     * 解决2个核心问题：LocalDateTime日期格式统一、Long类型转字符串避免前端精度丢失
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 定义全局日期格式化规则
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 【红框核心代码】构建 ObjectMapper，配置序列化规则
        ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json()
                .modules(
                        // 模块1：Java8时间类型处理模块，自定义LocalDateTime的序列化格式
                        new JavaTimeModule()
                                .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter)),
                        // 模块2：自定义简单模块，处理Long类型转字符串
                        new SimpleModule()
                                .addSerializer(Long.class, ToStringSerializer.instance)
                                .addSerializer(Long.TYPE, ToStringSerializer.instance) // 兼容基本类型long
                )
                .build();

        // 用自定义的ObjectMapper，创建消息转换器并添加到列表
        converters.add(0, new MappingJackson2HttpMessageConverter(objectMapper));
    }
}