package com.carrental.controller;

import com.carrental.entity.Admin;
import com.carrental.entity.User;
import com.carrental.service.AdminService;
import com.carrental.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;
    private final AdminService adminService;

    @Autowired
    public AuthController(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    // 1. Customer Login Page
    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model, @RequestParam(value = "error", required = false) String error) {
        if (session.getAttribute("loggedInUser") != null) {
            return "redirect:/";
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "login";
    }

    // 2. Customer Login Post
    @PostMapping("/login")
    public String handleLogin(@RequestParam("username") String username,
                              @RequestParam("password") String password,
                              HttpSession session,
                              Model model) {
        try {
            User user = userService.login(username, password);
            session.setAttribute("loggedInUser", user);
            return "redirect:/";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    // 3. Customer Register Page
    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") != null) {
            return "redirect:/";
        }
        model.addAttribute("user", new User());
        return "register";
    }

    // 4. Customer Register Post
    @PostMapping("/register")
    public String handleRegister(@ModelAttribute("user") User user, Model model) {
        try {
            userService.register(user);
            return "redirect:/login?success=Registration successful! Please login.";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // 5. Customer Logout
    @GetMapping("/logout")
    public String handleLogout(HttpSession session) {
        session.removeAttribute("loggedInUser");
        session.invalidate();
        return "redirect:/login?message=Logged out successfully.";
    }

    // 6. Admin Login Page
    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session, Model model, @RequestParam(value = "error", required = false) String error) {
        if (session.getAttribute("loggedInAdmin") != null) {
            return "redirect:/admin/dashboard";
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "admin-login";
    }

    // 7. Admin Login Post
    @PostMapping("/admin/login/submit")
    public String handleAdminLogin(@RequestParam("username") String username,
                                   @RequestParam("password") String password,
                                   HttpSession session,
                                   Model model) {
        try {
            Admin admin = adminService.login(username, password);
            session.setAttribute("loggedInAdmin", admin);
            return "redirect:/admin/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin-login";
        }
    }

    // 8. Admin Logout
    @GetMapping("/admin/logout")
    public String handleAdminLogout(HttpSession session) {
        session.removeAttribute("loggedInAdmin");
        return "redirect:/admin/login?message=Logged out successfully.";
    }
}
