package top.jxma.springbootweek07.entity;

import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Long id;
    private String name;
    private int age;
    private String email;
    private Address address;
    private Date createTime;
    private Date updateTime;
}
