package top.jxma.springbootweek04.service;

public class EnglishMessageService implements MessageService {
    @Override
    public String getMessage() {
        return "Hello, this is a Bean created by @Bean annotation!";
    }
}