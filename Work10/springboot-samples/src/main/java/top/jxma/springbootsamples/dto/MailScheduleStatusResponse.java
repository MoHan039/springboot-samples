package top.jxma.springbootsamples.dto;

import top.jxma.springbootsamples.config.MailScheduleProperties;

public class MailScheduleStatusResponse {
    private TaskStatus birthday;
    private TaskStatus weather;

    public MailScheduleStatusResponse(MailScheduleProperties.TaskConfig birthdayConfig,
                                        Boolean birthdaySent,
                                        MailScheduleProperties.TaskConfig weatherConfig,
                                        Boolean weatherSent) {
        this.birthday = new TaskStatus(birthdayConfig, birthdaySent);
        this.weather = new TaskStatus(weatherConfig, weatherSent);
    }

    public TaskStatus getBirthday() {
        return birthday;
    }

    public void setBirthday(TaskStatus birthday) {
        this.birthday = birthday;
    }

    public TaskStatus getWeather() {
        return weather;
    }

    public void setWeather(TaskStatus weather) {
        this.weather = weather;
    }

    public static class TaskStatus {
        private Boolean enabled;
        private String receiver;
        private String sendTime;
        private Boolean sentThisRun;

        public TaskStatus(MailScheduleProperties.TaskConfig config, Boolean sentThisRun) {
            this.enabled = config.getEnabled();
            this.receiver = config.getReceiver() != null && !config.getReceiver().isEmpty() ? "configured" : "empty";
            this.sendTime = config.getSendTime();
            this.sentThisRun = sentThisRun;
        }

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

        public Boolean getSentThisRun() {
            return sentThisRun;
        }

        public void setSentThisRun(Boolean sentThisRun) {
            this.sentThisRun = sentThisRun;
        }
    }
}
