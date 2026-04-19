package top.jxma.springbootweek04.entity;

import jakarta.validation.constraints.*;
import lombok.Data;
import jakarta.validation.constraints.Size;

// Deleted:import org.hibernate.validator.constraints.Length;

// Deleted:import javax.validation.constraints.*;

import java.time.LocalDate;

@Data
public class Team {
    @NotNull(message = "负责人姓名不能为空")
    @Size(min = 2, max = 10, message = "负责人姓名长度 2-10 位")
    private String leader;

    @Max(value = 60, message = "年龄不能大于 60")
    @Min(value = 30, message = "年龄不能小于 30")
    private Integer age;

    @NotNull(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotNull(message = "手机号不能为空")
    @Pattern(regexp = "[1][3-9][0-9]{9}", message = "手机号格式不正确")
    private String phone;

    @NotNull(message = "创建时间不能为空")
    @Past(message = "创建时间必须早于当前时间")
    private LocalDate createTime;
}
