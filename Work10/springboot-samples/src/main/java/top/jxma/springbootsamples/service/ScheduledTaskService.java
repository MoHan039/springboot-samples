package top.jxma.springbootsamples.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ScheduledTaskService {

    // private final AtomicInteger countdownSeconds = new AtomicInteger(0);

    @PostConstruct
    public void init() {
        // startWaterReminder();
        System.out.println("定时任务服务已启动");
    }

    // @Scheduled(fixedDelay = 1000)
    // public void countdownTask() {
    //     int remaining = countdownSeconds.get();
    //     if (remaining > 0) {
    //         System.out.println(": 【倒计时】 ◎  " + remaining + " 秒");
    //         if (remaining % 5 == 0 && remaining != 15) {
    //             printReminder();
    //         }
    //         countdownSeconds.decrementAndGet();
    //     } else if (remaining == 0) {
    //         printReminder();
    //         countdownSeconds.set(15);
    //     }
    // }

    // private void startWaterReminder() {
    //     countdownSeconds.set(15);
    // }

    private void printReminder() {
        System.out.println("");
        System.out.println("══════════════════════════════════════════════════════════");
        System.out.println("                    ---【定时提醒】---");
        System.out.println("");
        System.out.println(" ☕ 该喝水/休息一下，活动活动颈椎吧！");
        System.out.println("");
        System.out.println("══════════════════════════════════════════════════════════");
    }

    public void startCountdown(long totalSeconds) {
        AtomicInteger remaining = new AtomicInteger((int) totalSeconds);
        Timer timer = new Timer();
        
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                int current = remaining.decrementAndGet();
                if (current > 0) {
                    System.out.println(": 【倒计时】 ◎  " + current + " 秒");
                } else {
                    System.out.println("");
                    System.out.println("══════════════════════════════════════════════════════════");
                    System.out.println("                    ---【定时提醒】---");
                    System.out.println("");
                    System.out.println(" ☕ 该喝水/休息一下，活动活动颈椎吧！");
                    System.out.println("");
                    System.out.println("══════════════════════════════════════════════════════════");
                    timer.cancel();
                }
            }
        }, 0, 1000);
    }

    public void scheduleTimerTask(long delayMs) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                System.out.println("");
                System.out.println("══════════════════════════════════════════════════════════");
                System.out.println("                    ---【定时提醒】---");
                System.out.println("");
                System.out.println(" ☕ 该喝水/休息一下，活动活动颈椎吧！");
                System.out.println("");
                System.out.println("══════════════════════════════════════════════════════════");
                timer.cancel();
            }
        }, delayMs);
    }
}
