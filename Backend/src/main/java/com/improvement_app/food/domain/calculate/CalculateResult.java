package com.improvement_app.food.domain.calculate;

public record CalculateResult(
        double kcal,
        double protein,
        double carbohydrates,
        double fat
) {
    public static final CalculateResult ZERO = new CalculateResult(0, 0, 0, 0);

    public CalculateResult times(double factor) {
        return new CalculateResult(kcal * factor, protein * factor, carbohydrates * factor, fat * factor);
    }

    public CalculateResult plus(CalculateResult other) {
        return new CalculateResult(
                kcal + other.kcal,
                protein + other.protein,
                carbohydrates + other.carbohydrates,
                fat + other.fat);
    }
}
