package com.carrental.service;

import com.carrental.entity.Admin;
import com.carrental.repository.AdminRepository;
import com.carrental.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;

    @Autowired
    public AdminServiceImpl(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public Admin login(String username, String password) throws Exception {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isEmpty()) {
            throw new Exception("Invalid admin username or password!");
        }
        Admin admin = adminOpt.get();
        String hashedInputPassword = PasswordUtil.hashPassword(password);
        if (!admin.getPassword().equals(hashedInputPassword)) {
            throw new Exception("Invalid admin username or password!");
        }
        return admin;
    }

    @Override
    public Admin getById(Long id) {
        return adminRepository.findById(id).orElse(null);
    }

    @Override
    public Admin register(Admin admin) throws Exception {
        if (adminRepository.findByUsername(admin.getUsername()).isPresent()) {
            throw new Exception("Admin username is already taken!");
        }
        admin.setPassword(PasswordUtil.hashPassword(admin.getPassword()));
        return adminRepository.save(admin);
    }
}
