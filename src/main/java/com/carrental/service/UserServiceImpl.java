package com.carrental.service;

import com.carrental.entity.User;
import com.carrental.repository.UserRepository;
import com.carrental.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User register(User user) throws Exception {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new Exception("Username is already taken!");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new Exception("Email is already registered!");
        }
        // Hash password before saving
        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User login(String username, String password) throws Exception {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new Exception("Invalid username or password!");
        }
        User user = userOpt.get();
        String hashedInputPassword = PasswordUtil.hashPassword(password);
        if (!user.getPassword().equals(hashedInputPassword)) {
            throw new Exception("Invalid username or password!");
        }
        return user;
    }

    @Override
    public User getById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User updateProfile(Long id, User updatedUser) throws Exception {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new Exception("User not found!"));

        // Check email uniqueness if modified
        if (!existingUser.getEmail().equals(updatedUser.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new Exception("Email is already registered by another user!");
            }
            existingUser.setEmail(updatedUser.getEmail());
        }

        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());

        // Update password if a new one is provided and not empty
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().trim().isEmpty()) {
            existingUser.setPassword(PasswordUtil.hashPassword(updatedUser.getPassword()));
        }

        return userRepository.save(existingUser);
    }

    @Override
    public List<User> getAllCustomers() {
        return userRepository.findAll();
    }
}
