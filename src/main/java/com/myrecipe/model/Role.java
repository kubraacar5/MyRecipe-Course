package com.myrecipe.model;

public enum Role {
    USER,
    VIEWER,
    ADMIN;

    public boolean canWriteRecipes() {
        return this == USER || this == ADMIN;
    }
}
