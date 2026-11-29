package com.improvement_app.food.domain.calculate;

import java.util.List;

/**
 * Makro całego dnia oraz makro jednej porcji każdego posiłku (w kolejności z żądania).
 * Suma dnia = Σ (makro porcji × liczba porcji).
 */
public record DayCalculateResult(
        double kcal,
        double protein,
        double carbohydrates,
        double fat,
        List<CalculateResult> meals
) {
    public static DayCalculateResult of(CalculateResult total, List<CalculateResult> mealsPerPortion) {
        return new DayCalculateResult(
                total.kcal(),
                total.protein(),
                total.carbohydrates(),
                total.fat(),
                List.copyOf(mealsPerPortion)
        );
    }

    public CalculateResult total() {
        return new CalculateResult(kcal, protein, carbohydrates, fat);
    }
}
