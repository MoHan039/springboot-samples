package top.jxma.springbootweek04.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootweek04.common.Result;
import top.jxma.springbootweek04.entity.Team;

@RestController
@RequestMapping("/api/team")
public class TeamController {
    
    private static final Logger log = LoggerFactory.getLogger(TeamController.class);
    
    @PostMapping("/add")
    public Result<String> addTeam(@Validated @RequestBody Team team) {
        log.info("添加团队: {}", team);
        return Result.success("添加成功");
    }
}