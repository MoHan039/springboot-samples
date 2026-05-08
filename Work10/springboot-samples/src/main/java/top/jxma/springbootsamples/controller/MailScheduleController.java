package top.jxma.springbootsamples.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.jxma.springbootsamples.dto.MailScheduleStatusResponse;
import top.jxma.springbootsamples.dto.UpdateScheduleRequest;
import top.jxma.springbootsamples.service.MailScheduleService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/schedule")
public class MailScheduleController {

    private final MailScheduleService mailScheduleService;

    @Autowired
    public MailScheduleController(MailScheduleService mailScheduleService) {
        this.mailScheduleService = mailScheduleService;
    }

    @GetMapping("/config")
    public MailScheduleStatusResponse getConfig() {
        return new MailScheduleStatusResponse(
            mailScheduleService.getScheduleProperties().getBirthday(),
            mailScheduleService.isBirthdaySentThisRun(),
            mailScheduleService.getScheduleProperties().getWeather(),
            mailScheduleService.isWeatherSentThisRun()
        );
    }

    @PostMapping("/birthday")
    public Map<String, Object> updateBirthday(@RequestBody UpdateScheduleRequest request) {
        mailScheduleService.updateBirthdayConfig(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Birthday schedule updated");
        return result;
    }

    @PostMapping("/weather")
    public Map<String, Object> updateWeather(@RequestBody UpdateScheduleRequest request) {
        mailScheduleService.updateWeatherConfig(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Weather schedule updated");
        return result;
    }

    @PostMapping("/reset")
    public Map<String, Object> resetAllStatus() {
        mailScheduleService.resetSentStatus();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "All sent status reset, both tasks can send again");
        return result;
    }

    @PostMapping("/reset/birthday")
    public Map<String, Object> resetBirthdayStatus() {
        mailScheduleService.resetBirthdaySentStatus();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Birthday sent status reset, can send birthday mail again");
        return result;
    }

    @PostMapping("/reset/weather")
    public Map<String, Object> resetWeatherStatus() {
        mailScheduleService.resetWeatherSentStatus();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Weather sent status reset, can send weather mail again");
        return result;
    }

    @PostMapping("/trigger/birthday")
    public Map<String, Object> triggerBirthdayMail() {
        boolean success = mailScheduleService.sendBirthdayMail();
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "Birthday mail sent" : "Birthday mail failed to send");
        return result;
    }

    @PostMapping("/trigger/weather")
    public Map<String, Object> triggerWeatherMail() {
        boolean success = mailScheduleService.sendWeatherMail();
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "Weather mail sent" : "Weather mail failed to send");
        return result;
    }
}
