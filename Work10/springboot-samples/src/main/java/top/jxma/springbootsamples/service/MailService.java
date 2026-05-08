package top.jxma.springbootsamples.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import top.jxma.springbootsamples.dto.WeatherInfo;

import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Autowired
    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendSimpleMail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("514876877@qq.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    public void sendHtmlMail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom("514876877@qq.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        mailSender.send(message);
    }

    public void sendMailWithAttachment(String to, String subject, String text, File... attachments) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom("514876877@qq.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text);
        for (File attachment : attachments) {
            DataSource dataSource = new FileDataSource(attachment);
            helper.addAttachment(attachment.getName(), dataSource);
        }
        mailSender.send(message);
    }

    public void sendMailWithUploadedFiles(String to, String subject, String text, MultipartFile... files) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom("514876877@qq.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text);
        for (MultipartFile file : files) {
            try {
                ByteArrayResource resource = new ByteArrayResource(file.getBytes());
                helper.addAttachment(file.getOriginalFilename(), resource, file.getContentType());
            } catch (java.io.IOException e) {
                throw new RuntimeException(e);
            }
        }
        mailSender.send(message);
    }

    public void sendBirthdayBlessingMail(String to) throws MessagingException {
        String subject = "Campus 定时生日祝福";
        String htmlContent = """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                    <meta charset="UTF-8">
                    <title>生日祝福</title>
                    <style>
                        body {
                            font-family: 'Microsoft YaHei', Arial, sans-serif;
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                            margin: 0;
                            padding: 40px;
                            min-height: 400px;
                        }
                        .card {
                            max-width: 500px;
                            margin: 0 auto;
                            background: white;
                            border-radius: 20px;
                            padding: 40px;
                            text-align: center;
                            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                        }
                        .cake {
                            font-size: 80px;
                            margin: 20px 0;
                        }
                        h1 {
                            color: #764ba2;
                            margin: 0 0 20px 0;
                        }
                        p {
                            color: #555;
                            line-height: 1.8;
                            font-size: 16px;
                        }
                        .signature {
                            margin-top: 30px;
                            color: #999;
                            font-size: 14px;
                        }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <div class="cake">🎂</div>
                        <h1>生日快乐！</h1>
                        <p>亲爱的朋友，<br>
                        在这个特别的日子里，<br>
                        祝你生日快乐！<br>
                        愿你每天都开心快乐，<br>
                        心想事成，万事如意！</p>
                        <div class="signature">—— Campus 定时任务系统 送上祝福</div>
                    </div>
                </body>
                </html>
                """;
        sendHtmlMail(to, subject, htmlContent);
    }

    public void sendWeatherMail(String to, String cityName, String weatherText, String temperature, String humidity, String windDirection) throws MessagingException {
        WeatherInfo weatherInfo = new WeatherInfo();
        weatherInfo.setCityName(cityName);
        weatherInfo.setWeatherText(weatherText);
        weatherInfo.setTemperature(temperature);
        weatherInfo.setHumidity(humidity);
        weatherInfo.setWindDir(windDirection);
        sendWeatherMail(to, weatherInfo);
    }

    public void sendWeatherMail(String to, WeatherInfo weatherInfo) throws MessagingException {
        String subject = weatherInfo.getCityName() + " 天气预报";
        
        String htmlContent = String.format("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                    <meta charset="UTF-8">
                    <title>天气预报</title>
                    <style>
                        body {
                            font-family: 'Microsoft YaHei', Arial, sans-serif;
                            background: linear-gradient(135deg, #4facfe 0%%, #00f2fe 100%%);
                            margin: 0;
                            padding: 40px;
                            min-height: 400px;
                        }
                        .card {
                            max-width: 500px;
                            margin: 0 auto;
                            background: white;
                            border-radius: 20px;
                            padding: 40px;
                            text-align: center;
                            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                        }
                        .weather-icon {
                            font-size: 80px;
                            margin: 20px 0;
                        }
                        h1 {
                            color: #1e88e5;
                            margin: 0 0 20px 0;
                        }
                        .weather-info {
                            background: linear-gradient(135deg, #f5f7fa 0%%, #c3cfe2 100%%);
                            border-radius: 15px;
                            padding: 25px;
                            margin: 20px 0;
                        }
                        .info-item {
                            display: flex;
                            justify-content: space-between;
                            padding: 12px 0;
                            border-bottom: 1px solid #e0e0e0;
                        }
                        .info-item:last-child {
                            border-bottom: none;
                        }
                        .info-label {
                            color: #666;
                            font-weight: 500;
                        }
                        .info-value {
                            color: #333;
                            font-weight: bold;
                        }
                        .temp {
                            font-size: 48px;
                            color: #ff5722;
                            margin: 10px 0;
                        }
                        .update-time {
                            font-size: 12px;
                            color: #999;
                            margin-top: 15px;
                        }
                        .signature {
                            margin-top: 30px;
                            color: #999;
                            font-size: 14px;
                        }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <div class="weather-icon">☀️</div>
                        <h1>%s 天气预报</h1>
                        <div class="temp">%s°C</div>
                        <div class="weather-info">
                            <div class="info-item">
                                <span class="info-label">天气状况</span>
                                <span class="info-value">%s</span>
                            </div>
                            <div class="info-item">
                                <span class="info-label">温度</span>
                                <span class="info-value">%s°C</span>
                            </div>
                            <div class="info-item">
                                <span class="info-label">湿度</span>
                                <span class="info-value">%s%%</span>
                            </div>
                            <div class="info-item">
                                <span class="info-label">风向</span>
                                <span class="info-value">%s</span>
                            </div>
                        </div>
                        <div class="update-time">更新时间: %s</div>
                        <div class="signature">—— Campus 定时任务系统 实时播报</div>
                    </div>
                </body>
                </html>
                """, 
                weatherInfo.getCityName(),
                weatherInfo.getTemperature(),
                weatherInfo.getWeatherText(),
                weatherInfo.getTemperature(),
                weatherInfo.getHumidity(),
                weatherInfo.getWindDir(),
                weatherInfo.getUpdateTime());
        
        sendHtmlMail(to, subject, htmlContent);
    }
}
