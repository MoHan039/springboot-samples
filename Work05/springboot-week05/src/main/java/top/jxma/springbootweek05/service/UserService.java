package top.jxma.springbootweek05.service;

import top.jxma.springbootweek05.entity.User;

import java.util.List;

public interface UserService {
    List<User> selectAll();
}