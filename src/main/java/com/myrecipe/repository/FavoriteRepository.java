package com.myrecipe.repository;

import com.myrecipe.model.Favorite;
import com.myrecipe.model.Recipe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    @Query("select f.recipe.id from Favorite f where f.user.id = :userId")
    Set<Long> findRecipeIdsByUserId(Long userId);

    @Query("select f.recipe from Favorite f where f.user.id = :userId order by f.createdAt desc")
    List<Recipe> findRecipesByUserId(Long userId);

    boolean existsByUserIdAndRecipeId(Long userId, Long recipeId);

    // Aynı istek iki kez gelse de tek bir favori kaydı oluşur.
    @Transactional
    @Modifying
    @Query(
            value = """
                    INSERT INTO favorites (user_id, recipe_id, created_at)
                    VALUES (:userId, :recipeId, CURRENT_TIMESTAMP)
                    ON CONFLICT (user_id, recipe_id) DO NOTHING
                    """,
            nativeQuery = true)
    void addFavorite(Long userId, Long recipeId);

    @Transactional
    void deleteByUserIdAndRecipeId(Long userId, Long recipeId);
}
