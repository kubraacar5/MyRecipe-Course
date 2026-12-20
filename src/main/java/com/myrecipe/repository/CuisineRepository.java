package com.myrecipe.repository;

import com.myrecipe.model.Cuisine;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CuisineRepository extends JpaRepository<Cuisine, Long> {}
