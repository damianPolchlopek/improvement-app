package com.improvement_app.food.ui.requests.update;

import com.improvement_app.food.domain.enums.Unit;
import com.improvement_app.food.domain.summary.DailyMealIngredient;
import com.improvement_app.food.ui.requests.calculate.CalculateMealIngredientRequest;

public record UpdateDailyMealIngredientRequest(
        Long id,
        Long productId,
        String name,
        double amount,
        Unit unit,
        Double baseAmount,
        Unit baseUnit
) {
    public DailyMealIngredient toDailyMealIngredient() {
        return new DailyMealIngredient(
                this.id,
                this.productId,
                this.name,
                this.amount,
                this.unit,
                this.baseAmount,
                this.baseUnit
        );
    }

    public CalculateMealIngredientRequest toCalculateMealIngredientRequest() {
        return new CalculateMealIngredientRequest(
                productId,
                name,
                amount,
                unit,
                baseAmount,
                baseUnit
        );
    }
}
