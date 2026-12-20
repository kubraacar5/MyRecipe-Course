package com.myrecipe.service;

import com.myrecipe.model.AppUser;
import com.myrecipe.model.Category;
import com.myrecipe.model.Cuisine;
import com.myrecipe.model.Role;
import com.myrecipe.repository.CategoryRepository;
import com.myrecipe.repository.CuisineRepository;
import com.myrecipe.repository.UserRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminService {
    private final UserRepository users;
    private final CategoryRepository categories;
    private final CuisineRepository cuisines;

    public AdminService(
            UserRepository users, CategoryRepository categories, CuisineRepository cuisines) {
        this.users = users;
        this.categories = categories;
        this.cuisines = cuisines;
    }

    public void requireAdmin(String email) {
        users.findByEmail(email)
                .filter(user -> user.role == Role.ADMIN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    public List<AppUser> listUsers() {
        return users.findAll(Sort.by("email"));
    }

    public List<Category> listCategories() {
        return categories.findAll(Sort.by("name"));
    }

    public List<Cuisine> listCuisines() {
        return cuisines.findAll(Sort.by("name"));
    }

    private String validateName(String name) {
        name = name.strip();
        if (name.isBlank() || name.length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return name;
    }

    public Category saveCategory(Long id, String name) {
        name = validateName(name);
        for (Category existing : categories.findAll()) {
            if (!existing.id.equals(id) && existing.name.equalsIgnoreCase(name)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        }

        Category category = id == null
                ? new Category()
                : categories.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        category.name = name;
        return categories.save(category);
    }

    public Cuisine saveCuisine(Long id, String name) {
        name = validateName(name);
        for (Cuisine existing : cuisines.findAll()) {
            if (!existing.id.equals(id) && existing.name.equalsIgnoreCase(name)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        }

        Cuisine cuisine = id == null
                ? new Cuisine()
                : cuisines.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        cuisine.name = name;
        return cuisines.save(cuisine);
    }

    public void deleteCategory(Long id) {
        categories.deleteById(id);
    }

    public void deleteCuisine(Long id) {
        cuisines.deleteById(id);
    }

    @Transactional
    public void changeRole(Long userId, Role newRole) {
        AppUser user =
                users.findById(userId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (user.role == Role.ADMIN || (newRole != Role.USER && newRole != Role.VIEWER)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (users.updateRoleIfCurrent(userId, user.role, newRole) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }
}
