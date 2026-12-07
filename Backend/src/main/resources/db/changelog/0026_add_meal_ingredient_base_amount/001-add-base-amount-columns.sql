-- Ilość składnika w jednostce produktu (gram / ml / sztuk), używana do liczenia makro.
-- amount + unit zostają do wyświetlania (np. "2 łyżka"), base_amount + base_unit do obliczeń (np. "30 ml").
ALTER TABLE food.meal_ingredient ADD COLUMN base_amount DOUBLE PRECISION;
ALTER TABLE food.meal_ingredient ADD COLUMN base_unit VARCHAR(50);

ALTER TABLE audit.meal_ingredient_aud ADD COLUMN base_amount DOUBLE PRECISION;
ALTER TABLE audit.meal_ingredient_aud ADD COLUMN base_unit VARCHAR(50);

-- Składniki podane już w gramach / ml mają jednostkę bazową równą wyświetlanej.
-- Pozostałe (łyżka, sztuk, ...) zostają NULL do uzupełnienia przy kolejnym imporcie z Google Drive.
UPDATE food.meal_ingredient
SET base_amount = amount,
    base_unit   = unit
WHERE unit IN ('gram', 'ml');
