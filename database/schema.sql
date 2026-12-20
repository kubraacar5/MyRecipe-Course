-- MyRecipe için boş bir PostgreSQL veritabanında bir kez çalıştırın.
-- Ardından başlangıç kategorileri ve mutfakları için seed.sql dosyasını çalıştırın.

BEGIN;

CREATE TABLE public.app_users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
        CHECK (role IN ('USER', 'VIEWER', 'ADMIN')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE CHECK (TRIM(name) <> '')
);

CREATE TABLE public.cuisines (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE CHECK (TRIM(name) <> '')
);

CREATE TABLE public.recipes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES public.app_users (id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES public.categories (id),
    cuisine_id BIGINT REFERENCES public.cuisines (id),
    title VARCHAR(120) NOT NULL,
    ingredients TEXT NOT NULL,
    instructions TEXT NOT NULL,
    prep_minutes INTEGER NOT NULL CHECK (prep_minutes BETWEEN 1 AND 1440),
    servings INTEGER NOT NULL CHECK (servings BETWEEN 1 AND 50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_recipes_owner_created
    ON public.recipes (user_id, created_at DESC);

CREATE TABLE public.favorites (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES public.app_users (id) ON DELETE CASCADE,
    recipe_id BIGINT NOT NULL REFERENCES public.recipes (id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, recipe_id)
);

COMMIT;
