package com.myrecipe.controller;

import com.myrecipe.model.Category;
import com.myrecipe.model.Cuisine;
import com.myrecipe.model.Role;
import com.myrecipe.service.AdminService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Her yönetim isteğinden önce oturumdaki kullanıcının güncel rolünü doğrula.
    @ModelAttribute
    public void checkAdmin(Authentication auth) {
        adminService.requireAdmin(auth.getName());
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", adminService.listUsers());
        model.addAttribute("roles", Role.values());
        model.addAttribute("categories", adminService.listCategories());
        model.addAttribute("cuisines", adminService.listCuisines());
        return "admin-users";
    }

    @PostMapping("/categories")
    public ResponseEntity<Category> saveCategory(
            @RequestParam(required = false) Long id, @RequestParam String name) {
        Category category = adminService.saveCategory(id, name);
        return ResponseEntity.status(id == null ? HttpStatus.CREATED : HttpStatus.OK)
                .body(category);
    }

    @PostMapping("/cuisines")
    public ResponseEntity<Cuisine> saveCuisine(
            @RequestParam(required = false) Long id, @RequestParam String name) {
        Cuisine cuisine = adminService.saveCuisine(id, name);
        return ResponseEntity.status(id == null ? HttpStatus.CREATED : HttpStatus.OK)
                .body(cuisine);
    }

    @PostMapping("/categories/{id}/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
    }

    @PostMapping("/cuisines/{id}/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCuisine(@PathVariable Long id) {
        adminService.deleteCuisine(id);
    }

    // Kullanımdaki bir kategori veya mutfak için veritabanı silmeyi engeller.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Void> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PostMapping("/users/{id}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeRole(@PathVariable Long id, @RequestParam Role role) {
        adminService.changeRole(id, role);
    }

    @PostMapping("/users/{id}/viewer")
    public String makeViewer(@PathVariable Long id) {
        adminService.changeRole(id, Role.VIEWER);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/user")
    public String makeUser(@PathVariable Long id) {
        adminService.changeRole(id, Role.USER);
        return "redirect:/admin/users";
    }
}
