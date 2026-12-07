package com.improvement_app.food.domain.recipe;

import com.improvement_app.food.domain.enums.Unit;

/**
 * Składnik przepisu. amount + unit służą do wyświetlania (np. "2 łyżka"),
 * baseAmount + baseUnit to ta sama ilość w jednostce produktu (gram / ml / sztuk) do liczenia makro
 * (null, gdy nieuzupełniona).
 */
public record MealIngredient(
        Long id,
        String name,
        double amount,
        Unit unit,
        Double baseAmount,
        Unit baseUnit,
        Product product
) {

    public MealIngredient adjustAmount(double portionDivisor) {
        return new MealIngredient(
                id,
                name,
                amount / portionDivisor,
                unit,
                baseAmount == null ? null : baseAmount / portionDivisor,
                baseUnit,
                product
        );
    }
}
