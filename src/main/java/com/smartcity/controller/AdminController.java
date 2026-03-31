package com.smartcity.controller;

import com.smartcity.model.User;
import com.smartcity.model.Role;
import com.smartcity.repository.UserRepository;
import com.smartcity.repository.RoleRepository;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔹 Show all users
    @GetMapping("/users")
public String showUsers(Model model) {

    model.addAttribute("users", userRepository.findAll());

    // 👇 ADD THESE THREE LINES HERE
    model.addAttribute("totalUsers", userRepository.count());
    model.addAttribute("activeUsers", userRepository.countByEnabled(true));
    model.addAttribute("disabledUsers", userRepository.countByEnabled(false));

    model.addAttribute("activePage", "users");

    return "admin/users";
}

    // 🔹 Show create user form
    @GetMapping("/users/new")
    public String createUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/create-user";
    }

    // 🔹 Save new user
    @PostMapping("/users")
    public String saveUser(@Valid @ModelAttribute User user,
                           BindingResult result,
                           @RequestParam(required = false) List<Long> roleIds,
                           Model model) {

        if (result.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            return "admin/create-user";
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists!");
            model.addAttribute("roles", roleRepository.findAll());
            return "admin/create-user";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (roleIds != null) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
            user.setRoles(roles);
        }

        userRepository.save(user);

        return "redirect:/admin/users?success";
    }

    // 🔹 Toggle Enable / Disable User
    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setEnabled(!user.isEnabled());
        userRepository.save(user);

        return "redirect:/admin/users";
    }

    // 🔹 Edit user form
    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        model.addAttribute("roles", roleRepository.findAll());

        return "admin/edit-user";
    }

    // 🔹 Update user
    @PostMapping("/users/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @RequestParam(required = false) String password,
                             @RequestParam(required = false) List<Long> roleIds,
                             @RequestParam(defaultValue = "false") boolean enabled) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (password != null && !password.isBlank()) {
            user.setPassword(passwordEncoder.encode(password));
        }

        user.setEnabled(enabled);

        if (roleIds != null) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
            user.setRoles(roles);
        } else {
            user.setRoles(new HashSet<>());
        }

        userRepository.save(user);

        return "redirect:/admin/users?updated";
    }
}