package com.improvement_app.food.domain.summary;

import com.improvement_app.food.domain.enums.Unit;

// amount + unit = ilość wyświetlana, baseAmount + baseUnit = ilość w jednostce produktu (do makro)
public record DailyMealIngredient(
        Long id,
        Long productId,
        String name,
        double amount,
        Unit unit,
        Double baseAmount,
        Unit baseUnit
) {
}
