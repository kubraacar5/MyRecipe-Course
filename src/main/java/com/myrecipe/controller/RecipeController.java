package com.myrecipe.controller;

import com.myrecipe.dto.RecipeForm;
import com.myrecipe.model.AppUser;
import com.myrecipe.model.Category;
import com.myrecipe.model.Cuisine;
import com.myrecipe.model.Recipe;
import com.myrecipe.model.Role;
import com.myrecipe.repository.CategoryRepository;
import com.myrecipe.repository.CuisineRepository;
import com.myrecipe.repository.FavoriteRepository;
import com.myrecipe.repository.RecipeRepository;
import com.myrecipe.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Controller
public class RecipeController {
    private final RecipeRepository recipes;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final CuisineRepository cuisines;
    private final FavoriteRepository favorites;

    public RecipeController(
            RecipeRepository recipes,
            UserRepository users,
            CategoryRepository categories,
            CuisineRepository cuisines,
            FavoriteRepository favorites) {
        this.recipes = recipes;
        this.users = users;
        this.categories = categories;
        this.cuisines = cuisines;
        this.favorites = favorites;
    }

    private AppUser user(Authentication auth) {
        return users.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private void requirePermission(boolean allowed) {
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private Recipe owned(Long id, AppUser owner) {
        return recipes.findByIdAndUserId(id, owner.id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/recipes")
    public String list(Authentication auth, Model model) {
        return showList(
                user(auth), model, recipes.findAllByOrderByCreatedAtDesc(), "all", "Tarifler");
    }

    @GetMapping("/recipes/mine")
    public String myRecipes(Authentication auth, Model model) {
        AppUser currentUser = user(auth);
        var list = recipes.findByUserIdOrderByCreatedAtDesc(currentUser.id);
        return showList(currentUser, model, list, "mine", "Tariflerim");
    }

    @GetMapping("/recipes/favorites")
    public String myFavorites(Authentication auth, Model model) {
        AppUser currentUser = user(auth);
        var list = favorites.findRecipesByUserId(currentUser.id);
        return showList(currentUser, model, list, "favorites", "Favorilerim");
    }

    private String showList(
            AppUser currentUser, Model model, List<Recipe> list, String section, String title) {
        model.addAttribute("recipes", list);
        model.addAttribute("section", section);
        model.addAttribute("title", title);
        if (!"favorites".equals(section)) {
            model.addAttribute("favoriteIds", favorites.findRecipeIdsByUserId(currentUser.id));
        }
        model.addAttribute("currentUserId", currentUser.id);
        model.addAttribute("email", currentUser.email);
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("cuisines", cuisines.findAll());
        model.addAttribute("canCreate", currentUser.role.canWriteRecipes());
        model.addAttribute("isAdmin", currentUser.role == Role.ADMIN);
        return "recipes";
    }

    @GetMapping("/recipes/new")
    public String create(Authentication auth, Model model) {
        requirePermission(user(auth).role.canWriteRecipes());
        model.addAttribute("form", new RecipeForm());
        return showForm(model, null);
    }

    @GetMapping("/recipes/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        AppUser currentUser = user(auth);
        Recipe recipe =
                recipes.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean isOwner = currentUser.id.equals(recipe.ownerId);
        model.addAttribute("recipe", recipe);
        model.addAttribute("favorite", favorites.existsByUserIdAndRecipeId(currentUser.id, id));
        model.addAttribute("canManage", isOwner && currentUser.role.canWriteRecipes());
        return "detail";
    }

    @GetMapping("/recipes/{id}/edit")
    public String edit(@PathVariable Long id, Authentication auth, Model model) {
        AppUser currentUser = user(auth);
        requirePermission(currentUser.role.canWriteRecipes());
        Recipe recipe = owned(id, currentUser);
        RecipeForm form = new RecipeForm();
        form.title = recipe.title;
        form.categoryId = recipe.category.id;
        form.cuisineId = recipe.cuisine == null ? null : recipe.cuisine.id;
        form.ingredients = recipe.ingredients;
        form.instructions = recipe.instructions;
        form.prepMinutes = recipe.prepMinutes;
        form.servings = recipe.servings;
        model.addAttribute("form", form);
        return showForm(model, id);
    }

    private String showForm(Model model, Long editId) {
        model.addAttribute("editId", editId);
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("cuisines", cuisines.findAll());
        return "form";
    }

    @PostMapping("/recipes/save")
    public String save(
            @RequestParam(required = false) Long id,
            @Valid @ModelAttribute("form") RecipeForm form,
            BindingResult result,
            Authentication auth,
            Model model) {
        AppUser currentUser = user(auth);
        requirePermission(currentUser.role.canWriteRecipes());
        Recipe recipe = id == null ? new Recipe() : owned(id, currentUser);
        if (result.hasErrors()) {
            return showForm(model, id);
        }
        Category category = categories.findById(form.categoryId).orElse(null);
        if (category == null) {
            result.rejectValue("categoryId", "invalid", "Geçerli bir kategori seçin.");
            return showForm(model, id);
        }
        Cuisine cuisine = null;
        if (form.cuisineId != null) {
            cuisine = cuisines.findById(form.cuisineId).orElse(null);
            if (cuisine == null) {
                result.rejectValue("cuisineId", "invalid", "Geçerli bir mutfak seçin.");
                return showForm(model, id);
            }
        }
        if (id == null) {
            recipe.user = currentUser;
        }
        recipe.title = form.title.trim();
        recipe.category = category;
        recipe.cuisine = cuisine;
        recipe.ingredients = form.ingredients.trim();
        recipe.instructions = form.instructions.trim();
        recipe.prepMinutes = form.prepMinutes;
        recipe.servings = form.servings;
        recipes.save(recipe);
        return "redirect:/recipes/" + recipe.id;
    }

    @PostMapping("/api/recipes/{id}/favorite")
    @ResponseBody
    public Map<String, Boolean> setFavorite(
            @PathVariable Long id, @RequestParam boolean favorite, Authentication auth) {
        Long userId = user(auth).id;
        if (favorite) {
            if (!recipes.existsById(id)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            favorites.addFavorite(userId, id);
        } else {
            favorites.deleteByUserIdAndRecipeId(userId, id);
        }
        return Map.of("favorite", favorite);
    }

    @PostMapping("/api/recipes/{id}/delete")
    @ResponseBody
    public Map<String, Object> delete(@PathVariable Long id, Authentication auth) {
        AppUser currentUser = user(auth);
        requirePermission(currentUser.role.canWriteRecipes());
        recipes.delete(owned(id, currentUser));
        return Map.of("success", true);
    }
}
