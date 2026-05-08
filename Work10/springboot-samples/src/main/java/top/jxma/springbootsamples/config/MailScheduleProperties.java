package top.jxma.springbootsamples.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "mail-schedule")
public class MailScheduleProperties {

    private TaskConfig birthday = new TaskConfig();
    private TaskConfig weather = new TaskConfig();
    private Long scanIntervalMs = 10000L;
    private Boolean runOncePerStartup = true;

    public TaskConfig getBirthday() {
        return birthday;
    }

    public void setBirthday(TaskConfig birthday) {
        this.birthday = birthday;
    }

    public TaskConfig getWeather() {
        return weather;
    }

    public void setWeather(TaskConfig weather) {
        this.weather = weather;
    }

    public Long getScanIntervalMs() {
        return scanIntervalMs;
    }

    public void setScanIntervalMs(Long scanIntervalMs) {
        this.scanIntervalMs = scanIntervalMs;
    }

    public Boolean getRunOncePerStartup() {
        return runOncePerStartup;
    }

    public void setRunOncePerStartup(Boolean runOncePerStartup) {
        this.runOncePerStartup = runOncePerStartup;
    }

    public static class TaskConfig {
        private Boolean enabled = true;
        private String receiver = "514876877@qq.com";
        private String sendTime = "09:00";

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public String getReceiver() {
            return receiver;
        }

        public void setReceiver(String receiver) {
            this.receiver = receiver;
        }

        public String getSendTime() {
            return sendTime;
        }

        public void setSendTime(String sendTime) {
            this.sendTime = sendTime;
        }
    }
}
