package top.jxma.springbootweek04.service;

public class ChineseMessageService implements MessageService {
    @Override
    public String getMessage() {
        return "你好，这是来自@Bean注解创建的Bean！";
    }
}