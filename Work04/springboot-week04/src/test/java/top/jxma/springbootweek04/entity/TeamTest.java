package top.jxma.springbootweek04.entity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TeamTest {
    
    private Team team = new Team();
    
    @Test
    void testTeam() {
        // 设置测试数据
        team.setLeader("张三");
        team.setAge(32);
        team.setEmail("zhangsan@qq.com");
        team.setPhone("13988881111");
        team.setCreateTime(LocalDate.of(2019, 6, 1));
        
        // 测试校验规则
        assertTrue(team.getLeader().length() >= 2 && team.getLeader().length() <= 10);
        assertTrue(team.getAge() >= 30 && team.getAge() <= 60);
        assertTrue(team.getEmail().matches("\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*"));
        assertTrue(team.getPhone().matches("[1][3-9][0-9]{9}"));
        assertTrue(team.getCreateTime().isBefore(LocalDate.now()));
    }
}