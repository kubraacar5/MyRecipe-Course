package com.myrecipe.dto;

import jakarta.validation.constraints.*;

public class RecipeForm {
    @NotBlank
    @Size(max = 120)
    public String title;

    @NotNull(message = "Kategori seçin.")
    public Long categoryId;

    public Long cuisineId;

    @NotBlank
    @Size(max = 5000)
    public String ingredients;

    @NotBlank
    @Size(max = 10000)
    public String instructions;

    @Min(1)
    @Max(1440)
    public int prepMinutes = 30;

    @Min(1)
    @Max(50)
    public int servings = 2;

    public String getTitle() {
        return title;
    }

    public void setTitle(String value) {
        this.title = value;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long value) {
        this.categoryId = value;
    }

    public Long getCuisineId() {
        return cuisineId;
    }

    public void setCuisineId(Long value) {
        this.cuisineId = value;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String value) {
        this.ingredients = value;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String value) {
        this.instructions = value;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }

    public void setPrepMinutes(int value) {
        this.prepMinutes = value;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int value) {
        this.servings = value;
    }
}
