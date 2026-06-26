package com.carrental.service;

import com.carrental.entity.Admin;

public interface AdminService {
    Admin login(String username, String password) throws Exception;
    Admin getById(Long id);
    Admin register(Admin admin) throws Exception;
}
