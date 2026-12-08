-- Ilość składnika zjedzonego posiłku w jednostce produktu (gram / ml / sztuk), używana do liczenia makro.
-- amount + unit zostają do wyświetlania (np. "2 łyżka"), base_amount + base_unit do obliczeń (np. "20 ml").
ALTER TABLE food.daily_meal_ingredient ADD COLUMN base_amount DOUBLE PRECISION;
ALTER TABLE food.daily_meal_ingredient ADD COLUMN base_unit VARCHAR(50);

ALTER TABLE audit.daily_meal_ingredient_aud ADD COLUMN base_amount DOUBLE PRECISION;
ALTER TABLE audit.daily_meal_ingredient_aud ADD COLUMN base_unit VARCHAR(50);

-- Uzupełnienie z przepisu: ta sama proporcja ilość bazowa / ilość wyświetlana co w składniku przepisu
UPDATE food.daily_meal_ingredient dmi
SET base_amount = dmi.amount * mi.base_amount / mi.amount,
    base_unit   = mi.base_unit
FROM food.daily_meal dm
JOIN food.meal_ingredient mi ON mi.meal_id = dm.meal_recipe_id
WHERE dm.id = dmi.daily_meal_id
  AND mi.product_id = dmi.product_id
  AND mi.unit = dmi.unit
  AND mi.base_amount IS NOT NULL
  AND mi.amount > 0;

-- Pozostałe składniki w gramach / ml mają jednostkę bazową równą wyświetlanej
UPDATE food.daily_meal_ingredient
SET base_amount = amount,
    base_unit   = unit
WHERE base_amount IS NULL
  AND unit IN ('gram', 'ml');
