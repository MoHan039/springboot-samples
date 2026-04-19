package top.jxma.springbootweek05.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootweek05.entity.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @GetMapping("/demo")
    public List<User> demo() {
        List<User> users = new ArrayList<>();
        User user = new User();
        user.setId(1);
        user.setUsername("admin");
        user.setPassword("123456");
        user.setAge(20);
        user.setEmail("admin@example.com");
        user.setCreateTime(LocalDateTime.now());
        users.add(user);
        return users;
    }
}