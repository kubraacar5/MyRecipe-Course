package com.myrecipe.repository;

import com.myrecipe.model.AppUser;
import com.myrecipe.model.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    @Modifying
    @Query("update AppUser u set u.role = :newRole where u.id = :id and u.role = :currentRole")
    int updateRoleIfCurrent(Long id, Role currentRole, Role newRole);
}
