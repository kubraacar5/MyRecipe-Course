-- Aynı isimdeki kayıtlar korunur.

BEGIN;

INSERT INTO public.categories (name)
VALUES
    ('Kahvaltı'),
    ('Ana Yemek'),
    ('Tatlı'),
    ('Çorba'),
    ('Atıştırmalık')
ON CONFLICT (name) DO NOTHING;

INSERT INTO public.cuisines (name)
VALUES
    ('Türk Mutfağı'),
    ('İtalyan Mutfağı'),
    ('Balkan Mutfağı'),
    ('Meksika Mutfağı'),
    ('Fransız Mutfağı')
ON CONFLICT (name) DO NOTHING;

COMMIT;
