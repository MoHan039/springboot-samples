package top.jxma.springbootsamples.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import top.jxma.springbootsamples.config.MailScheduleProperties;
import top.jxma.springbootsamples.service.MailScheduleService;

import java.time.LocalTime;

@Component
public class MailScheduleChecker {

    private final MailScheduleService mailScheduleService;

    @Autowired
    public MailScheduleChecker(MailScheduleService mailScheduleService) {
        this.mailScheduleService = mailScheduleService;
    }

    @Scheduled(fixedDelayString = "${mail-schedule.scan-interval-ms:10000}")
    public void checkAndSendScheduledMails() {
        LocalTime now = LocalTime.now();
        String threadName = Thread.currentThread().getName();

        System.out.println("========================================");
        System.out.println("定时任务扫描开始：当前时间 " + now + ", 线程 " + threadName);
        System.out.println("----------------------------------------");

        MailScheduleProperties props = mailScheduleService.getScheduleProperties();

        System.out.println("【生日祝福】");
        System.out.println("  enabled=" + props.getBirthday().getEnabled());
        System.out.println("  receiver=" + (props.getBirthday().getReceiver() != null && !props.getBirthday().getReceiver().isEmpty() ? "已配置" : "未配置"));
        System.out.println("  sendTime=" + props.getBirthday().getSendTime());
        System.out.println("  sentThisRun=" + mailScheduleService.isBirthdaySentThisRun());
        System.out.println("  shouldSend=" + mailScheduleService.shouldSendBirthdayMail(now));

        System.out.println("【天气预报】");
        System.out.println("  enabled=" + props.getWeather().getEnabled());
        System.out.println("  receiver=" + (props.getWeather().getReceiver() != null && !props.getWeather().getReceiver().isEmpty() ? "已配置" : "未配置"));
        System.out.println("  sendTime=" + props.getWeather().getSendTime());
        System.out.println("  sentThisRun=" + mailScheduleService.isWeatherSentThisRun());
        System.out.println("  shouldSend=" + mailScheduleService.shouldSendWeatherMail(now));

        System.out.println("----------------------------------------");

        if (mailScheduleService.shouldSendBirthdayMail(now)) {
            System.out.println("→ 触发发送生日祝福邮件");
            mailScheduleService.sendBirthdayMail();
        }

        if (mailScheduleService.shouldSendWeatherMail(now)) {
            System.out.println("→ 触发发送天气预报邮件");
            mailScheduleService.sendWeatherMail();
        }

        System.out.println("========================================");
    }
}
