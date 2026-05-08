package top.jxma.springbootsamples.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.jxma.springbootsamples.config.MailScheduleProperties;
import top.jxma.springbootsamples.dto.UpdateScheduleRequest;

import jakarta.annotation.PostConstruct;
import java.time.LocalTime;

@Service
public class MailScheduleService {

    private final MailScheduleProperties scheduleProperties;
    private final MailService mailService;
    private final WeatherService weatherService;

    private volatile boolean birthdaySentThisRun = false;
    private volatile boolean weatherSentThisRun = false;

    @Autowired
    public MailScheduleService(MailScheduleProperties scheduleProperties,
                                MailService mailService,
                                WeatherService weatherService) {
        this.scheduleProperties = scheduleProperties;
        this.mailService = mailService;
        this.weatherService = weatherService;
    }

    @PostConstruct
    public void init() {
        birthdaySentThisRun = false;
        weatherSentThisRun = false;
    }

    public void resetSentStatus() {
        birthdaySentThisRun = false;
        weatherSentThisRun = false;
    }

    public void resetBirthdaySentStatus() {
        birthdaySentThisRun = false;
    }

    public void resetWeatherSentStatus() {
        weatherSentThisRun = false;
    }

    public MailScheduleProperties getScheduleProperties() {
        return scheduleProperties;
    }

    public boolean isBirthdaySentThisRun() {
        return birthdaySentThisRun;
    }

    public boolean isWeatherSentThisRun() {
        return weatherSentThisRun;
    }

    public void updateBirthdayConfig(UpdateScheduleRequest request) {
        if (request.getEnabled() != null) {
            scheduleProperties.getBirthday().setEnabled(request.getEnabled());
        }
        if (request.getReceiver() != null) {
            scheduleProperties.getBirthday().setReceiver(request.getReceiver());
        }
        if (request.getSendTime() != null) {
            scheduleProperties.getBirthday().setSendTime(request.getSendTime());
        }
    }

    public void updateWeatherConfig(UpdateScheduleRequest request) {
        if (request.getEnabled() != null) {
            scheduleProperties.getWeather().setEnabled(request.getEnabled());
        }
        if (request.getReceiver() != null) {
            scheduleProperties.getWeather().setReceiver(request.getReceiver());
        }
        if (request.getSendTime() != null) {
            scheduleProperties.getWeather().setSendTime(request.getSendTime());
        }
    }

    public boolean shouldSendBirthdayMail(LocalTime now) {
        if (birthdaySentThisRun) {
            return false;
        }
        if (!Boolean.TRUE.equals(scheduleProperties.getBirthday().getEnabled())) {
            return false;
        }
        try {
            LocalTime sendTime = LocalTime.parse(scheduleProperties.getBirthday().getSendTime());
            return !now.isBefore(sendTime);
        } catch (Exception e) {
            System.err.println("Failed to parse birthday send time: " + e.getMessage());
            return false;
        }
    }

    public boolean shouldSendWeatherMail(LocalTime now) {
        if (weatherSentThisRun) {
            return false;
        }
        if (!Boolean.TRUE.equals(scheduleProperties.getWeather().getEnabled())) {
            return false;
        }
        try {
            LocalTime sendTime = LocalTime.parse(scheduleProperties.getWeather().getSendTime());
            return !now.isBefore(sendTime);
        } catch (Exception e) {
            System.err.println("Failed to parse weather send time: " + e.getMessage());
            return false;
        }
    }

    public boolean sendBirthdayMail() {
        try {
            String receiver = scheduleProperties.getBirthday().getReceiver();
            if (receiver == null || receiver.isEmpty()) {
                System.err.println("Birthday mail receiver is empty");
                return false;
            }
            System.out.println("Preparing to send birthday blessing mail...");
            System.out.println("Recipient: " + receiver);
            System.out.println("Send time config: " + scheduleProperties.getBirthday().getSendTime());
            System.out.println("Current time: " + LocalTime.now());

            mailService.sendBirthdayBlessingMail(receiver);

            System.out.println("Send result: SUCCESS");
            birthdaySentThisRun = true;
            System.out.println("Marked as sent for this run");
            return true;
        } catch (Exception e) {
            System.err.println("Send result: FAILED - " + e.getMessage());
            birthdaySentThisRun = true;
            return false;
        }
    }

    public boolean sendWeatherMail() {
        try {
            String receiver = scheduleProperties.getWeather().getReceiver();
            if (receiver == null || receiver.isEmpty()) {
                System.err.println("Weather mail receiver is empty");
                return false;
            }
            System.out.println("Preparing to send weather mail...");
            System.out.println("Recipient: " + receiver);
            System.out.println("Send time config: " + scheduleProperties.getWeather().getSendTime());
            System.out.println("Current time: " + LocalTime.now());

            var weatherInfo = weatherService.fetchWeatherInfo();
            if ("未知".equals(weatherInfo.getWeatherText()) && "--".equals(weatherInfo.getTemperature())) {
                System.err.println("Weather data failed to retrieve, skip sending");
                weatherSentThisRun = true;
                return false;
            }

            mailService.sendWeatherMail(receiver, weatherInfo);

            System.out.println("Send result: SUCCESS");
            weatherSentThisRun = true;
            System.out.println("Marked as sent for this run");
            return true;
        } catch (Exception e) {
            System.err.println("Send result: FAILED - " + e.getMessage());
            weatherSentThisRun = true;
            return false;
        }
    }
}
