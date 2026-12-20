package com.myrecipe.controller;

import com.myrecipe.model.AppUser;
import com.myrecipe.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/recipes";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String registerPost(
            @RequestParam String email, @RequestParam String password, Model model) {
        if (email == null
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || email.length() > 180
                || password == null
                || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("error", "Geçerli e-posta ve 8-72 karakterlik şifre girin.");
            return "register";
        }
        email = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (users.existsByEmail(email)) {
            model.addAttribute("error", "Bu e-posta zaten kayıtlı.");
            return "register";
        }
        users.save(new AppUser(email, encoder.encode(password)));
        return "redirect:/login?registered";
    }
}
