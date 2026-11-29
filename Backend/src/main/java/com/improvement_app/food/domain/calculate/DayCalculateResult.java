package com.improvement_app.food.domain.calculate;

import java.util.List;

/**
 * Makro całego dnia oraz każdego posiłku osobno (w kolejności z żądania).
 * Suma posiłków zawsze równa się sumie dnia.
 */
public record DayCalculateResult(
        double kcal,
        double protein,
        double carbohydrates,
        double fat,
        List<CalculateResult> meals
) {
    public static DayCalculateResult of(List<CalculateResult> meals) {
        return new DayCalculateResult(
                meals.stream().mapToDouble(CalculateResult::kcal).sum(),
                meals.stream().mapToDouble(CalculateResult::protein).sum(),
                meals.stream().mapToDouble(CalculateResult::carbohydrates).sum(),
                meals.stream().mapToDouble(CalculateResult::fat).sum(),
                List.copyOf(meals)
        );
    }

    public CalculateResult total() {
        return new CalculateResult(kcal, protein, carbohydrates, fat);
    }
}
