package top.jxma.springbootwork02.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * @author jxma
 * @date 2026/3/12
 * @description Student 实体类
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Student {
    private Long id;
    private String name;
    private String gender;
    private LocalDate birthday;
    private Phone phone;
}
