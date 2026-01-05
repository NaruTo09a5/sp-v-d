package com.demo.service;

import com.demo.pojo.User;

public interface UserService {
    User login(String username, String password);
    User getUserByUsername(String username);
}