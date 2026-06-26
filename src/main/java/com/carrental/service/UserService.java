package com.carrental.service;

import com.carrental.entity.User;
import java.util.List;

public interface UserService {
    User register(User user) throws Exception;
    User login(String username, String password) throws Exception;
    User getById(Long id);
    User updateProfile(Long id, User updatedUser) throws Exception;
    List<User> getAllCustomers();
}
