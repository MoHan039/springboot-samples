package top.jxma.springbootweek09.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Slf4j
public class HelloController {

    @GetMapping("/hello")
    public ResponseEntity<String> getHello() {
        log.info("[HelloController] handle /api/hello");
        return ResponseEntity.ok("hello");
    }

    @GetMapping("/world")
    public ResponseEntity<String> getWorld() {
        log.info("[HelloController] handle /api/world");
        return ResponseEntity.ok("world");
    }
}
