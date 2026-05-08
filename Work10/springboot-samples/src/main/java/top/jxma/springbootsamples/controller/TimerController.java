package top.jxma.springbootsamples.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootsamples.service.ScheduledTaskService;

@RestController
public class TimerController {

    private final ScheduledTaskService scheduledTaskService;

    @Autowired
    public TimerController(ScheduledTaskService scheduledTaskService) {
        this.scheduledTaskService = scheduledTaskService;
    }

    @GetMapping("/timer/remind")
    public String scheduleReminder(@RequestParam(defaultValue = "5000") long delayMs) {
        scheduledTaskService.scheduleTimerTask(delayMs);
        return "定时提醒已设置，将在 " + delayMs + " 毫秒后触发";
    }

    @GetMapping("/timer/countdown")
    public String startCountdown(@RequestParam(defaultValue = "10") long seconds) {
        scheduledTaskService.startCountdown(seconds);
        return "倒计时已开始，共 " + seconds + " 秒";
    }
}
