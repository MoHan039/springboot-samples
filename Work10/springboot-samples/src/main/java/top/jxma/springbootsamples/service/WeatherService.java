package top.jxma.springbootsamples.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import top.jxma.springbootsamples.dto.WeatherInfo;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

@Service
public class WeatherService {

    @Value("${qweather.api-host:}")
    private String apiHost;

    @Value("${qweather.api-key:}")
    private String apiKey;

    @Value("${qweather.city-id:}")
    private String cityId;

    @Value("${qweather.city-name:NanJing}")
    private String cityName;

    @Value("${qweather.lang:zh}")
    private String lang;

    @Value("${qweather.now-weather-path:/v7/weather/now}")
    private String nowWeatherPath;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public WeatherService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public WeatherInfo fetchWeatherInfo() {
        System.out.println("========== 开始获取天气数据 ==========");
        System.out.println("API Host: " + apiHost);
        System.out.println("API Key 已配置: " + !apiKey.isEmpty());
        System.out.println("API Key 长度: " + (apiKey.isEmpty() ? 0 : apiKey.length()) + " 位");
        System.out.println("城市ID: " + cityId);
        System.out.println("城市名称: " + cityName);
        System.out.println("语言: " + lang);

        if (apiKey.isEmpty()) {
            System.err.println("错误: QWeather API Key 未配置!");
            System.err.println("请设置环境变量: QWEATHER_API_KEY=<你的API Key>");
            return getMockWeatherInfo("API Key 未配置");
        }

        String url = String.format("https://%s%s?location=%s&lang=%s",
                apiHost, nowWeatherPath, cityId, lang);

        System.out.println("请求路径: " + nowWeatherPath + "?location=" + cityId + "&lang=" + lang);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-QW-Api-Key", apiKey);
        headers.set("Accept", "application/json");
        headers.set("Accept-Encoding", "identity");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    byte[].class
            );

            int statusCode = response.getStatusCode().value();
            System.out.println("HTTP 状态码: " + statusCode);

            byte[] body = response.getBody();
            String responseBody = decodeResponseBody(body);
            System.out.println("响应体是否 gzip: " + isGzip(body));

            return parseWeatherInfo(responseBody);

        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return getMockWeatherInfo("HTTP 错误: " + e.getStatusCode().value());
        } catch (Exception e) {
            System.err.println("网络请求异常: " + e.getClass().getSimpleName());
            System.err.println("错误信息: " + e.getMessage());
            return getMockWeatherInfo("网络请求异常: " + e.getMessage());
        }
    }

    private boolean isGzip(byte[] body) {
        return body != null && body.length >= 2
                && (body[0] == (byte) 0x1F)
                && (body[1] == (byte) 0x8B);
    }

    private String decodeResponseBody(byte[] body) throws IOException {
        if (body == null || body.length == 0) {
            return "";
        }

        if (isGzip(body)) {
            try (GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(body))) {
                return new String(gzipInputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
        }

        return new String(body, StandardCharsets.UTF_8);
    }

    private void handleHttpError(HttpClientErrorException e) {
        int statusCode = e.getStatusCode().value();
        System.err.println("========== QWeather API 错误 ==========");
        System.err.println("HTTP 状态码: " + statusCode);

        if (statusCode == 401 || statusCode == 403) {
            System.err.println("错误类型: 身份认证失败 (401/403)");
            System.err.println("排查建议:");
            System.err.println("1. 请确认控制台创建的是 API KEY 凭据，而不是 JWT 凭据、项目ID、开发者ID");
            System.err.println("2. 请确认环境变量 QWEATHER_API_KEY 是否已配置");
            System.err.println("3. 请确认 API Key 没有空格、换行或复制错误");
            System.err.println("4. 请确认没有同时使用多种认证方式");
            System.err.println("5. 请确认当前 API Key 属于这个项目和这个 API Host");
            System.err.println("6. 请检查 API Key 是否有权限访问此接口");
        } else {
            System.err.println("错误类型: HTTP " + statusCode);
        }
        System.err.println("========================================");
    }

    private WeatherInfo parseWeatherInfo(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            System.err.println("错误: API 返回空响应");
            return getMockWeatherInfo("API 返回空响应");
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String code = root.path("code").asText();
            System.out.println("QWeather 返回 code: " + code);

            if (!"200".equals(code)) {
                String message = root.path("message").asText("未知错误");
                if (message.isEmpty()) {
                    message = root.path("error").path("detail").asText("未知错误");
                }
                System.err.println("错误: API 返回业务错误 code: " + code + ", 信息: " + message);
                return getMockWeatherInfo("API 业务错误: code=" + code);
            }

            WeatherInfo weatherInfo = new WeatherInfo();
            weatherInfo.setCityName(cityName);

            JsonNode now = root.path("now");
            weatherInfo.setWeatherText(now.path("text").asText("未知"));
            weatherInfo.setTemperature(now.path("temp").asText("--"));
            weatherInfo.setHumidity(now.path("humidity").asText("--"));
            weatherInfo.setWindDir(now.path("windDir").asText("未知"));
            weatherInfo.setUpdateTime(root.path("updateTime").asText("未知时间"));

            System.out.println("========== 天气数据获取成功 (真实数据) ==========");
            System.out.println("城市: " + weatherInfo.getCityName());
            System.out.println("天气: " + weatherInfo.getWeatherText());
            System.out.println("温度: " + weatherInfo.getTemperature() + "°C");
            System.out.println("湿度: " + weatherInfo.getHumidity() + "%");
            System.out.println("风向: " + weatherInfo.getWindDir());
            System.out.println("更新时间: " + weatherInfo.getUpdateTime());
            System.out.println("======================================");

            return weatherInfo;

        } catch (Exception e) {
            System.err.println("JSON 解析失败: " + e.getMessage());
            return getMockWeatherInfo("JSON 解析失败: " + e.getMessage());
        }
    }

    private WeatherInfo getMockWeatherInfo(String reason) {
        System.out.println("使用模拟天气数据 (原因: " + reason + ")");
        WeatherInfo weatherInfo = new WeatherInfo();
        weatherInfo.setCityName(cityName);
        weatherInfo.setWeatherText("晴");
        weatherInfo.setTemperature("25");
        weatherInfo.setHumidity("45");
        weatherInfo.setWindDir("东北风");
        weatherInfo.setUpdateTime(java.time.LocalDateTime.now().toString());
        return weatherInfo;
    }
}
