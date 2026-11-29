package com.improvement_app.food.ui.requests.create;

import com.improvement_app.food.domain.calculate.CalculateResult;
import com.improvement_app.food.domain.summary.DailyMeal;
import com.improvement_app.food.ui.requests.calculate.CalculateMealIngredientRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;

import java.util.List;

// Bez pól makro: backend przelicza makro jednej porcji (składniki × produkty)
public record CreateDailyMealRequest(
        Long mealRecipeId,
        String name,
        double portionMultiplier,
        List<CreateDailyMealIngredientRequest> ingredients
) {
    public CreateDailyMealRequest {
        ingredients = ingredients == null ? List.of() : ingredients;
    }

    public DailyMeal toDailyMeal(CalculateResult macro) {
        return new DailyMeal(
                null,
                this.mealRecipeId,
                this.name,
                macro.kcal(),
                macro.protein(),
                macro.carbohydrates(),
                macro.fat(),
                this.portionMultiplier,
                this.ingredients.stream()
                        .map(CreateDailyMealIngredientRequest::toDailyMealIngredient)
                        .toList()
        );
    }

    public CalculateMealRequest toCalculateMealRequest() {
        List<CalculateMealIngredientRequest> collect = this.ingredients.stream()
                .map(CreateDailyMealIngredientRequest::toCalculateMealIngredientRequest)
                .toList();

        return new CalculateMealRequest(
                mealRecipeId,
                portionMultiplier,
                collect
        );
    }
}
